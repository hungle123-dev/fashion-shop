package com.fashionshop.location.division.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;

/**
 * Một tỉnh, thành phố trực thuộc trung ương. Dữ liệu tham chiếu chỉ đọc (SAD 6.1), không có vòng đời riêng nên là
 * value object chứ không phải aggregate.
 *
 * @param sortOrder thứ tự hiển thị, theo thứ tự trong file nạp
 */
public record Province(ProvinceCode code, String name, int sortOrder) implements ValueObject {

    /** Khớp cột {@code name varchar(100)} của {@code province} và {@code ward}. */
    public static final int MAX_NAME_LENGTH = 100;

    /** Tên đến từ file nạp do repo cung cấp: sai là lỗi dữ liệu, ném {@code IllegalArgumentException}. */
    public Province {
        Objects.requireNonNull(code, "code");
        if (!isValidName(name)) {
            throw new IllegalArgumentException("Tên tỉnh " + code.value() + " không hợp lệ: \"" + name + "\"");
        }
    }

    /** Có chữ, không có khoảng trắng đầu cuối, tối đa {@value #MAX_NAME_LENGTH} ký tự. Dùng chung cho {@link Ward}. */
    static boolean isValidName(String name) {
        return !name.isBlank() && name.strip().equals(name) && name.length() <= MAX_NAME_LENGTH;
    }
}
