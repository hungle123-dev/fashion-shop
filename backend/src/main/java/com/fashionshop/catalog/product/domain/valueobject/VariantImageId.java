package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id của ảnh biến thể. */
public record VariantImageId(UUID value) implements ValueObject {

    public VariantImageId {
        Objects.requireNonNull(value, "value");
    }
}
