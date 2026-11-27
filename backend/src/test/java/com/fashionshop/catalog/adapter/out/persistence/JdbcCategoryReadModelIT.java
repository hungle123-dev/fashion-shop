package com.fashionshop.catalog.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.domain.CategoryOutline;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** SQL đọc đúng cột trên bảng thật do Flyway tạo; không lọc danh mục ẩn (việc của CategoryTree). */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, JdbcCategoryReadModel.class})
class JdbcCategoryReadModelIT {

    private final JdbcClient jdbc;
    private final JdbcCategoryReadModel readModel;

    JdbcCategoryReadModelIT(JdbcClient jdbc, JdbcCategoryReadModel readModel) {
        this.jdbc = jdbc;
        this.readModel = readModel;
    }

    @Test
    void doc_moi_danh_muc_ke_ca_danh_muc_an() {
        UUID nam = UUID.randomUUID();
        UUID giay = UUID.randomUUID();
        insert(nam, null, "Nam", "nam", "nam", 0, 1, true);
        insert(giay, nam, "Giày", "giay", "nam/giay", 1, 0, false);

        assertThat(readModel.findAllOutlines())
                .containsExactlyInAnyOrder(
                        new CategoryOutline(nam, null, "Nam", "nam", 1, true),
                        new CategoryOutline(giay, nam, "Giày", "nam/giay", 0, false));
    }

    private void insert(
            UUID id,
            @Nullable UUID parentId,
            String name,
            String slug,
            String path,
            int depth,
            int sortOrder,
            boolean visible) {
        jdbc.sql("""
                        INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order, visible)
                        VALUES (:id, :parentId, :name, :slug, :path, :depth, :sortOrder, :visible)
                        """)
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
