package com.fashionshop.location.division.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Optional;
import java.util.regex.Pattern;

/** Mã tỉnh, thành phố: 2 chữ số theo Quyết định 19/2025/QĐ-TTg, ví dụ {@code 01} Hà Nội, {@code 79} TP. Hồ Chí Minh. */
public record ProvinceCode(String value) implements ValueObject {

    private static final Pattern FORMAT = Pattern.compile("\\d{2}");

    /** Chỉ nhận mã đã đúng định dạng; mã từ bên ngoài đi qua {@link #parse}. */
    public ProvinceCode {
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Mã tỉnh sai định dạng: " + value);
        }
    }

    /** Mã từ URL hay module khác: rỗng khi sai định dạng thay vì ném lỗi, nơi gọi tự quyết thành 404 hay "không có". */
    public static Optional<ProvinceCode> parse(String raw) {
        return FORMAT.matcher(raw).matches() ? Optional.of(new ProvinceCode(raw)) : Optional.empty();
    }
}
