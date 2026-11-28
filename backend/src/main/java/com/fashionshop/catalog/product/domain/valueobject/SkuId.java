package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id của SKU (size). Gửi cho inventory trong {@code SkuCreated} dưới dạng UUID trần (luật 3). */
public record SkuId(UUID value) implements ValueObject {

    public SkuId {
        Objects.requireNonNull(value, "value");
    }
}
