package com.fashionshop.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Ứng dụng đầy đủ: status, requestId (SRS-GEN-03), lỗi 401 dạng Problem Details, luồng CSRF cho SPA (K-037). */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.servlet.session.cookie.secure=false")
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class StatusApiIT {

    private final RestTestClient client;

    StatusApiIT(RestTestClient client) {
        this.client = client;
    }

    @Test
    void status_doc_duoc_database_va_khong_lo_phien_ban() {
        client.get()
                .uri("/api/v1/status")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .exists("X-Request-Id")
                .expectBody()
                .jsonPath("$.status")
                .isEqualTo("UP")
                .jsonPath("$.database")
                .doesNotExist()
                .jsonPath("$.migrations")
                .doesNotExist();
    }

    @Test
    void giu_request_id_hop_le_tu_client_thay_request_id_khong_hop_le() {
        client.get()
                .uri("/api/v1/status")
                .header("X-Request-Id", "tu-client-12345")
                .exchange()
                .expectHeader()
                .valueEquals("X-Request-Id", "tu-client-12345");

        String replaced = client.get()
                .uri("/api/v1/status")
                .header("X-Request-Id", "<script>")
                .exchange()
                .expectBody()
                .returnResult()
                .getResponseHeaders()
                .getFirst("X-Request-Id");
        assertThat(replaced).isNotEqualTo("<script>").matches("[0-9a-f-]{36}");
    }

    @Test
    void duong_dan_can_dang_nhap_tra_problem_details_401() {
        client.get()
                .uri("/api/v1/khong-co")
                .exchange()
                .expectStatus()
                .isUnauthorized()
                .expectHeader()
                .contentType("application/problem+json")
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("UNAUTHENTICATED");
    }

    @Test
    void get_bat_ky_tra_cookie_xsrf_token_doc_duoc_bang_javascript() {
        String setCookie = xsrfSetCookieHeader();

        assertThat(setCookie).contains("SameSite=Lax").doesNotContainIgnoringCase("HttpOnly");
    }

    @Test
    void post_thieu_token_csrf_tra_403_csrf_invalid() {
        client.post()
                .uri("/api/v1/status")
                .exchange()
                .expectStatus()
                .isForbidden()
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("CSRF_INVALID");
    }

    @Test
    void post_kem_cookie_va_header_csrf_qua_duoc_buoc_csrf() {
        String token = xsrfSetCookieHeader().split(";", 2)[0].substring("XSRF-TOKEN=".length());

        // Qua được CSRF thì tới bước phân quyền: chưa đăng nhập nên 401, không còn 403 CSRF_INVALID
        client.post()
                .uri("/api/v1/status")
                .header(HttpHeaders.COOKIE, "XSRF-TOKEN=" + token)
                .header("X-XSRF-TOKEN", token)
                .exchange()
                .expectStatus()
                .isUnauthorized()
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("UNAUTHENTICATED");
    }

    private String xsrfSetCookieHeader() {
        List<String> cookies = client.get()
                .uri("/api/v1/status")
                .exchange()
                .expectBody()
                .returnResult()
                .getResponseHeaders()
                .getOrEmpty(HttpHeaders.SET_COOKIE);
        return cookies.stream()
                .filter(c -> c.startsWith("XSRF-TOKEN="))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Không có cookie XSRF-TOKEN, Set-Cookie: " + cookies));
    }
}
