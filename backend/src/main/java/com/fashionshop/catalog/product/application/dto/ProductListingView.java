package com.fashionshop.catalog.product.application.dto;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Dữ liệu thô của một sản phẩm để context {@code listing} dựng bảng đọc (SRS-CAT-09, 10). Gồm mọi sản phẩm, kể cả nháp
 * và ngừng bán: luật "biến thể hiển thị" (SRS-CAT-01) cần cả danh mục nên do listing áp, không lọc ở đây.
 *
 * @param status {@code DRAFT}, {@code ACTIVE}, {@code DISCONTINUED}
 * @param gender {@code MEN}, {@code WOMEN}, {@code KIDS}, {@code UNISEX}
 * @param launchedAt lần đầu {@code ACTIVE}; null khi chưa bán bao giờ
 * @param variants theo thứ tự hiển thị
 */
public record ProductListingView(
        UUID id,
        String name,
        String status,
        String gender,
        @Nullable Instant launchedAt,
        UUID primaryCategoryId,
        Set<UUID> secondaryCategoryIds,
        List<VariantListingView> variants) {

    public ProductListingView {
        secondaryCategoryIds = Set.copyOf(secondaryCategoryIds);
        variants = List.copyOf(variants);
    }
}
