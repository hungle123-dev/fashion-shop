package com.fashionshop.catalog.product.application.dto;

import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Một màu trong {@link ProductListingView}.
 *
 * @param path path trần của trang màu này ({@code ao-thun-co-tron-cotton-den-x1a2b3}), frontend ghép {@code /san-pham/}
 * @param colorFamily một trong 14 nhóm màu SRS-CAT-03
 * @param status {@code ACTIVE}, {@code DISCONTINUED}
 * @param discountPercent % giảm theo SRS-CAT-05, 0 khi không có giá so sánh
 * @param coverImage ảnh đầu tiên (ảnh đại diện); null khi chưa có ảnh
 * @param sizes nhãn size theo thứ tự hiển thị ({@code size_sort})
 */
public record VariantListingView(
        UUID id,
        String code,
        String path,
        String colorName,
        String colorFamily,
        String status,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        @Nullable ImageView coverImage,
        List<String> sizes) {

    public VariantListingView {
        sizes = List.copyOf(sizes);
    }

    /** @param storageKey khoá trong kho ảnh; URL đầy đủ do nơi trả API ghép (SRS-CAT-17, tiền tố {@code sample/}) */
    public record ImageView(String storageKey, String alt) {}
}
