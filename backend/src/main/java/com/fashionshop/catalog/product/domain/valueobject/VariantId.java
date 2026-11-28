package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id của biến thể (màu). */
public record VariantId(UUID value) implements ValueObject {

    public VariantId {
        Objects.requireNonNull(value, "value");
    }
}
