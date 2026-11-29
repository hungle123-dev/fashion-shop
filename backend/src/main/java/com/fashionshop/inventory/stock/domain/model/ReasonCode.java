package com.fashionshop.inventory.stock.domain.model;

import com.fashionshop.inventory.stock.domain.exception.InvalidStockAdjustmentException;
import java.util.Locale;

/** Lý do điều chỉnh tồn (03-inventory mục 2). */
public enum ReasonCode {
    /** Nhập hàng: chỉ đi với {@code DELTA} dương, ghi loại {@code RECEIVE}. */
    PURCHASE,
    STOCKTAKE,
    DAMAGED,
    LOST,
    /** Khác: bắt buộc ghi chú. */
    OTHER;

    public static ReasonCode parse(String raw) {
        try {
            return valueOf(raw.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidStockAdjustmentException("reasonCode", "Lý do điều chỉnh không hợp lệ: " + raw);
        }
    }
}
