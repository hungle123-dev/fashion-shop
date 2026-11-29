package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.model.ValueObject;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Slug của sản phẩm, phần đầu URL {@code /san-pham/{productSlug}-{colorSlug}-{variantCode}} (02-catalog mục 3). Luôn
 * sinh từ tên ({@link #fromName}); đổi tên thì slug đổi theo mà không cần bảng chuyển hướng, vì URL được giải theo mã
 * biến thể ở cuối (SRS-CAT-06).
 */
public record ProductSlug(String value) implements ValueObject {

    static final int MAX_LENGTH = 120;
    private static final Pattern FORMAT = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");
    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("^-+|-+$");

    /** Chỉ nhận slug đã chuẩn (sinh bởi {@link #fromName} hoặc đọc từ DB); sai là lỗi lập trình (SRS-CODE-11). */
    public ProductSlug {
        if (value.length() > MAX_LENGTH || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Slug sai định dạng: " + value);
        }
    }

    /**
     * Bỏ dấu ({@code đ} → {@code d}), chữ thường, mỗi cụm ký tự khác chữ và số thành một {@code -} (01-quy-uoc-chung
     * mục 8). NFD tách "ế" thành "e" + dấu mũ + dấu sắc, bỏ các dấu kết hợp ({@code \p{M}}) là còn chữ gốc. {@code đ}
     * là một chữ riêng trong Unicode, không tách được bằng NFD, nên phải thay riêng.
     */
    public static ProductSlug fromName(String name) {
        String slug = slugify(name);
        if (slug.isEmpty()) {
            throw new InvalidProductDataException("name", "Tên sản phẩm phải có ít nhất một chữ cái hoặc chữ số.");
        }
        // Cắt giữa chừng có thể để lại "-" ở cuối ("ao-thun-"), nên bỏ gạch lần nữa
        return new ProductSlug(slug.length() <= MAX_LENGTH ? slug : trimHyphens(slug.substring(0, MAX_LENGTH)));
    }

    /**
     * Phần biến đổi của {@link #fromName}, không cắt độ dài và không kiểm rỗng. {@link VariantPath} dùng lại cho đoạn
     * màu của URL; rỗng khi văn bản không có chữ cái hay chữ số nào.
     */
    static String slugify(String text) {
        String withoutMarks = COMBINING_MARKS
                .matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
                .replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
        return trimHyphens(NON_ALPHANUMERIC.matcher(withoutMarks).replaceAll("-"));
    }

    private static String trimHyphens(String text) {
        return EDGE_HYPHENS.matcher(text).replaceAll("");
    }
}
