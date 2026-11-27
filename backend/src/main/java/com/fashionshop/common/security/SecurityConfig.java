package com.fashionshop.common.security;

import com.fashionshop.common.domain.error.ErrorCode;
import com.fashionshop.common.web.ProblemDetailsFactory;
import com.fashionshop.common.web.RequestIdFilter;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Bảo mật của walking skeleton (SRS 12 mục 2.4). Đăng nhập khách, quản trị và phiên (SessionPrincipalResolver,
 * SessionWriter) thêm ở lát customer, staff.
 */
@Configuration(proxyBeanMethods = false)
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JsonMapper jsonMapper) throws Exception {
        // Cookie XSRF-TOKEN không HttpOnly để JavaScript đọc và gửi lại qua header X-XSRF-TOKEN (SRS-GEN-07)
        CookieCsrfTokenRepository csrfTokens = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfTokens.setCookieCustomizer(cookie -> cookie.path("/").sameSite("Lax"));

        http
                // spa(): nạp token ở mọi request nên cookie luôn có, và nhận giá trị cookie gửi thẳng qua header.
                // Mặc định (XorCsrfTokenRequestAttributeHandler) đòi token đã mã hoá, frontend không có. Đặt
                // repository sau spa() để giữ SameSite. Webhook cổng thanh toán không có cookie, kiểm chữ ký thay.
                .csrf(csrf -> csrf.spa().csrfTokenRepository(csrfTokens).ignoringRequestMatchers("/api/webhooks/**"))
                .authorizeHttpRequests(auth -> auth
                        // Lỗi thoát từ filter được chuyển tới /error: phải cho qua, không thì 500 biến thành 401
                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/**")
                        .permitAll()
                        // Healthcheck của Dockerfile; Nginx không mở /actuator ra ngoài
                        .requestMatchers("/actuator/health/**")
                        .permitAll()
                        .requestMatchers("/api/admin/**")
                        .authenticated()
                        // Đường dẫn chưa khai báo thì chặn, mở dần theo từng lát
                        .anyRequest()
                        .denyAll())
                // Không lưu request bị chặn vào phiên: khách chưa đăng nhập không được sinh phiên (SRS-GEN-05)
                .requestCache(cache -> cache.disable())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, ex) ->
                                write(request, response, jsonMapper, ErrorCode.UNAUTHENTICATED, "Vui lòng đăng nhập."))
                        .accessDeniedHandler((request, response, ex) -> write(
                                request,
                                response,
                                jsonMapper,
                                ex instanceof CsrfException ? ErrorCode.CSRF_INVALID : ErrorCode.FORBIDDEN,
                                "Không thể thực hiện thao tác.")))
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                // Nginx đã đặt HSTS và nosniff cho mọi response (infra/nginx/security-headers.conf); tắt ở đây để
                // không ra hai header trùng
                .headers(headers -> headers.httpStrictTransportSecurity(hsts -> hsts.disable())
                        .contentTypeOptions(nosniff -> nosniff.disable()));
        return http.build();
    }

    /** Lỗi 401/403 sinh trước khi request tới controller nên không qua ProblemDetailsHandler; tự ghi cùng định dạng. */
    private static void write(
            HttpServletRequest request,
            HttpServletResponse response,
            JsonMapper jsonMapper,
            ErrorCode code,
            String detail)
            throws IOException {
        ProblemDetail problem = ProblemDetailsFactory.create(
                code, HttpStatus.valueOf(code.httpStatus()), detail, RequestIdFilter.currentRequestId(request));
        response.setStatus(code.httpStatus());
        // Không thêm charset: JSON luôn là UTF-8 (RFC 8259), giống header handler của Spring MVC trả
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        jsonMapper.writeValue(response.getOutputStream(), ProblemDetailsFactory.toMap(problem));
    }
}
