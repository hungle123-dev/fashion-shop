package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Các từ của một từ khoá tìm kiếm (SRS-CAT-12): một biến thể khớp khi {@code search_text} chứa <b>mọi</b> từ.
 *
 * <p>Mỗi từ đã chuẩn hoá bằng cùng hàm với cột {@code search_text} ({@link SearchText#normalize}), nên "Áo THUN" tìm
 * được "Áo thun" (US-04 #1).
 *
 * @param words 1 – 8 từ, đã chuẩn hoá, không trùng, không chứa khoảng trắng
 */
public record SearchTerms(List<String> words) implements ValueObject {

    /** US-04 #5: chỉ dùng 100 ký tự đầu. */
    public static final int MAX_LENGTH = 100;

    /** Giới hạn số điều kiện {@code ILIKE} trong một câu SQL. */
    public static final int MAX_WORDS = 8;

    /** Chỉ nhận từ đã qua {@link #parse}; sai là lỗi lập trình (SRS-CODE-11). */
    public SearchTerms {
        words = List.copyOf(words);
        if (words.isEmpty() || words.size() > MAX_WORDS) {
            throw new IllegalArgumentException("Cần 1 – " + MAX_WORDS + " từ: " + words);
        }
        for (String word : words) {
            if (word.isEmpty()
                    || word.contains(" ")
                    || !SearchText.normalize(word).equals(word)) {
                throw new IllegalArgumentException("Từ chưa chuẩn hoá: " + word);
            }
        }
    }

    /**
     * Bỏ khoảng trắng đầu cuối, cắt còn 100 ký tự, chuẩn hoá, tách theo khoảng trắng, bỏ từ trùng, giữ 8 từ đầu.
     *
     * <p>Cắt <b>trước</b> khi chuẩn hoá: 100 ký tự là giới hạn trên chuỗi khách gõ (US-04 #5), trong khi NFD làm chuỗi dài
     * ra ("ế" thành 3 code point). Cắt theo code point để không chẻ đôi một ký tự ngoài BMP (emoji).
     *
     * @throws IllegalArgumentException khi không còn từ nào; tầng web chặn trước bằng {@link #hasWords}
     */
    public static SearchTerms parse(String raw) {
        String normalized = SearchText.normalize(truncate(raw.strip()));
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Từ khoá rỗng sau chuẩn hoá");
        }
        Set<String> unique = new LinkedHashSet<>(List.of(normalized.split(" ")));
        return new SearchTerms(unique.stream().limit(MAX_WORDS).toList());
    }

    /**
     * Từ khoá có ít nhất một từ sau chuẩn hoá. Chuỗi chỉ có khoảng trắng hay chỉ dấu kết hợp (U+0301) không có
     * từ nào: để lọt sẽ thành "không lọc gì" và trả cả catalog (SRS-CAT-12 #1).
     */
    public static boolean hasWords(String raw) {
        return !SearchText.normalize(truncate(raw.strip())).isEmpty();
    }

    /** Các từ ghép bằng một khoảng trắng, cho {@code similarity()} khi sắp theo độ giống (SRS-CAT-12 #4). */
    public String joined() {
        return String.join(" ", words);
    }

    private static String truncate(String text) {
        if (text.codePointCount(0, text.length()) <= MAX_LENGTH) {
            return text;
        }
        return text.substring(0, text.offsetByCodePoints(0, MAX_LENGTH));
    }
}
