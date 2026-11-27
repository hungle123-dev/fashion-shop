package com.fashionshop.catalog.category.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id của danh mục (SRS-CODE-12): bọc UUID để không truyền nhầm sang chỗ cần id loại khác. */
public record CategoryId(UUID value) implements ValueObject {

    public CategoryId {
        Objects.requireNonNull(value, "value");
    }
}
