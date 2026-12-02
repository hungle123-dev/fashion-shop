package com.fashionshop.location.division.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Mã phường, xã, đặc khu: 5 chữ số theo Quyết định 19/2025/QĐ-TTg, duy nhất trên cả nước, không đổi khi đơn vị đổi tên.
 */
public record WardCode(String value) implements ValueObject {

    private static final Pattern FORMAT = Pattern.compile("\\d{5}");

    /** Chỉ nhận mã đã đúng định dạng; mã từ bên ngoài đi qua {@link #parse}. */
    public WardCode {
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Mã phường sai định dạng: " + value);
        }
    }

    /** Mã từ request hay module khác: rỗng khi sai định dạng thay vì ném lỗi. */
    public static Optional<WardCode> parse(String raw) {
        return FORMAT.matcher(raw).matches() ? Optional.of(new WardCode(raw)) : Optional.empty();
    }
}
