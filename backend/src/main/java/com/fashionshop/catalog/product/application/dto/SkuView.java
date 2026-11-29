package com.fashionshop.catalog.product.application.dto;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Một SKU cho module khác (02-catalog mục 6): cart, ordering hiển thị dòng hàng, inventory kiểm SKU có thật và lấy mã,
 * listing biết SKU thuộc biến thể nào, size nào.
 *
 * @param variantId listing lưu trạng thái tồn theo biến thể (SRS-CAT-10)
 * @param size nhãn size ({@code M}, {@code 42})
 * @param imageUrl ảnh đại diện của biến thể; null khi chưa có ảnh
 * @param productUrl URL trang đầy đủ ({@code /san-pham/<path>}), dùng thẳng làm link
 * @param price giá bán hiện tại (VND)
 * @param purchasable sản phẩm và biến thể cùng {@code ACTIVE} (US-06 #3)
 */
public record SkuView(
        UUID skuId,
        String skuCode,
        String size,
        UUID variantId,
        String variantCode,
        String productName,
        String colorName,
        @Nullable String imageUrl,
        String productUrl,
        long price,
        boolean purchasable) {}
