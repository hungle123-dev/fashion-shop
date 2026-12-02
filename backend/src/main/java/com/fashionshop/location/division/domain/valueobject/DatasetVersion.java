package com.fashionshop.location.division.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;

/**
 * Phiên bản của file đơn vị hành chính, dạng {@code yyyy-MM-dd} (SRS-LOC-01): ngày dữ liệu có hiệu lực. Dạng này so
 * chuỗi cũng đúng thứ tự thời gian, nên cột {@code dataset_version.version} lấy {@code max()} được.
 */
public record DatasetVersion(LocalDate value) implements ValueObject, Comparable<DatasetVersion> {

    public DatasetVersion {
        Objects.requireNonNull(value, "value");
    }

    /**
     * @throws IllegalArgumentException khi không phải ngày dạng {@code yyyy-MM-dd}: file nạp do repo cung cấp, sai là lỗi
     *     dữ liệu cần sửa trước khi chạy
     */
    public static DatasetVersion parse(String raw) {
        try {
            return new DatasetVersion(LocalDate.parse(raw));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Phiên bản dữ liệu phải dạng yyyy-MM-dd: " + raw, e);
        }
    }

    public boolean isNewerThan(DatasetVersion other) {
        return value.isAfter(other.value);
    }

    @Override
    public int compareTo(DatasetVersion other) {
        return value.compareTo(other.value);
    }

    /** Dạng lưu trong cột {@code version}. */
    public String text() {
        return value.toString();
    }
}
