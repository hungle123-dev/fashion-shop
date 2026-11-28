package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.model.ColorFamily;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Màu của biến thể: tên hiển thị ({@code "Đen / Trắng"}), nhóm màu để lọc (SRS-CAT-03), mã hex cho ô chọn màu. Ba giá
 * trị luôn đi cùng nhau nên gom thành một value object.
 */
public record VariantColor(String name, ColorFamily family, String hex) implements ValueObject {

    static final int MAX_NAME_LENGTH = 60;
    private static final Pattern HEX = Pattern.compile("#[0-9a-f]{6}");

    /** Hex lưu chữ thường ({@code #1a1a1a}) để hai cách viết của cùng một màu là một giá trị. */
    public VariantColor {
        name = TextRules.required(name, "colorName", MAX_NAME_LENGTH);
        Objects.requireNonNull(family, "family");
        hex = hex.strip().toLowerCase(Locale.ROOT);
        if (!HEX.matcher(hex).matches()) {
            throw new InvalidProductDataException("colorHex", "Mã màu phải có dạng #RRGGBB.");
        }
    }
}
