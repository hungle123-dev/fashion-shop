package com.fashionshop.catalog.category.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Path trần của danh mục, ví dụ {@code nam/giay/chay-bo} (SRS-CAT-07). Path do hệ thống sinh từ slug, nên chỉ có hai
 * nguồn: {@link #parse(String)} cho dữ liệu từ request, và constructor cho dữ liệu đã chuẩn trong database.
 */
public record CategoryPath(String value) implements ValueObject {

    /** Cột {@code category.path varchar(500)}. Với 4 đoạn × 120 ký tự, path hợp lệ dài nhất là 483. */
    private static final int MAX_LENGTH = 500;

    /** Cột {@code depth} từ 0 tới 3: tối đa 4 cấp. */
    private static final int MAX_SEGMENTS = 4;

    /** Slug: 1 – 120 ký tự, regex ở SRS 01 mục 8. */
    private static final int MAX_SEGMENT_LENGTH = 120;

    private static final Pattern SLUG = Pattern.compile("[a-z0-9]+(-[a-z0-9]+)*");

    public CategoryPath {
        Objects.requireNonNull(value, "value");
        if (!isNormalized(value)) {
            // Lỗi lập trình, không phải lỗi người dùng: request đi qua parse, database chỉ chứa path đã chuẩn
            throw new IllegalArgumentException("Path danh mục chưa chuẩn hoá: " + abbreviate(value));
        }
    }

    /**
     * Chuẩn hoá path từ request. Trả rỗng khi không hợp lệ thay vì ném lỗi: path rác (bot, gõ tay) là chuyện bình
     * thường, service quyết định nó thành 404 (SRS-CODE-14).
     */
    public static Optional<CategoryPath> parse(String raw) {
        String trimmed = stripOneSlashAtEachEnd(raw);
        return isNormalized(trimmed) ? Optional.of(new CategoryPath(trimmed)) : Optional.empty();
    }

    private static String stripOneSlashAtEachEnd(String raw) {
        int start = raw.startsWith("/") ? 1 : 0;
        int end = raw.endsWith("/") && raw.length() > start ? raw.length() - 1 : raw.length();
        return raw.substring(start, end);
    }

    private static boolean isNormalized(String value) {
        // Kiểm độ dài trước khi tách, để chuỗi cực dài không tốn công chạy regex
        if (value.isEmpty() || value.length() > MAX_LENGTH) {
            return false;
        }
        String[] segments = value.split("/", -1); // -1: giữ đoạn rỗng ở cuối để "nam//giay" bị bắt
        if (segments.length > MAX_SEGMENTS) {
            return false;
        }
        for (String segment : segments) {
            if (segment.length() > MAX_SEGMENT_LENGTH || !SLUG.matcher(segment).matches()) {
                return false;
            }
        }
        return true;
    }

    private static String abbreviate(String value) {
        return value.length() <= 100 ? value : value.substring(0, 100) + "…";
    }
}
