package com.fashionshop.catalog.product.application.dto;

import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/** Một màu trong {@link ProductView}. {@code discountPercent} tính theo SRS-CAT-05, 0 khi không có giá so sánh. */
public record VariantView(
        UUID id,
        String code,
        String colorName,
        String status,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        List<VariantSkuView> skus) {

    public VariantView {
        skus = List.copyOf(skus);
    }
}
