package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/**
 * Trạng thái còn hàng của một SKU do inventory báo (SRS-CAT-10), kèm biến thể và size của SKU để tính
 * {@code in_stock_sizes}.
 *
 * @param stockVersion version của inventory; bản có version nhỏ hơn bản đang lưu là sự kiện tới muộn, bỏ qua
 */
public record SkuStockState(UUID skuId, VariantId variantId, String size, boolean inStock, long stockVersion)
        implements ValueObject {

    public SkuStockState {
        Objects.requireNonNull(skuId, "skuId");
        Objects.requireNonNull(variantId, "variantId");
        Objects.requireNonNull(size, "size");
    }
}
