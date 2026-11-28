package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Mã SKU {@code <MÃ BIẾN THỂ VIẾT HOA>-<SIZE>}, ví dụ {@code X7KM2P-M}, {@code X7KM2P-42-5} (SRS-CAT-04). Duy nhất
 * toàn hệ thống, không đổi (RULE-CAT-08): inventory và đơn hàng giữ mã này.
 */
public record SkuCode(String value) implements ValueObject {

    static final int MAX_LENGTH = 40;
    private static final Pattern FORMAT = Pattern.compile("[2-9A-HJKMNP-Z]{6}(-[A-Z0-9]+)+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^A-Z0-9]+");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("^-+|-+$");

    public SkuCode {
        if (value.length() > MAX_LENGTH || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Mã SKU sai định dạng: " + value);
        }
    }

    /**
     * Phần size viết hoa, mỗi cụm ký tự ngoài chữ Latin và số thành một {@code -}: {@code 42.5} → {@code 42-5},
     * {@code xl} → {@code XL}. Hai size khác nhau có thể ra cùng phần size ({@code 42.5} và {@code 42,5}), nên
     * {@code Variant} kiểm trùng theo mã này chứ không chỉ theo nhãn.
     */
    public static SkuCode of(VariantCode variantCode, SizeLabel size) {
        String sizePart = EDGE_HYPHENS
                .matcher(NON_ALPHANUMERIC
                        .matcher(size.value().toUpperCase(Locale.ROOT))
                        .replaceAll("-"))
                .replaceAll("");
        if (sizePart.isEmpty()) {
            throw new InvalidProductDataException("sizes", "Size \"" + size.value() + "\" phải có chữ hoặc số.");
        }
        return new SkuCode(variantCode.value().toUpperCase(Locale.ROOT) + "-" + sizePart);
    }
}
