package com.fashionshop.catalog.listing.application.dto;

import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Tham số của trang danh sách và tìm kiếm (SRS-CAT-11, 12), đã qua kiểm định dạng ở tầng web. Giá trị nhóm màu, đối tượng, cách sắp
 * là tên hằng ({@code BLACK}, {@code WOMEN}, {@code NEWEST}): chữ ký use case không lộ kiểu domain (ARCH-12).
 *
 * @param categoryPath danh mục đang xem; null khi tìm trên mọi danh mục. Có ít nhất một trong {@code categoryPath},
 *     {@code q}
 * @param q từ khoá khách gõ, chưa chuẩn hoá, có ít nhất một từ ({@code SearchTerms.hasWords}); null khi không tìm
 * @param sort {@code RELEVANCE} chỉ khi có {@code q}
 * @param page bắt đầu từ 1 (SRS-GEN mục 2)
 */
public record ListingQuery(
        @Nullable String categoryPath,
        @Nullable String q,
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
        if (categoryPath == null && q == null) {
            throw new IllegalArgumentException("Cần categoryPath hoặc q");
        }
        sizes = List.copyOf(sizes);
        colors = List.copyOf(colors);
        genders = List.copyOf(genders);
        subcategories = List.copyOf(subcategories);
        Objects.requireNonNull(sort, "sort");
    }
}
