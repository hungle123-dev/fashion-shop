package com.fashionshop.inventory.stock.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id SKU của catalog. Inventory có kiểu riêng, không dùng {@code SkuId} của catalog (luật 3, ARCH-18). */
public record SkuId(UUID value) implements ValueObject {

    public SkuId {
        Objects.requireNonNull(value, "value");
    }
}
