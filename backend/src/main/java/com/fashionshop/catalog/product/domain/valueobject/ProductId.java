package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id của sản phẩm (SRS-CODE-12). */
public record ProductId(UUID value) implements ValueObject {

    public ProductId {
        Objects.requireNonNull(value, "value");
    }
}
