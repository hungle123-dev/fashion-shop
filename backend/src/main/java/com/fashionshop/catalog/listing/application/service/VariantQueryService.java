package com.fashionshop.catalog.listing.application.service;

import com.fashionshop.catalog.listing.application.dto.VariantDetailView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.BreadcrumbView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ColorView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ImageView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ProductView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.SizeChartView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.SkuView;
import com.fashionshop.catalog.listing.application.port.driven.CategorySnapshotPort;
import com.fashionshop.catalog.listing.application.port.driven.ListingReadPort;
import com.fashionshop.catalog.listing.application.port.driven.ProductDetailPort;
import com.fashionshop.catalog.listing.application.port.driving.VariantQueryUseCase;
import com.fashionshop.catalog.listing.domain.exception.ListingVariantNotFoundException;
import com.fashionshop.catalog.listing.domain.model.VariantPagePolicy;
import com.fashionshop.catalog.listing.domain.valueobject.ProductDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantCode;
import com.fashionshop.catalog.listing.domain.valueobject.VariantDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantPage;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategories;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Trang chi tiết biến thể (SRS-CAT-13): giải mã → nạp sản phẩm (product) → luật trang mở được (SRS-CAT-02) → luật hiển
 * thị cho ô chọn màu và breadcrumb (category) → {@code anySizeInStock} (bảng đọc). Đặt ở listing vì cần cả product,
 * category và bảng đọc; listing ở trên cả hai nên không sinh vòng phụ thuộc (SRS-CODE-36, ARCH-20).
 */
@Service
class VariantQueryService implements VariantQueryUseCase {

    /** Route trang màu của Storefront, như {@code items[].url} của danh sách. */
    private static final String PRODUCT_PAGE_PREFIX = "/san-pham/";

    private final ProductDetailPort products;
    private final CategorySnapshotPort categories;
    private final ListingReadPort listing;

    VariantQueryService(ProductDetailPort products, CategorySnapshotPort categories, ListingReadPort listing) {
        this.products = products;
        this.categories = categories;
        this.listing = listing;
    }

    @Override
    @Transactional(readOnly = true)
    public VariantDetailView detail(String rawCode) {
        VariantCode code = VariantCode.parse(rawCode).orElseThrow(() -> new ListingVariantNotFoundException(rawCode));
        ProductDetailSnapshot product =
                products.findByVariantCode(code).orElseThrow(() -> new ListingVariantNotFoundException(rawCode));
        VariantDetailSnapshot current =
                product.openableVariant(code).orElseThrow(() -> new ListingVariantNotFoundException(rawCode));
        VariantPage page =
                new VariantPagePolicy(VisibleCategories.from(categories.findVisible())).pageOf(product, current);

        return new VariantDetailView(
                current.code(),
                PRODUCT_PAGE_PREFIX + current.path(),
                product.status().name(),
                page.purchasable(),
                new ProductView(
                        product.id().value(),
                        product.name(),
                        product.description(),
                        product.material(),
                        product.care(),
                        product.gender()),
                current.colorName(),
                current.colorHex(),
                current.price(),
                current.compareAtPrice(),
                current.discountPercent(),
                current.images().stream()
                        .map(image -> new ImageView(image.key(), image.alt(), image.width(), image.height()))
                        .toList(),
                page.colors().stream()
                        .map(color -> new ColorView(
                                color.code(),
                                color.colorName(),
                                color.colorHex(),
                                PRODUCT_PAGE_PREFIX + color.path(),
                                color.id().equals(current.id())))
                        .toList(),
                current.skus().stream()
                        .map(sku -> new SkuView(sku.id(), sku.size()))
                        .toList(),
                sizeChart(product.sizeChart()),
                page.breadcrumb().stream()
                        .map(category -> new BreadcrumbView(category.name(), category.path()))
                        .toList(),
                page.purchasable() && listing.hasInStockSize(current.id()));
    }

    private static @Nullable SizeChartView sizeChart(ProductDetailSnapshot.@Nullable SizeChart chart) {
        return chart == null ? null : new SizeChartView(chart.name(), chart.columns(), chart.rows());
    }
}
