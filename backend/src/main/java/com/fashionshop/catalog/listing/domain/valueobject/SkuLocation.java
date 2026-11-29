package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;

/** SKU thuộc biến thể nào, size nào; lấy từ context product. */
public record SkuLocation(VariantId variantId, String size) implements ValueObject {

    public SkuLocation {
        Objects.requireNonNull(variantId, "variantId");
        Objects.requireNonNull(size, "size");
    }
}
