package com.fashionshop.catalog.category.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;

/** Một nút của cây hiển thị: danh mục và các con đã lọc, đã sắp (do {@link CategoryTree} dựng). */
public record CategoryNode(CategoryOutline outline, List<CategoryNode> children) implements ValueObject {

    public CategoryNode {
        Objects.requireNonNull(outline, "outline");
        children = List.copyOf(children);
    }
}
