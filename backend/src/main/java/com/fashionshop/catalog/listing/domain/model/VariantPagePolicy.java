package com.fashionshop.catalog.listing.domain.model;

import com.fashionshop.catalog.listing.domain.valueobject.ProductDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantPage;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategories;
import java.util.List;

/**
 * Tính phần trang chi tiết biến thể phụ thuộc luật hiển thị (SRS-CAT-13). Domain service (SRS-CODE-13): không gọi
 * port. Dùng lại {@link ListingPolicy#isVisible}: màu nào hiện trên trang danh mục thì cũng là màu có trong ô chọn màu.
 */
public final class VariantPagePolicy {

    private final ListingPolicy listing;
    private final VisibleCategories categories;

    public VariantPagePolicy(VisibleCategories categories) {
        this.listing = new ListingPolicy(categories);
        this.categories = categories;
    }

    /**
     * Ô chọn màu gồm màu hiển thị cộng màu đang xem (dù đã ẩn), để luôn có một ô được đánh dấu (US-07 #1, #3).
     *
     * <p>Giả định (tài liệu chưa nói): danh mục chính bị ẩn thì trang vẫn mở theo SRS-CAT-02, nhưng không mua được (biến
     * thể không còn hiển thị) và breadcrumb rỗng, vì link breadcrumb sẽ dẫn vào trang danh mục 404.
     */
    public VariantPage pageOf(ProductDetailSnapshot product, VariantDetailSnapshot current) {
        boolean productActive = product.status() == ProductStatus.ACTIVE;
        List<VariantDetailSnapshot> colors = product.variants().stream()
                .filter(variant -> variant.id().equals(current.id()) || isVisible(product, productActive, variant))
                .toList();
        return new VariantPage(
                isVisible(product, productActive, current), colors, categories.lineageOf(product.primaryCategoryId()));
    }

    private boolean isVisible(ProductDetailSnapshot product, boolean productActive, VariantDetailSnapshot variant) {
        return listing.isVisible(productActive, product.primaryCategoryId(), variant.active(), variant.hasImage());
    }
}
