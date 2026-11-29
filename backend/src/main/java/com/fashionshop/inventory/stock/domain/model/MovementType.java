package com.fashionshop.inventory.stock.domain.model;

/** Loại biến động tồn kho (03-inventory mục 2, khớp CHECK của {@code stock_movement.type}). */
public enum MovementType {
    /** Admin nhập thêm hàng: {@code on_hand + n}. */
    RECEIVE,
    /** Admin kiểm kê, hỏng, mất: {@code on_hand ± n}. */
    ADJUST,
    RESERVE,
    RELEASE,
    SHIP,
    RETURN
}
