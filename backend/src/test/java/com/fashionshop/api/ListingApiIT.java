package com.fashionshop.api;

import com.fashionshop.TestcontainersConfiguration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Trang danh sách qua HTTP với ứng dụng đầy đủ (SRS-CAT-11): controller → service → category (qua port) → SQL bảng
 * đọc. Cây: Nam → Giày → Chạy bộ; Nam → Phụ kiện (ẩn); Nữ (ẩn). Bảng đọc ghi thẳng bằng SQL, vì cách dựng bảng đã có
 * test riêng (FS-14).
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class ListingApiIT {

    private static final UUID NAM = UUID.fromString("019abcde-0000-7000-8000-000000000001");
    private static final UUID GIAY = UUID.fromString("019abcde-0000-7000-8000-000000000002");
    private static final UUID CHAY_BO = UUID.fromString("019abcde-0000-7000-8000-000000000003");
    private static final UUID NU = UUID.fromString("019abcde-0000-7000-8000-000000000004");
    private static final UUID PHU_KIEN = UUID.fromString("019abcde-0000-7000-8000-000000000005");

    private static final Instant LAUNCHED_AT = Instant.parse("2026-11-28T03:00:00Z");

    private final RestTestClient client;
    private final JdbcClient jdbc;

    private int nextVariant = 1;

    ListingApiIT(RestTestClient client, JdbcClient jdbc) {
        this.client = client;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void taoCay() {
        insertCategory(NAM, null, "Nam", "nam", 0, 0, true);
        insertCategory(GIAY, NAM, "Giày", "nam/giay", 1, 0, true);
        insertCategory(CHAY_BO, GIAY, "Chạy bộ", "nam/giay/chay-bo", 2, 0, true);
        insertCategory(PHU_KIEN, NAM, "Phụ kiện", "nam/phu-kien", 1, 1, false);
        insertCategory(NU, null, "Nữ", "nu", 0, 1, false);
    }

    @AfterEach
    void xoaDuLieu() {
        // Server chạy ở luồng khác nên không rollback được (xem CategoryApiIT)
        jdbc.sql("DELETE FROM catalog.listing_variant").update();
        jdbc.sql("DELETE FROM catalog.category").update();
    }

    @Test
    void US01_AC2_AC4_danh_muc_gom_danh_muc_con_the_dung_hinh_dang() {
        insertRow("giaden", "BLACK", "MEN", 1_000_000L, 750_000, 25, List.of(NAM, GIAY), List.of("41"), 0);
        insertRow("giachb", "WHITE", "UNISEX", null, 990_000, 0, List.of(NAM, GIAY, CHAY_BO), List.of(), 1);

        client.get()
                .uri("/api/v1/listings?category_path=nam")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.totalItems")
                .isEqualTo(2)
                .jsonPath("$.totalPages")
                .isEqualTo(1)
                .jsonPath("$.page")
                .isEqualTo(1)
                .jsonPath("$.perPage")
                .isEqualTo(24)
                // Mới nhất trước (US-03 #1)
                .jsonPath("$.items[0].variantCode")
                .isEqualTo("giachb")
                .jsonPath("$.items[0].compareAtPrice")
                .doesNotExist()
                .jsonPath("$.items[1].url")
                .isEqualTo("/san-pham/san-pham-giaden")
                .jsonPath("$.items[1].imageUrl")
                .isEqualTo("/sample/giaden-1.webp")
                .jsonPath("$.items[1].price")
                .isEqualTo(750_000)
                .jsonPath("$.items[1].compareAtPrice")
                .isEqualTo(1_000_000)
                .jsonPath("$.items[1].discountPercent")
                .isEqualTo(25)
                .jsonPath("$.items[1].colorCount")
                .isEqualTo(2)
                // Danh mục con ẩn (Phụ kiện) không có trong facet
                .jsonPath("$.facets.subcategory.length()")
                .isEqualTo(1)
                .jsonPath("$.facets.subcategory[0].value")
                .isEqualTo("giay")
                .jsonPath("$.facets.subcategory[0].label")
                .isEqualTo("Giày")
                .jsonPath("$.facets.subcategory[0].count")
                .isEqualTo(2)
                .jsonPath("$.facets.color[0].value")
                .isEqualTo("BLACK")
                .jsonPath("$.facets.color[0].label")
                .isEqualTo("Đen")
                .jsonPath("$.facets.price.min")
                .isEqualTo(750_000)
                .jsonPath("$.facets.price.max")
                .isEqualTo(990_000);
    }

    @Test
    void US01_AC3_danh_muc_an_hoac_khong_co_tra_404() {
        client.get()
                .uri("/api/v1/listings?category_path=nu")
                .exchange()
                .expectStatus()
                .isNotFound()
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("NOT_FOUND");
        client.get()
                .uri("/api/v1/listings?category_path=nam/phu-kien")
                .exchange()
                .expectStatus()
                .isNotFound();
    }

    @Test
    void US02_AC8_nu_va_chay_bo_ra_giay_chay_bo_nu_hoac_unisex() {
        insertRow("chbnam", "BLACK", "MEN", null, 900_000, 0, List.of(NAM, GIAY, CHAY_BO), List.of("41"), 0);
        insertRow("chbuni", "WHITE", "UNISEX", null, 900_000, 0, List.of(NAM, GIAY, CHAY_BO), List.of("41"), 1);
        insertRow("giaunx", "NAVY", "UNISEX", null, 900_000, 0, List.of(NAM, GIAY), List.of("41"), 2);

        client.get()
                .uri("/api/v1/listings?category_path=nam/giay&gender=WOMEN&subcategory=chay-bo")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.totalItems")
                .isEqualTo(1)
                .jsonPath("$.items[0].variantCode")
                .isEqualTo("chbuni")
                // Facet đối tượng bỏ bộ lọc đối tượng: Nam = MEN + UNISEX, Nữ = UNISEX
                .jsonPath("$.facets.gender[0].value")
                .isEqualTo("MEN")
                .jsonPath("$.facets.gender[0].count")
                .isEqualTo(2)
                .jsonPath("$.facets.gender[1].value")
                .isEqualTo("WOMEN")
                .jsonPath("$.facets.gender[1].count")
                .isEqualTo(1);
    }

    @Test
    void US05_AC1_AC3_mac_dinh_24_the_moi_trang_trang_2_xem_tiep() {
        for (int i = 0; i < 25; i++) {
            insertRow("ma%04d".formatted(i), "BLACK", "MEN", null, 500_000, 0, List.of(NAM, GIAY), List.of(), i);
        }

        client.get()
                .uri("/api/v1/listings?category_path=nam/giay")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.items.length()")
                .isEqualTo(24)
                .jsonPath("$.totalItems")
                .isEqualTo(25)
                .jsonPath("$.totalPages")
                .isEqualTo(2);
        client.get()
                .uri("/api/v1/listings?category_path=nam/giay&page=2")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.items.length()")
                .isEqualTo(1)
                .jsonPath("$.items[0].variantCode")
                .isEqualTo("ma0000");
    }

    @Test
    void tham_so_sai_dinh_dang_tra_400() {
        client.get()
                .uri("/api/v1/listings?category_path=nam&color=XANH")
                .exchange()
                .expectStatus()
                .isBadRequest()
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("VALIDATION_FAILED");
    }

    private void insertCategory(
            UUID id, @Nullable UUID parentId, String name, String path, int depth, int sortOrder, boolean visible) {
        jdbc.sql("""
                        INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order, visible)
                        VALUES (:id, :parentId, :name, :slug, :path, :depth, :sortOrder, :visible)""")
                .param("id", id)
                .param("parentId", parentId)
                .param("name", name)
                .param("slug", path.substring(path.lastIndexOf('/') + 1))
                .param("path", path)
                .param("depth", depth)
                .param("sortOrder", sortOrder)
                .param("visible", visible)
                .update();
    }

    private void insertRow(
            String code,
            String colorFamily,
            String gender,
            @Nullable Long compareAtPrice,
            long price,
            int discountPercent,
            List<UUID> categoryIds,
            List<String> inStock,
            int daysAfterLaunch) {
        int number = nextVariant++;
        jdbc.sql("""
                        INSERT INTO catalog.listing_variant
                          (variant_id, product_id, variant_code, url_path, product_name, color_name, color_family,
                           image_key, image_alt, price, compare_at_price, discount_percent, gender, category_ids,
                           launched_at, color_count, sizes, in_stock_sizes, search_text)
                        VALUES
                          (:variantId, :productId, :code, :urlPath, :name, 'Màu', :colorFamily,
                           :imageKey, 'Ảnh', :price, :compareAtPrice, :discountPercent, :gender,
                           CAST(:categoryIds AS uuid[]), :launchedAt, 2, CAST(:sizes AS text[]),
                           CAST(:inStock AS text[]), :name)""")
                .param("variantId", UUID.fromString("019abcde-0000-7000-8000-%012d".formatted(1000 + number)))
                .param("productId", UUID.fromString("019abcde-0000-7000-8000-%012d".formatted(2000 + number)))
                .param("code", code)
                .param("urlPath", "san-pham-" + code)
                .param("name", "Sản phẩm " + code)
                .param("colorFamily", colorFamily)
                .param("imageKey", "sample/" + code + "-1.webp")
                .param("price", price)
                .param("compareAtPrice", compareAtPrice)
                .param("discountPercent", discountPercent)
                .param("gender", gender)
                .param("categoryIds", categoryIds.stream().map(UUID::toString).toArray(String[]::new))
                .param(
                        "launchedAt",
                        LAUNCHED_AT.plusSeconds(86_400L * daysAfterLaunch).atOffset(ZoneOffset.UTC))
                .param("sizes", new String[] {"40", "41", "42"})
                .param("inStock", inStock.toArray(String[]::new))
                .update();
    }
}
