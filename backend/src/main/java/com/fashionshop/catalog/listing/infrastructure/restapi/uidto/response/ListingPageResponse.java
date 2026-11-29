package com.fashionshop.catalog.listing.infrastructure.restapi.uidto.response;

import com.fashionshop.catalog.listing.application.dto.ListingPageView;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * Schema {@code ListingPage} của {@code api/openapi.yaml} (SRS-CAT-11). Trường null ({@code compareAtPrice},
 * {@code label}, {@code facets.price}) bị bỏ khỏi body ({@code non_null}, SRS-CODE-19).
 */
public record ListingPageResponse(
        List<ListingItemResponse> items,
        int page,
        int perPage,
        long totalItems,
        int totalPages,
        ListingFacetsResponse facets) {

    public static ListingPageResponse from(ListingPageView view) {
        return new ListingPageResponse(
                view.items().stream().map(ListingItemResponse::from).toList(),
                view.page(),
                view.perPage(),
                view.totalItems(),
                view.totalPages(),
                ListingFacetsResponse.from(view.facets()));
    }

    /**
     * Một thẻ sản phẩm.
     *
     * @param imageUrl đường dẫn ảnh. Hiện mọi ảnh là ảnh mẫu khoá {@code sample/…}, Storefront phục vụ tĩnh ở
     *     {@code /sample/…} (SRS-CAT-17), nên chỉ ghép {@code /}. Khi có {@code common.media} thì đổi sang URL do nó
     *     dựng.
     */
    public record ListingItemResponse(
            String variantCode,
            String url,
            String productName,
            String colorName,
            String imageUrl,
            String imageAlt,
            long price,
            @Nullable Long compareAtPrice,
            int discountPercent,
            int colorCount) {

        static ListingItemResponse from(ListingPageView.ItemView view) {
            return new ListingItemResponse(
                    view.variantCode(),
                    view.url(),
                    view.productName(),
                    view.colorName(),
                    "/" + view.imageKey(),
                    view.imageAlt(),
                    view.price(),
                    view.compareAtPrice(),
                    view.discountPercent(),
                    view.colorCount());
        }
    }

    public record ListingFacetsResponse(
            List<FacetValueResponse> size,
            List<FacetValueResponse> color,
            List<FacetValueResponse> gender,
            List<FacetValueResponse> subcategory,
            @Nullable PriceRangeResponse price) {

        static ListingFacetsResponse from(ListingPageView.FacetsView view) {
            return new ListingFacetsResponse(
                    values(view.size()),
                    values(view.color()),
                    values(view.gender()),
                    values(view.subcategory()),
                    view.price() == null
                            ? null
                            : new PriceRangeResponse(
                                    view.price().min(), view.price().max()));
        }

        private static List<FacetValueResponse> values(List<ListingPageView.FacetValueView> values) {
            return values.stream()
                    .map(value -> new FacetValueResponse(value.value(), value.label(), value.count()))
                    .toList();
        }
    }

    public record FacetValueResponse(String value, @Nullable String label, long count) {}

    public record PriceRangeResponse(long min, long max) {}
}
