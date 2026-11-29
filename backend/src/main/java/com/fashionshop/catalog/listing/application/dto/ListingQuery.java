package com.fashionshop.catalog.listing.application.dto;

import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Tham số của trang danh sách (SRS-CAT-11), đã qua kiểm định dạng ở tầng web. Giá trị nhóm màu, đối tượng, cách sắp
 * là tên hằng ({@code BLACK}, {@code WOMEN}, {@code NEWEST}): chữ ký use case không lộ kiểu domain (ARCH-12).
 *
 * @param page bắt đầu từ 1 (SRS-GEN mục 2)
 */
public record ListingQuery(
        String categoryPath,
        List<String> sizes,
        List<String> colors,
        @Nullable Long priceMin,
        @Nullable Long priceMax,
        List<String> genders,
        List<String> subcategories,
        String sort,
        int page,
        int perPage) {

    public ListingQuery {
        Objects.requireNonNull(categoryPath, "categoryPath");
        sizes = List.copyOf(sizes);
        colors = List.copyOf(colors);
        genders = List.copyOf(genders);
        subcategories = List.copyOf(subcategories);
        Objects.requireNonNull(sort, "sort");
    }
}
