package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Mã biến thể lấy từ URL trang sản phẩm (SRS-CAT-06). Cùng định dạng với mã bên product (SRS-CAT-04), nhưng listing có
 * kiểu riêng vì domain không dùng kiểu của context khác.
 */
public record VariantCode(String value) implements ValueObject {

    private static final Pattern FORMAT = Pattern.compile("[23456789abcdefghjkmnpqrstuvwxyz]{6}");

    public VariantCode {
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Mã biến thể sai định dạng: " + value);
        }
    }

    /**
     * Không phân biệt hoa thường (SRS-CAT-06): {@code X2A2B3} đọc thành {@code x2a2b3}, trang sẽ chuyển hướng sang URL
     * chuẩn chữ thường. Sai định dạng thì rỗng để service trả 404 mà không truy vấn DB: URL rác (bot, gõ nhầm) không thể
     * là mã nào, như {@code CategoryPath.parse} (SRS-CAT-07).
     */
    public static Optional<VariantCode> parse(String raw) {
        String lower = raw.toLowerCase(Locale.ROOT);
        return FORMAT.matcher(lower).matches() ? Optional.of(new VariantCode(lower)) : Optional.empty();
    }
}
