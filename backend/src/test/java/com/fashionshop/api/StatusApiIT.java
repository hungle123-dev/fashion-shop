package com.fashionshop.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Ứng dụng đầy đủ: status đọc được PostgreSQL; đường dẫn chưa có quyền trả Problem Details 401. */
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
    void status_doc_duoc_database() {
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
                .value(v -> assertThat((String) v).startsWith("PostgreSQL 18"))
                .jsonPath("$.migrations")
                .value(v -> assertThat((Integer) v).isGreaterThanOrEqualTo(2));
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
}
