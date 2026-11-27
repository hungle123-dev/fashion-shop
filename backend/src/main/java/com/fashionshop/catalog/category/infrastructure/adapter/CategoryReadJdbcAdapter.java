package com.fashionshop.catalog.category.infrastructure.adapter;

import com.fashionshop.catalog.category.application.port.driven.CategoryReadPort;
import com.fashionshop.catalog.category.domain.valueobject.CategoryId;
import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import com.fashionshop.catalog.category.domain.valueobject.CategoryPath;
import com.fashionshop.catalog.category.domain.valueobject.CategorySeo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class CategoryReadJdbcAdapter implements CategoryReadPort {

    // Không WHERE visible, không ORDER BY: lọc nhánh ẩn và sắp theo Collator là luật nghiệp vụ, nằm ở CategoryTree
    private static final String SELECT_ALL_OUTLINES = """
            SELECT id, parent_id, name, path, sort_order, visible, seo_title, seo_description
            FROM catalog.category""";

    private final JdbcClient jdbc;

    CategoryReadJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<CategoryOutline> findAllOutlines() {
        return jdbc.sql(SELECT_ALL_OUTLINES)
                .query((row, rowNumber) -> toOutline(row))
                .list();
    }

    @Override
    public Optional<CategoryId> findRedirect(CategoryPath oldPath) {
        return jdbc.sql("SELECT category_id FROM catalog.category_redirect WHERE old_path = :oldPath")
                .param("oldPath", oldPath.value())
                .query(UUID.class)
                .optional()
                .map(CategoryId::new);
    }

    private static CategoryOutline toOutline(ResultSet row) throws SQLException {
        UUID parentId = row.getObject("parent_id", UUID.class);
        return new CategoryOutline(
                new CategoryId(row.getObject("id", UUID.class)),
                parentId == null ? null : new CategoryId(parentId),
                row.getString("name"),
                // Path trong DB do hệ thống sinh nên đã chuẩn: dùng constructor, không qua parse (SRS-CAT-07)
                new CategoryPath(row.getString("path")),
                row.getInt("sort_order"),
                row.getBoolean("visible"),
                new CategorySeo(row.getString("seo_title"), row.getString("seo_description")));
    }
}
