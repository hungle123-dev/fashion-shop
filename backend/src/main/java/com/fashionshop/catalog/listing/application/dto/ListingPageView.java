package com.fashionshop.catalog.listing.application.dto;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** Một trang danh sách kèm facet (SRS-CAT-11). */
public record ListingPageView(
        List<ItemView> items, int page, int perPage, long totalItems, int totalPages, FacetsView facets) {

    public ListingPageView {
        items = List.copyOf(items);
    }

    /**
     * Một thẻ sản phẩm.
     *
     * @param url URL trang màu đầy đủ ({@code /san-pham/…}), frontend dùng thẳng làm link (02-catalog quy ước path)
     * @param imageKey khoá ảnh; tầng web ghép URL
     */
    public record ItemView(
            String variantCode,
            String url,
            String productName,
            String colorName,
            String imageKey,
            String imageAlt,
            long price,
            @Nullable Long compareAtPrice,
            int discountPercent,
            int colorCount) {}

    /** @param price null khi không có dòng nào để tính khoảng giá */
    public record FacetsView(
            List<FacetValueView> size,
            List<FacetValueView> color,
            List<FacetValueView> gender,
            List<FacetValueView> subcategory,
            @Nullable PriceRangeView price) {

        public FacetsView {
            size = List.copyOf(size);
            color = List.copyOf(color);
            gender = List.copyOf(gender);
            subcategory = List.copyOf(subcategory);
        }
    }

    public record FacetValueView(String value, @Nullable String label, long count) {}

    public record PriceRangeView(long min, long max) {}
}
