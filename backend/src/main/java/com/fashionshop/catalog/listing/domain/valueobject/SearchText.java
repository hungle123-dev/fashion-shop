package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Văn bản đã chuẩn hoá để tìm kiếm (02-catalog mục 4): bỏ dấu, chữ thường. Cùng một hàm {@link #normalize} cho cột
 * {@code search_text} (FS-14) và cho từ khoá khách gõ (FS-16), để "Áo thun" và "ao thun" ra cùng một chuỗi.
 *
 * <p>Bỏ dấu ở ứng dụng chứ không dùng {@code unaccent()} của PostgreSQL: hàm đó không {@code IMMUTABLE} nên không
 * dùng được trong chỉ mục (ADR-010).
 */
public record SearchText(String value) implements ValueObject {

    private static final Pattern COMBINING_MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern WHITESPACE = Pattern.compile("\\s+");

    /** Chỉ nhận chuỗi đã chuẩn hoá (do {@link #of} dựng hoặc đọc từ DB); sai là lỗi lập trình (SRS-CODE-11). */
    public SearchText {
        if (!normalize(value).equals(value)) {
            throw new IllegalArgumentException("Chuỗi tìm kiếm chưa chuẩn hoá: " + value);
        }
    }

    /** Ghép các phần bằng một khoảng trắng rồi chuẩn hoá. */
    public static SearchText of(String... parts) {
        return new SearchText(normalize(String.join(" ", parts)));
    }

    /**
     * NFD tách "ế" thành "e" + dấu mũ + dấu sắc, bỏ các dấu kết hợp ({@code \p{M}}) là còn chữ gốc. {@code đ} là một
     * chữ riêng trong Unicode, NFD không tách được, nên thay riêng. Gộp khoảng trắng liên tiếp để từ khoá tách theo
     * khoảng trắng (SRS-CAT-12) không ra từ rỗng. Giữ dấu câu: {@code ILIKE '%trang%'} vẫn khớp {@code "den / trang"}.
     */
    public static String normalize(String text) {
        String withoutMarks = COMBINING_MARKS
                .matcher(Normalizer.normalize(text, Normalizer.Form.NFD))
                .replaceAll("")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT);
        return WHITESPACE.matcher(withoutMarks).replaceAll(" ").strip();
    }
}
