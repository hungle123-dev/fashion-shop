package com.fashionshop.catalog.category.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Một dòng {@code catalog.category}, đủ cho cả cây và giải URL (thiết kế lát C1, C2). Là value object chứ không phải
 * aggregate: lát đọc không đổi dữ liệu nên không nạp aggregate {@code Category} (SRS-CODE-17).
 *
 * @param parentId null với danh mục gốc
 */
public record CategoryOutline(
        CategoryId id,
        @Nullable CategoryId parentId,
        String name,
        CategoryPath path,
        int sortOrder,
        boolean visible,
        CategorySeo seo)
        implements ValueObject {

    public CategoryOutline {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(seo, "seo");
    }

    public boolean isRoot() {
        return parentId == null;
    }
}
