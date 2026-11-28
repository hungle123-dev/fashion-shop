package com.fashionshop.settings.setting.domain.model;

/** Kiểu giá trị của một cấu hình (01-quy-uoc-chung mục 9). Cả hai lưu được bằng {@code long}. */
public enum SettingType {
    INTEGER,
    /** Tiền, tính bằng đồng (VND không có đơn vị lẻ). */
    MONEY
}
