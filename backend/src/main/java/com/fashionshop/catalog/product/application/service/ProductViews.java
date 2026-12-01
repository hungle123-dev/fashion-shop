package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.ProductDetailView;
import com.fashionshop.catalog.product.application.dto.ProductListingView;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.application.dto.SkuView;
import com.fashionshop.catalog.product.application.dto.VariantListingView;
import com.fashionshop.catalog.product.application.dto.VariantSkuView;
import com.fashionshop.catalog.product.application.dto.VariantView;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.model.Sku;
import com.fashionshop.catalog.product.domain.model.Variant;
import com.fashionshop.catalog.product.domain.model.VariantImage;
import com.fashionshop.catalog.product.domain.model.VariantStatus;
import com.fashionshop.catalog.product.domain.valueobject.CategoryId;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.VariantPath;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.common.domain.valueobject.Money;
import java.util.List;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * Đổi domain sang View, dùng chung cho mọi service của context product (SRS 12 mục 14.3). Không đặt
 * {@code from(Product)} trong {@link ProductView}: dto sẽ phụ thuộc domain (ARCH-12).
 *
 * <p>Đổi Command sang domain thì để {@code private} trong service dùng nó, vì mỗi Command chỉ một service nhận.
 */
final class ProductViews {

    /** Route trang sản phẩm của Storefront (10-frontend), cùng tiền tố với {@code items[].url} của danh sách. */
    private static final String PRODUCT_ROUTE = "/san-pham/";

    private ProductViews() {}

    /** @param version version sau khi lưu, do port trả về (SRS-CODE-24) */
    static ProductView from(Product product, int version) {
        return new ProductView(
                product.id().value(),
                product.details().name(),
                product.slug().value(),
                product.status().name(),
                version,
                product.variants().stream().map(ProductViews::from).toList());
    }

    private static VariantView from(Variant variant) {
        VariantPrice price = variant.price();
        @Nullable Money compareAtPrice = price.compareAtPrice();
        return new VariantView(
                variant.id().value(),
                variant.code().value(),
                variant.color().name(),
                variant.status().name(),
                price.price().amount(),
                compareAtPrice == null ? null : compareAtPrice.amount(),
                price.discountPercent(),
                variant.skus().stream().map(ProductViews::from).toList());
    }

    private static VariantSkuView from(Sku sku) {
        return new VariantSkuView(
                sku.id().value(), sku.code().value(), sku.size().value());
    }

    /** Mọi SKU của sản phẩm cho {@code SkuQueryUseCase}. URL ghép giống API danh sách (SRS-CAT-11, SRS-CAT-17). */
    static List<SkuView> skus(Product product) {
        boolean productActive = product.status() == ProductStatus.ACTIVE;
        return product.variants().stream()
                .flatMap(variant -> skus(product, variant, productActive).stream())
                .toList();
    }

    private static List<SkuView> skus(Product product, Variant variant, boolean productActive) {
        @Nullable
        VariantImage cover =
                variant.images().isEmpty() ? null : variant.images().getFirst();
        @Nullable String imageUrl = cover == null ? null : "/" + cover.storageKey();
        String productUrl = PRODUCT_ROUTE
                + VariantPath.of(product.slug(), variant.color(), variant.code())
                        .value();
        boolean purchasable = productActive && variant.status() == VariantStatus.ACTIVE;
        return variant.skus().stream()
                .map(sku -> new SkuView(
                        sku.id().value(),
                        sku.code().value(),
                        sku.size().value(),
                        variant.id().value(),
                        variant.code().value(),
                        product.details().name(),
                        variant.color().name(),
                        imageUrl,
                        productUrl,
                        variant.price().price().amount(),
                        purchasable))
                .toList();
    }

    static ProductListingView forListing(Product product) {
        ProductDetails details = product.details();
        return new ProductListingView(
                product.id().value(),
                details.name(),
                product.status().name(),
                details.gender().name(),
                product.launchedAt(),
                details.primaryCategoryId().value(),
                details.secondaryCategoryIds().stream().map(CategoryId::value).collect(Collectors.toSet()),
                product.variants().stream()
                        .map(variant -> forListing(product, variant))
                        .toList());
    }

    private static VariantListingView forListing(Product product, Variant variant) {
        VariantPrice price = variant.price();
        @Nullable Money compareAtPrice = price.compareAtPrice();
        @Nullable
        VariantImage cover =
                variant.images().isEmpty() ? null : variant.images().getFirst();
        return new VariantListingView(
                variant.id().value(),
                variant.code().value(),
                VariantPath.of(product.slug(), variant.color(), variant.code()).value(),
                variant.color().name(),
                variant.color().family().name(),
                variant.status().name(),
                price.price().amount(),
                compareAtPrice == null ? null : compareAtPrice.amount(),
                price.discountPercent(),
                cover == null ? null : new VariantListingView.ImageView(cover.storageKey(), cover.alt()),
                variant.skus().stream().map(sku -> sku.size().value()).toList());
    }

    /** Đủ dữ liệu cho trang chi tiết biến thể (SRS-CAT-13); ảnh, SKU giữ thứ tự aggregate đã sắp. */
    static ProductDetailView detail(Product product, @Nullable SizeChartView sizeChart) {
        ProductDetails details = product.details();
        return new ProductDetailView(
                product.id().value(),
                details.name(),
                product.status().name(),
                details.description(),
                details.material(),
                details.care(),
                details.gender().name(),
                details.primaryCategoryId().value(),
                sizeChart,
                product.variants().stream()
                        .map(variant -> detail(product, variant))
                        .toList());
    }

    private static ProductDetailView.VariantDetail detail(Product product, Variant variant) {
        VariantPrice price = variant.price();
        @Nullable Money compareAtPrice = price.compareAtPrice();
        return new ProductDetailView.VariantDetail(
                variant.id().value(),
                variant.code().value(),
                VariantPath.of(product.slug(), variant.color(), variant.code()).value(),
                variant.color().name(),
                variant.color().hex(),
                variant.status().name(),
                price.price().amount(),
                compareAtPrice == null ? null : compareAtPrice.amount(),
                price.discountPercent(),
                variant.images().stream()
                        .map(image -> new ProductDetailView.ImageDetail(
                                image.storageKey(), image.alt(), image.width(), image.height()))
                        .toList(),
                variant.skus().stream()
                        .map(sku -> new ProductDetailView.SkuDetail(
                                sku.id().value(), sku.size().value()))
                        .toList());
    }
}
