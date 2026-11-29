package com.fashionshop.inventory.stock.domain.model;

import com.fashionshop.inventory.stock.domain.exception.InvalidStockAdjustmentException;
import java.util.Locale;

/** Cách điều chỉnh tồn (SRS-INV-07). */
public enum AdjustmentMode {
    /** Cộng hoặc trừ một lượng khác 0. */
    DELTA,
    /** Đặt {@code on_hand} bằng một giá trị tuyệt đối ≥ 0 (kiểm kê). */
    SET;

    public static AdjustmentMode parse(String raw) {
        try {
            return valueOf(raw.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidStockAdjustmentException("mode", "Cách điều chỉnh không hợp lệ: " + raw);
        }
    }
}
