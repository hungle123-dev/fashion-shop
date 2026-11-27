package com.fashionshop.platform.security;

import com.fashionshop.shared.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import tools.jackson.databind.json.JsonMapper;

/**
 * Bảo mật của walking skeleton: phiên lưu ở Redis (Spring Session), CSRF bằng cookie XSRF-TOKEN + header X-XSRF-TOKEN
 * (SRS 01 mục 4). Đăng nhập khách, quản trị và hai realm cookie (OPEN-6) thêm ở module customer, staff.
 */
@Configuration(proxyBeanMethods = false)
class SecurityConfig {

    @Bean
    SecurityFilterChain api(HttpSecurity http, JsonMapper json) throws Exception {
        CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
        csrfRepository.setCookieCustomizer(c -> c.path("/").sameSite("Lax"));
        http.csrf(csrf -> csrf.csrfTokenRepository(csrfRepository)
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        .ignoringRequestMatchers("/api/webhooks/**"))
                .authorizeHttpRequests(auth -> auth.requestMatchers(HttpMethod.GET, "/api/v1/status")
                        .permitAll()
                        .requestMatchers("/actuator/health/**", "/error")
                        .permitAll()
                        .anyRequest()
                        .authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(
                                (req, res, ex) -> write(res, json, ErrorCode.UNAUTHENTICATED, "Vui lòng đăng nhập."))
                        .accessDeniedHandler((req, res, ex) -> write(
                                res,
                                json,
                                ex instanceof CsrfException ? ErrorCode.CSRF_INVALID : ErrorCode.FORBIDDEN,
                                "Không thể thực hiện thao tác.")))
                .httpBasic(b -> b.disable())
                .formLogin(f -> f.disable())
                .logout(l -> l.disable())
                .headers(h -> h.httpStrictTransportSecurity(hsts -> hsts.disable())
                        .contentTypeOptions(nosniff -> nosniff.disable()));
        return http.build();
    }

    private static void write(HttpServletResponse res, JsonMapper json, ErrorCode code, String detail)
            throws IOException {
        res.setStatus(code.httpStatus());
        res.setContentType("application/problem+json");
        json.writeValue(res.getOutputStream(), ProblemBodies.of(code, detail));
    }
}
