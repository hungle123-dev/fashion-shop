package com.fashionshop.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import java.sql.Types;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Trang chi tiết biến thể qua HTTP với ứng dụng đầy đủ (SRS-CAT-13): controller → service listing → product, category
 * (qua port) → bảng đọc. Dùng dữ liệu mẫu profile {@code dev} vì tạo một sản phẩm đủ màu, ảnh, size bằng SQL rất dài;
 * cách nạp mẫu đã có test riêng ({@code SampleProductJobIT}).
 *
 * <p>Áo thun cổ tròn cotton có 3 màu (Đen, Trắng, Xanh navy), size S, M, L, XL, danh mục chính Nam → Áo thun.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class VariantApiIT {

    private static final String AO_THUN_DEN = "product_name = 'Áo thun cổ tròn cotton' AND color_name = 'Đen'";

    private final RestTestClient client;
    private final JdbcClient jdbc;

    private String code = "";
    private String urlPath = "";
    private UUID productId = new UUID(0, 0);

    VariantApiIT(RestTestClient client, JdbcClient jdbc) {
        this.client = client;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void timAoThunDen() {
        jdbc.sql("SELECT variant_code, url_path, product_id FROM catalog.listing_variant WHERE " + AO_THUN_DEN)
                .query(rs -> {
                    code = rs.getString("variant_code");
                    urlPath = rs.getString("url_path");
                    productId = rs.getObject("product_id", UUID.class);
                });
    }

    @Test
    void SRS_CAT_13_US06_AC1_US07_AC1_du_thong_tin_mau_dang_xem() {
        client.get()
                .uri("/api/v1/variants/" + code)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.variantCode")
                .isEqualTo(code)
                .jsonPath("$.canonicalPath")
                .isEqualTo("/san-pham/" + urlPath)
                .jsonPath("$.status")
                .isEqualTo("ACTIVE")
                .jsonPath("$.purchasable")
                .isEqualTo(true)
                .jsonPath("$.product.name")
                .isEqualTo("Áo thun cổ tròn cotton")
                .jsonPath("$.colorName")
                .isEqualTo("Đen")
                .jsonPath("$.colors.length()")
                .isEqualTo(3)
                .jsonPath("$.colors[?(@.current == true)].variantCode")
                .isEqualTo(code)
                .jsonPath("$.skus[*].size")
                .isEqualTo(List.of("S", "M", "L", "XL"))
                .jsonPath("$.images[0].url")
                .value(String.class, url -> assertThat(url).startsWith("/sample/"))
                .jsonPath("$.breadcrumb[0].path")
                .isEqualTo("nam")
                .jsonPath("$.breadcrumb[1].path")
                .isEqualTo("nam/ao-thun")
                .jsonPath("$.sizeChart.name")
                .isEqualTo("Áo nam")
                .jsonPath("$.sizeChart.columns")
                .isEqualTo(List.of("Size", "Ngực (cm)", "Dài áo (cm)"))
                .jsonPath("$.sizeChart.rows[1]")
                .isEqualTo(List.of("M", "91 - 96", "70"));
    }

    @Test
    void US09_AC2_chua_gan_bang_size_thi_khong_co_truong_size_chart() {
        UUID chartId = jdbc.sql("SELECT size_chart_id FROM catalog.product WHERE id = :id")
                .param("id", productId)
                .query(UUID.class)
                .single();
        try {
            setSizeChart(null);
            client.get()
                    .uri("/api/v1/variants/" + code)
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectBody()
                    .jsonPath("$.sizeChart")
                    .doesNotExist();
        } finally {
            setSizeChart(chartId); // Context dùng chung với test khác: trả lại như lúc nạp mẫu
        }
    }

    @Test
    void SRS_CAT_06_ma_viet_hoa_van_tim_duoc_url_chuan_chu_thuong() {
        client.get()
                .uri("/api/v1/variants/" + code.toUpperCase(Locale.ROOT))
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.canonicalPath")
                .isEqualTo("/san-pham/" + urlPath);
    }

    @Test
    void ma_sai_dinh_dang_hoac_khong_co_thi_404() {
        client.get().uri("/api/v1/variants/abc").exchange().expectStatus().isNotFound();
        client.get().uri("/api/v1/variants/zzzzzz").exchange().expectStatus().isNotFound();
    }

    @Test
    void US06_AC3_ngung_ban_van_mo_khong_mua_duoc_nhap_thi_404() {
        try {
            setStatus("DISCONTINUED");
            client.get()
                    .uri("/api/v1/variants/" + code)
                    .exchange()
                    .expectStatus()
                    .isOk()
                    .expectBody()
                    .jsonPath("$.status")
                    .isEqualTo("DISCONTINUED")
                    .jsonPath("$.purchasable")
                    .isEqualTo(false)
                    .jsonPath("$.anySizeInStock")
                    .isEqualTo(false);

            setStatus("DRAFT");
            client.get()
                    .uri("/api/v1/variants/" + code)
                    .exchange()
                    .expectStatus()
                    .isNotFound();
        } finally {
            // Context dùng chung với test khác (server ở luồng khác, không rollback được): trả lại như lúc nạp mẫu
            setStatus("ACTIVE");
        }
    }

    private void setSizeChart(@Nullable UUID chartId) {
        jdbc.sql("UPDATE catalog.product SET size_chart_id = :chartId WHERE id = :id")
                .param("chartId", chartId, Types.OTHER)
                .param("id", productId)
                .update();
    }

    private void setStatus(String status) {
        jdbc.sql("UPDATE catalog.product SET status = :status WHERE id = :id")
                .param("status", status)
                .param("id", productId)
                .update();
    }
}
