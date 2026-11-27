package com.fashionshop.api;

import com.fashionshop.TestcontainersConfiguration;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Cây danh mục qua HTTP với ứng dụng đầy đủ: migration catalog → adapter → domain → controller (lát C1). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Import(TestcontainersConfiguration.class)
class CategoryApiIT {

    private static final UUID NAM = UUID.fromString("019abcde-0000-7000-8000-000000000001");
    private static final UUID GIAY = UUID.fromString("019abcde-0000-7000-8000-000000000002");
    private static final UUID CHAY_BO = UUID.fromString("019abcde-0000-7000-8000-000000000003");
    private static final UUID NU = UUID.fromString("019abcde-0000-7000-8000-000000000004");
    private static final UUID DAM = UUID.fromString("019abcde-0000-7000-8000-000000000005");

    private final RestTestClient client;
    private final JdbcClient jdbc;

    CategoryApiIT(RestTestClient client, JdbcClient jdbc) {
        this.client = client;
        this.jdbc = jdbc;
    }

    @AfterEach
    void xoaDuLieu() {
        // Server chạy ở luồng khác nên test không rollback được, phải tự xoá. Một câu là đủ: khoá ngoại NO ACTION
        // (mặc định) được kiểm ở cuối câu lệnh, lúc đó cả cha lẫn con đã cùng bị xoá. category_redirect tự xoá theo
        // (ON DELETE CASCADE)
        jdbc.sql("DELETE FROM catalog.category").update();
    }

    @Test
    void US01_AC1_cay_du_cac_cap_theo_thu_tu_admin_dat() {
        insert(NU, null, "Nữ", "nu", 0, 2, true);
        insert(NAM, null, "Nam", "nam", 0, 1, true);
        insert(GIAY, NAM, "Giày", "nam/giay", 1, 0, true);
        insert(CHAY_BO, GIAY, "Chạy bộ", "nam/giay/chay-bo", 2, 0, true);

        client.get()
                .uri("/api/v1/categories/tree")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.length()")
                .isEqualTo(2)
                .jsonPath("$[0].name")
                .isEqualTo("Nam")
                .jsonPath("$[0].children[0].name")
                .isEqualTo("Giày")
                .jsonPath("$[0].children[0].children[0].path")
                .isEqualTo("nam/giay/chay-bo")
                .jsonPath("$[0].children[0].children[0].children.length()")
                .isEqualTo(0)
                .jsonPath("$[1].name")
                .isEqualTo("Nữ");
    }

    @Test
    void US01_AC3_danh_muc_an_khong_co_trong_cay_cung_ca_nhanh_con() {
        insert(NAM, null, "Nam", "nam", 0, 0, true);
        insert(GIAY, NAM, "Giày", "nam/giay", 1, 0, false);
        insert(CHAY_BO, GIAY, "Chạy bộ", "nam/giay/chay-bo", 2, 0, true);
        insert(NU, null, "Nữ", "nu", 0, 1, false);
        insert(DAM, NU, "Đầm", "nu/dam", 1, 0, true);

        client.get()
                .uri("/api/v1/categories/tree")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.length()")
                .isEqualTo(1)
                .jsonPath("$[0].name")
                .isEqualTo("Nam")
                .jsonPath("$[0].children.length()")
                .isEqualTo(0);
    }

    // --- categories/resolve (lát C2, SRS-CAT-07) ---

    @Test
    void resolve_tra_danh_muc_kem_breadcrumb_va_con() {
        insert(NAM, null, "Nam", "nam", 0, 0, true);
        insert(GIAY, NAM, "Giày", "nam/giay", 1, 0, true);
        insert(CHAY_BO, GIAY, "Chạy bộ", "nam/giay/chay-bo", 2, 0, true);

        client.get()
                .uri("/api/v1/categories/resolve?path={path}", "nam/giay")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .jsonPath("$.id")
                .isEqualTo(GIAY.toString())
                .jsonPath("$.breadcrumb[*].name")
                .isEqualTo(List.of("Nam", "Giày"))
                .jsonPath("$.children[0].path")
                .isEqualTo("nam/giay/chay-bo")
                .jsonPath("$.seoTitle")
                .doesNotExist();
    }

    @Test
    void US29_AC3_path_cu_tra_redirect_to_path_moi() {
        insert(GIAY, null, "Giày chạy bộ", "giay-chay-bo", 0, 0, true);
        addRedirect("giay-chay", GIAY);

        client.get()
                .uri("/api/v1/categories/resolve?path={path}", "giay-chay")
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody()
                .json("""
                        { "redirectTo": "/danh-muc/giay-chay-bo" }""", JsonCompareMode.STRICT);
    }

    @Test
    void US01_AC3_danh_muc_an_tra_404_not_found() {
        insert(NU, null, "Nữ", "nu", 0, 0, false);
        insert(DAM, NU, "Đầm", "nu/dam", 1, 0, true);

        client.get()
                .uri("/api/v1/categories/resolve?path={path}", "nu/dam")
                .exchange()
                .expectStatus()
                .isNotFound()
                .expectHeader()
                .contentType("application/problem+json")
                .expectBody()
                .jsonPath("$.code")
                .isEqualTo("NOT_FOUND");
    }

    private void addRedirect(String oldPath, UUID categoryId) {
        jdbc.sql("INSERT INTO catalog.category_redirect (old_path, category_id) VALUES (:oldPath, :categoryId)")
                .param("oldPath", oldPath)
                .param("categoryId", categoryId)
                .update();
    }

    private void insert(
            UUID id, @Nullable UUID parentId, String name, String path, int depth, int sortOrder, boolean visible) {
        String slug = path.substring(path.lastIndexOf('/') + 1);
        jdbc.sql("""
                        INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order, visible)
                        VALUES (:id, :parentId, :name, :slug, :path, :depth, :sortOrder, :visible)""")
                .param("id", id)
                .param("parentId", parentId)
                .param("name", name)
                .param("slug", slug)
                .param("path", path)
                .param("depth", depth)
                .param("sortOrder", sortOrder)
                .param("visible", visible)
                .update();
    }
}
