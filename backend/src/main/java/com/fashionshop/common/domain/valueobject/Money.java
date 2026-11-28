package com.fashionshop.common.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;

/**
 * Số tiền, đơn vị đồng (01-quy-uoc-chung mục 8: cột {@code bigint}, không âm trừ khi ghi rõ). Bọc {@code long} để chữ
 * ký nói rõ đây là tiền, không cộng nhầm với số lượng hay phần trăm (SRS-CODE-32). Phép tính thêm khi lát cần (giỏ,
 * đơn hàng).
 */
public record Money(long amount) implements ValueObject {

    public Money {
        if (amount < 0) {
            throw new IllegalArgumentException("Số tiền âm: " + amount);
        }
    }

    public static Money of(long amount) {
        return new Money(amount);
    }

    public boolean isGreaterThan(Money other) {
        return amount > other.amount;
    }

    /** Kết quả âm là lỗi lập trình (ném {@link IllegalArgumentException}): chỉ gọi khi đã biết {@code this ≥ other}. */
    public Money minus(Money other) {
        return new Money(amount - other.amount);
    }
}
