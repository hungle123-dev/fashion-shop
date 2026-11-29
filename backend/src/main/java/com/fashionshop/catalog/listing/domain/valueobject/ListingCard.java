package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** Những cột của một dòng bảng đọc mà thẻ sản phẩm cần (SRS-CAT-11, {@code items[]}). */
public record ListingCard(
        String variantCode,
        String urlPath,
        String productName,
        String colorName,
        String imageKey,
        String imageAlt,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        int colorCount)
        implements ValueObject {

    public ListingCard {
        Objects.requireNonNull(variantCode, "variantCode");
        Objects.requireNonNull(urlPath, "urlPath");
        Objects.requireNonNull(productName, "productName");
        Objects.requireNonNull(colorName, "colorName");
        Objects.requireNonNull(imageKey, "imageKey");
        Objects.requireNonNull(imageAlt, "imageAlt");
    }
}
