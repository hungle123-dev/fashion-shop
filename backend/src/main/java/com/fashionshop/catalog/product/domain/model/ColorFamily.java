package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import java.util.Locale;

/** Nhóm màu dùng để lọc (SRS-CAT-03). Tên tiếng Việt để hiển thị bộ lọc. */
public enum ColorFamily {
    BLACK("Đen"),
    WHITE("Trắng"),
    GREY("Xám"),
    BEIGE("Be"),
    BROWN("Nâu"),
    RED("Đỏ"),
    PINK("Hồng"),
    ORANGE("Cam"),
    YELLOW("Vàng"),
    GREEN("Xanh lá"),
    BLUE("Xanh dương"),
    NAVY("Xanh navy"),
    PURPLE("Tím"),
    MULTI("Nhiều màu");

    private final String label;

    ColorFamily(String label) {
        this.label = label;
    }

    /**
     * Đọc giá trị người dùng gửi, không phân biệt hoa thường (SRS-CODE-11). Ngoài 14 nhóm thì lỗi gắn trường
     * {@code colorFamily}.
     */
    public static ColorFamily parse(String raw) {
        try {
            return valueOf(raw.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidProductDataException("colorFamily", "Nhóm màu không hợp lệ: " + raw);
        }
    }

    public String label() {
        return label;
    }
}
