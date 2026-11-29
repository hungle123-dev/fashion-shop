package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.listing.application.port.driven.ProductSnapshotPort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ProductId;
import com.fashionshop.catalog.listing.domain.valueobject.ProductSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.listing.domain.valueobject.VariantSnapshot;
import com.fashionshop.catalog.product.application.dto.ProductListingView;
import com.fashionshop.catalog.product.application.dto.VariantListingView;
import com.fashionshop.catalog.product.application.port.driving.ProductQueryUseCase;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/** Gọi use case của context product rồi đổi dto của nó sang kiểu của listing (SRS-CODE-37). */
@Component
class ProductSnapshotAdapter implements ProductSnapshotPort {

    /** Tên trạng thái của product. Chỉ đổi kiểu ở đây; luật "biến thể hiển thị" nằm ở {@code ListingPolicy}. */
    private static final String ACTIVE = "ACTIVE";

    private final ProductQueryUseCase productQuery;

    ProductSnapshotAdapter(ProductQueryUseCase productQuery) {
        this.productQuery = productQuery;
    }

    @Override
    public List<ProductSnapshot> findAll() {
        return productQuery.findAllForListing().stream()
                .map(ProductSnapshotAdapter::toSnapshot)
                .toList();
    }

    private static ProductSnapshot toSnapshot(ProductListingView product) {
        return new ProductSnapshot(
                new ProductId(product.id()),
                product.name(),
                ACTIVE.equals(product.status()),
                product.gender(),
                product.launchedAt(),
                new CategoryId(product.primaryCategoryId()),
                product.secondaryCategoryIds().stream().map(CategoryId::new).collect(Collectors.toSet()),
                product.variants().stream()
                        .map(ProductSnapshotAdapter::toSnapshot)
                        .toList());
    }

    private static VariantSnapshot toSnapshot(VariantListingView variant) {
        VariantListingView.ImageView cover = variant.coverImage();
        return new VariantSnapshot(
                new VariantId(variant.id()),
                variant.code(),
                variant.path(),
                variant.colorName(),
                variant.colorFamily(),
                ACTIVE.equals(variant.status()),
                variant.price(),
                variant.compareAtPrice(),
                variant.discountPercent(),
                cover == null ? null : new VariantSnapshot.CoverImage(cover.storageKey(), cover.alt()),
                variant.sizes());
    }
}
