package com.fashionshop.location.division.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;

/**
 * Một phường, xã, đặc khu (cấp xã sau sắp xếp 2025).
 *
 * @param active {@code false} khi phường không còn trong file nạp mới nhất (SRS-LOC-01): giữ lại vì sổ địa chỉ có thể
 *     đang trỏ tới, nhưng khách không chọn được nữa
 */
public record Ward(WardCode code, ProvinceCode provinceCode, String name, boolean active) implements ValueObject {

    /** Tên đến từ file nạp do repo cung cấp: sai là lỗi dữ liệu, ném {@code IllegalArgumentException}. */
    public Ward {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(provinceCode, "provinceCode");
        if (!Province.isValidName(name)) {
            throw new IllegalArgumentException("Tên phường " + code.value() + " không hợp lệ: \"" + name + "\"");
        }
    }

    public boolean belongsTo(ProvinceCode province) {
        return provinceCode.equals(province);
    }
}
