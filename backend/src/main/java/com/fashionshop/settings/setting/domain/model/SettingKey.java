package com.fashionshop.settings.setting.domain.model;

import java.util.Arrays;
import java.util.Optional;

/**
 * Danh mục cấu hình nghiệp vụ {@code CFG-} (01-quy-uoc-chung mục 9). Định nghĩa nằm trong code (08-quan-tri mục 3):
 * thêm mã mới phải thêm cả dòng mặc định bằng migration mới.
 *
 * <p>Luật giữa hai mã ({@code CFG-SHIP-ETA-MAX-DAYS} ≥ {@code CFG-SHIP-ETA-MIN-DAYS}) kiểm khi sửa cấu hình (FS-53),
 * không kiểm ở đây.
 */
public enum SettingKey {
    INV_LOW_STOCK("CFG-INV-LOW-STOCK", SettingType.INTEGER, 3, 0, 100, "Ngưỡng tồn kho được coi là sắp hết"),
    CART_MAX_QTY_PER_SKU(
            "CFG-CART-MAX-QTY-PER-SKU", SettingType.INTEGER, 5, 1, 99, "Số lượng tối đa của một SKU trong giỏ"),
    CART_MAX_LINES("CFG-CART-MAX-LINES", SettingType.INTEGER, 20, 1, 100, "Số dòng tối đa trong giỏ"),
    CART_GUEST_TTL_DAYS(
            "CFG-CART-GUEST-TTL-DAYS", SettingType.INTEGER, 30, 1, 365, "Số ngày giữ giỏ của khách vãng lai"),
    SHIP_STANDARD_FEE("CFG-SHIP-STANDARD-FEE", SettingType.MONEY, 30_000, 0, 10_000_000, "Phí giao hàng tiêu chuẩn"),
    SHIP_FREE_THRESHOLD(
            "CFG-SHIP-FREE-THRESHOLD",
            SettingType.MONEY,
            1_000_000,
            0,
            1_000_000_000,
            "Giá trị đơn tối thiểu để miễn phí giao hàng"),
    SHIP_ETA_MIN_DAYS("CFG-SHIP-ETA-MIN-DAYS", SettingType.INTEGER, 2, 1, 60, "Số ngày giao hàng dự kiến, ít nhất"),
    SHIP_ETA_MAX_DAYS("CFG-SHIP-ETA-MAX-DAYS", SettingType.INTEGER, 5, 1, 60, "Số ngày giao hàng dự kiến, nhiều nhất"),
    PAY_COD_MAX("CFG-PAY-COD-MAX", SettingType.MONEY, 5_000_000, 0, 1_000_000_000, "Giá trị đơn tối đa được trả COD"),
    PAY_ONLINE_HOLD_MINUTES(
            "CFG-PAY-ONLINE-HOLD-MINUTES", SettingType.INTEGER, 15, 5, 120, "Số phút giữ hàng chờ thanh toán online");

    private final String code;
    private final SettingType type;
    private final long defaultValue;
    private final long min;
    private final long max;
    private final String description;

    SettingKey(String code, SettingType type, long defaultValue, long min, long max, String description) {
        this.code = code;
        this.type = type;
        this.defaultValue = defaultValue;
        this.min = min;
        this.max = max;
        this.description = description;
    }

    /** Mã phân biệt hoa thường, đúng như trong tài liệu và database. */
    public static Optional<SettingKey> fromCode(String code) {
        return Arrays.stream(values()).filter(key -> key.code.equals(code)).findFirst();
    }

    public String code() {
        return code;
    }

    public SettingType type() {
        return type;
    }

    public long defaultValue() {
        return defaultValue;
    }

    public long min() {
        return min;
    }

    public long max() {
        return max;
    }

    public String description() {
        return description;
    }
}
