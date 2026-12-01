package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.listing.application.port.driven.ProductDetailPort;
import com.fashionshop.catalog.listing.domain.model.ProductStatus;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ProductDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.ProductId;
import com.fashionshop.catalog.listing.domain.valueobject.VariantCode;
import com.fashionshop.catalog.listing.domain.valueobject.VariantDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.product.application.dto.ProductDetailView;
import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.application.port.driving.ProductQueryUseCase;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/** Gọi use case của context product rồi đổi dto của nó sang kiểu của listing (SRS-CODE-37). */
@Component
class ProductDetailAdapter implements ProductDetailPort {

    /** Tên trạng thái biến thể của product. Chỉ đổi kiểu ở đây; luật hiển thị nằm ở domain listing. */
    private static final String ACTIVE = "ACTIVE";

    private final ProductQueryUseCase productQuery;

    ProductDetailAdapter(ProductQueryUseCase productQuery) {
        this.productQuery = productQuery;
    }

    @Override
    public Optional<ProductDetailSnapshot> findByVariantCode(VariantCode code) {
        return productQuery.findByVariantCode(code.value()).map(ProductDetailAdapter::toSnapshot);
    }

    private static ProductDetailSnapshot toSnapshot(ProductDetailView product) {
        return new ProductDetailSnapshot(
                new ProductId(product.id()),
                product.name(),
                ProductStatus.valueOf(product.status()),
                product.description(),
                product.material(),
                product.care(),
                product.gender(),
                new CategoryId(product.primaryCategoryId()),
                toSnapshot(product.sizeChart()),
                product.variants().stream()
                        .map(ProductDetailAdapter::toSnapshot)
                        .toList());
    }

    private static ProductDetailSnapshot.@Nullable SizeChart toSnapshot(@Nullable SizeChartView chart) {
        return chart == null ? null : new ProductDetailSnapshot.SizeChart(chart.name(), chart.columns(), chart.rows());
    }

    private static VariantDetailSnapshot toSnapshot(ProductDetailView.VariantDetail variant) {
        return new VariantDetailSnapshot(
                new VariantId(variant.id()),
                variant.code(),
                variant.path(),
                variant.colorName(),
                variant.colorHex(),
                ACTIVE.equals(variant.status()),
                variant.price(),
                variant.compareAtPrice(),
                variant.discountPercent(),
                variant.images().stream()
                        .map(image -> new VariantDetailSnapshot.Image(
                                image.storageKey(), image.alt(), image.width(), image.height()))
                        .toList(),
                variant.skus().stream()
                        .map(sku -> new VariantDetailSnapshot.Sku(sku.id(), sku.size()))
                        .toList());
    }
}
