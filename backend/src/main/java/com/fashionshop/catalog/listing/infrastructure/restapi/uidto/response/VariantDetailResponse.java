package com.fashionshop.catalog.listing.infrastructure.restapi.uidto.response;

import com.fashionshop.catalog.listing.application.dto.VariantDetailView;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Schema {@code VariantDetail} của {@code api/openapi.yaml} (SRS-CAT-13). {@code compareAtPrice} null bị bỏ khỏi body
 * ({@code non_null}, SRS-CODE-19).
 */
public record VariantDetailResponse(
        String variantCode,
        String canonicalPath,
        String status,
        boolean purchasable,
        ProductResponse product,
        String colorName,
        String colorHex,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        List<ImageResponse> images,
        List<ColorResponse> colors,
        List<SkuResponse> skus,
        List<BreadcrumbResponse> breadcrumb,
        boolean anySizeInStock) {

    public static VariantDetailResponse from(VariantDetailView view) {
        VariantDetailView.ProductView product = view.product();
        return new VariantDetailResponse(
                view.variantCode(),
                view.canonicalPath(),
                view.status(),
                view.purchasable(),
                new ProductResponse(
                        product.id(),
                        product.name(),
                        product.description(),
                        product.material(),
                        product.care(),
                        product.gender()),
                view.colorName(),
                view.colorHex(),
                view.price(),
                view.compareAtPrice(),
                view.discountPercent(),
                view.images().stream().map(ImageResponse::from).toList(),
                view.colors().stream()
                        .map(color -> new ColorResponse(
                                color.variantCode(),
                                color.colorName(),
                                color.colorHex(),
                                color.path(),
                                color.current()))
                        .toList(),
                view.skus().stream()
                        .map(sku -> new SkuResponse(sku.skuId(), sku.size()))
                        .toList(),
                view.breadcrumb().stream()
                        .map(category -> new BreadcrumbResponse(category.name(), category.path()))
                        .toList(),
                view.anySizeInStock());
    }

    public record ProductResponse(
            UUID id, String name, String description, String material, String care, String gender) {}

    /**
     * @param url đường dẫn ảnh. Hiện mọi ảnh là ảnh mẫu khoá {@code sample/…}, Storefront phục vụ tĩnh ở
     *     {@code /sample/…} (SRS-CAT-17), nên chỉ ghép {@code /}, như {@code ListingPageResponse}.
     */
    public record ImageResponse(String url, String alt, int width, int height) {

        static ImageResponse from(VariantDetailView.ImageView image) {
            return new ImageResponse("/" + image.key(), image.alt(), image.width(), image.height());
        }
    }

    public record ColorResponse(String variantCode, String colorName, String colorHex, String path, boolean current) {}

    public record SkuResponse(UUID skuId, String size) {}

    public record BreadcrumbResponse(String name, String path) {}
}
