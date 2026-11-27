package com.fashionshop.settings.core;

import java.util.Arrays;

/** Định nghĩa CFG- theo SRS 01 mục 9: mã, kiểu, mặc định, khoảng hợp lệ. */
public enum SettingKey {
    INV_LOW_STOCK("CFG-INV-LOW-STOCK", Kind.INTEGER, 3, 0, 100),
    CART_MAX_QTY_PER_SKU("CFG-CART-MAX-QTY-PER-SKU", Kind.INTEGER, 5, 1, 99),
    CART_MAX_LINES("CFG-CART-MAX-LINES", Kind.INTEGER, 20, 1, 100),
    CART_GUEST_TTL_DAYS("CFG-CART-GUEST-TTL-DAYS", Kind.INTEGER, 30, 1, 365),
    SHIP_STANDARD_FEE("CFG-SHIP-STANDARD-FEE", Kind.MONEY, 30_000, 0, 10_000_000),
    SHIP_FREE_THRESHOLD("CFG-SHIP-FREE-THRESHOLD", Kind.MONEY, 1_000_000, 0, 1_000_000_000),
    SHIP_ETA_MIN_DAYS("CFG-SHIP-ETA-MIN-DAYS", Kind.INTEGER, 2, 1, 60),
    SHIP_ETA_MAX_DAYS("CFG-SHIP-ETA-MAX-DAYS", Kind.INTEGER, 5, 1, 60),
    PAY_COD_MAX("CFG-PAY-COD-MAX", Kind.MONEY, 5_000_000, 0, 1_000_000_000),
    PAY_ONLINE_HOLD_MINUTES("CFG-PAY-ONLINE-HOLD-MINUTES", Kind.INTEGER, 15, 5, 120);

    public enum Kind {
        INTEGER,
        MONEY
    }

    private final String code;
    private final Kind kind;
    private final long defaultValue;
    private final long min;
    private final long max;

    SettingKey(String code, Kind kind, long defaultValue, long min, long max) {
        this.code = code;
        this.kind = kind;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
    }

    /**
     * Mã do code của module khác truyền vào, không phải do người dùng nhập: sai mã là lỗi lập trình, nên ném
     * {@link IllegalArgumentException} (thành 500 kèm log), không trả 404 cho khách.
     */
    public static SettingKey fromCode(String code) {
        return Arrays.stream(values())
                .filter(k -> k.code.equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Không có cấu hình " + code));
    }

    public String code() {
        return code;
    }

    public Kind kind() {
        return kind;
    }

    public long defaultValue() {
        return defaultValue;
    }

    public boolean accepts(long value) {
        return value >= min && value <= max;
    }
}
