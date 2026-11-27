package com.fashionshop.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Walking skeleton chạy đủ: Flyway tạo schema common, status đọc được database, requestId (SRS-GEN-03), lỗi dạng
 * Problem Details, luồng CSRF cho SPA (SRS-GEN-07).
 */
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "server.servlet.session.cookie.secure=false")
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class StatusApiIT {

    private final RestTestClient client;
    private final JdbcClient jdbc;

    StatusApiIT(RestTestClient client, JdbcClient jdbc) {
        this.client = client;
        this.jdbc = jdbc;
    }

    @Test
    void migration_common_tao_bang_su_kien_cua_modulith() {
        List<String> tables = jdbc.sql("""
                        SELECT table_name FROM information_schema.tables
                        WHERE table_schema = 'common' AND table_name LIKE 'event_publication%'
                        ORDER BY table_name""").query(String.class).list();

        assertThat(tables).containsExactly("event_publication", "event_publication_archive");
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
                .jsonPath("$.time")
                .exists()
                .jsonPath("$.database")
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
    void duong_dan_api_khong_co_tra_404_not_found_kem_request_id() {
        client.get()
                .uri("/api/v1/khong-co")
                .header("X-Request-Id", "tim-khong-thay-1")
                .exchange()
                .expectStatus()
                .isNotFound()
                .expectHeader()
                .contentType("application/problem+json")
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("NOT_FOUND")
                .jsonPath("$.requestId")
                .isEqualTo("tim-khong-thay-1");
    }

    @Test
    void api_quan_tri_chua_dang_nhap_tra_401_unauthenticated() {
        client.get()
                .uri("/api/admin/v1/categories")
                .exchange()
                .expectStatus()
                .isUnauthorized()
                .expectHeader()
                .contentType("application/problem+json")
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("UNAUTHENTICATED")
                .jsonPath("$.requestId")
                .exists();
    }

    @Test
    void get_bat_ky_tra_cookie_xsrf_token_doc_duoc_bang_javascript() {
        String setCookie = xsrfSetCookieHeader();

        assertThat(setCookie).contains("SameSite=Lax").doesNotContainIgnoringCase("HttpOnly");
    }

    @Test
    void khach_goi_get_khong_sinh_phien() {
        List<String> cookies = client.get()
                .uri("/api/v1/status")
                .exchange()
                .expectBody()
                .returnResult()
                .getResponseHeaders()
                .getOrEmpty(HttpHeaders.SET_COOKIE);

        assertThat(cookies).noneMatch(cookie -> cookie.startsWith("SHOP_SESSION="));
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

        // Qua được CSRF thì tới bước phân quyền: đường dẫn chưa mở (denyAll), chưa đăng nhập nên 401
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
                .filter(cookie -> cookie.startsWith("XSRF-TOKEN="))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Không có cookie XSRF-TOKEN, Set-Cookie: " + cookies));
    }
}
