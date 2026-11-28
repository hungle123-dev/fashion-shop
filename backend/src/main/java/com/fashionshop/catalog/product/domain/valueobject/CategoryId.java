package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id danh mục chính, phụ của sản phẩm. Khai riêng, không import {@code CategoryId} của context {@code category} (luật 3, ARCH-17). */
public record CategoryId(UUID value) implements ValueObject {

    public CategoryId {
        Objects.requireNonNull(value, "value");
    }
}
