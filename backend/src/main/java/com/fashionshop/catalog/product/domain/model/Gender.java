package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import java.util.Locale;

/** Đối tượng của sản phẩm (cột {@code product.gender}). */
public enum Gender {
    MEN,
    WOMEN,
    KIDS,
    UNISEX;

    /** Đọc giá trị người dùng gửi, không phân biệt hoa thường (SRS-CODE-11). Sai thì lỗi gắn trường {@code gender}. */
    public static Gender parse(String raw) {
        try {
            return valueOf(raw.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidProductDataException("gender", "Đối tượng sản phẩm không hợp lệ: " + raw);
        }
    }
}
