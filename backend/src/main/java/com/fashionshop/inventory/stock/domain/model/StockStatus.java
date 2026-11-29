package com.fashionshop.inventory.stock.domain.model;

import com.fashionshop.inventory.stock.domain.valueobject.StockLevel;

/** Trạng thái hiển thị của SKU (SRS-INV-04, RULE-INV-07). Khách chỉ thấy trạng thái, không thấy số lượng. */
public enum StockStatus {
    OUT_OF_STOCK,
    LOW_STOCK,
    IN_STOCK;

    /**
     * @param lowStockThreshold {@code CFG-INV-LOW-STOCK}: còn từ 1 tới ngưỡng này là "Sắp hết". Ngưỡng 0 thì không SKU
     *     nào "Sắp hết"
     */
    public static StockStatus of(StockLevel level, int lowStockThreshold) {
        if (lowStockThreshold < 0) {
            throw new IllegalArgumentException("Ngưỡng sắp hết hàng phải ≥ 0: " + lowStockThreshold);
        }
        int available = level.available();
        if (available <= 0) {
            return OUT_OF_STOCK;
        }
        return available <= lowStockThreshold ? LOW_STOCK : IN_STOCK;
    }
}
