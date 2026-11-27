package com.fashionshop.catalog.adapter.out.persistence;

import com.fashionshop.catalog.application.port.out.CategoryReadModel;
import com.fashionshop.catalog.domain.CategoryOutline;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Đọc danh mục bằng {@link JdbcClient} (SRS-CODE-17). Chỉ lấy cột: không lọc danh mục ẩn, không sắp xếp, vì đó là
 * luật nghiệp vụ của {@code CategoryTree}.
 */
@Component
class JdbcCategoryReadModel implements CategoryReadModel {

    private final JdbcClient jdbc;

    JdbcCategoryReadModel(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CategoryOutline> findAllOutlines() {
        return jdbc.sql("""
                        SELECT id, parent_id, name, path, sort_order, visible
                        FROM catalog.category
                        """)
                .query((rs, rowNum) -> new CategoryOutline(
                        rs.getObject("id", UUID.class),
                        rs.getObject("parent_id", UUID.class),
                        rs.getString("name"),
                        rs.getString("path"),
                        rs.getInt("sort_order"),
                        rs.getBoolean("visible")))
                .list();
    }
}
