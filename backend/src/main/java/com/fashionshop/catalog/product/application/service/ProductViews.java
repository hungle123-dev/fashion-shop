package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.dto.SkuView;
import com.fashionshop.catalog.product.application.dto.VariantView;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.Sku;
import com.fashionshop.catalog.product.domain.model.Variant;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.common.domain.valueobject.Money;
import org.jspecify.annotations.Nullable;

/**
 * Đổi domain sang View, dùng chung cho mọi service của context product (SRS 12 mục 14.3). Không đặt
 * {@code from(Product)} trong {@link ProductView}: dto sẽ phụ thuộc domain (ARCH-12).
 *
 * <p>Đổi Command sang domain thì để {@code private} trong service dùng nó, vì mỗi Command chỉ một service nhận.
 */
final class ProductViews {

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

    private static SkuView from(Sku sku) {
        return new SkuView(sku.id().value(), sku.code().value(), sku.size().value());
    }
}
