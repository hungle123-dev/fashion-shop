package com.fashionshop.api;

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Ứng dụng đầy đủ: khách chưa đăng nhập đọc được cây danh mục, cả chuỗi bean nối được với nhau. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class CategoryApiIT {

    private final RestTestClient client;

    CategoryApiIT(RestTestClient client) {
        this.client = client;
    }

    @Test
    void khach_chua_dang_nhap_doc_duoc_cay_danh_muc() {
        client.get()
                .uri("/api/v1/categories/tree")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$")
                .isArray();
    }
}
