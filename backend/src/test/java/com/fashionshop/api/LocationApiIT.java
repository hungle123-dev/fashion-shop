package com.fashionshop.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Đơn vị hành chính qua HTTP với ứng dụng đầy đủ, trên dữ liệu thật nạp lúc khởi động (FS-20, 02-catalog mục 9). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class LocationApiIT {

    private static final ParameterizedTypeReference<List<Map<String, String>>> ITEMS =
            new ParameterizedTypeReference<>() {};

    private final RestTestClient client;
    private final JdbcClient jdbc;

    LocationApiIT(RestTestClient client, JdbcClient jdbc) {
        this.client = client;
        this.jdbc = jdbc;
    }

    @Test
    void danh_sach_tinh_theo_thu_tu_trong_file_cache_mot_ngay() {
        List<Map<String, String>> provinces = client.get()
                .uri("/api/v1/locations/provinces")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("Cache-Control", "max-age=86400, public")
                .expectBody(ITEMS)
                .returnResult()
                .getResponseBody();

        assertThat(provinces).hasSize(34);
        assertThat(provinces.getFirst()).isEqualTo(Map.of("code", "01", "name", "Thành phố Hà Nội"));
    }

    @Test
    void US14_AC2_chon_tinh_chi_tra_phuong_xa_thuoc_tinh_do() {
        List<Map<String, String>> wards = client.get()
                .uri("/api/v1/locations/provinces/79/wards")
                .exchange()
                .expectStatus()
                .isOk()
                .expectHeader()
                .valueEquals("Cache-Control", "max-age=86400, public")
                .expectBody(ITEMS)
                .returnResult()
                .getResponseBody();

        List<String> wardCodesOfProvince = jdbc.sql(
                        "SELECT code FROM location.ward WHERE province_code = '79' AND active")
                .query(String.class)
                .list();
        assertThat(wards).extracting(ward -> ward.get("code")).containsExactlyInAnyOrderElementsOf(wardCodesOfProvince);
        assertThat(wards).contains(Map.of("code", "26743", "name", "Phường Bến Thành"));
    }

    @Test
    void tinh_khong_co_hoac_ma_sai_tra_404_problem() {
        for (String code : List.of("99", "abc")) {
            client.get()
                    .uri("/api/v1/locations/provinces/{code}/wards", code)
                    .exchange()
                    .expectStatus()
                    .isNotFound()
                    .expectHeader()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON)
                    .expectBody()
                    .jsonPath("$.code")
                    .isEqualTo("NOT_FOUND");
        }
    }
}
