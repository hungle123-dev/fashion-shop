package com.fashionshop.inventory.stock.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;

/**
 * Tồn của một SKU tại một thời điểm (03-inventory mục 1). Bất biến {@code reserved ≥ 0} và {@code onHand ≥ reserved}
 * giống ràng buộc {@code stock_non_negative} của bảng, nên {@link #available()} không bao giờ âm.
 *
 * @param onHand số món đang nằm trong kho
 * @param reserved số món đã giữ cho đơn chưa gửi
 */
public record StockLevel(int onHand, int reserved) implements ValueObject {

    /** SKU chưa có dòng tồn kho coi như hết hàng (SRS-INV-02). */
    public static final StockLevel EMPTY = new StockLevel(0, 0);

    public StockLevel {
        if (reserved < 0 || onHand < reserved) {
            throw new IllegalArgumentException("Tồn kho không hợp lệ: onHand=" + onHand + ", reserved=" + reserved);
        }
    }

    /** Số còn bán được, không lưu mà luôn tính. */
    public int available() {
        return onHand - reserved;
    }

    public boolean inStock() {
        return available() > 0;
    }
}
