package com.fashionshop.location.division.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Toàn bộ một file đơn vị hành chính (SRS-LOC-01), đã kiểm hợp lệ trước khi ghi bất cứ dòng nào: mã đúng định dạng
 * (ở {@link ProvinceCode}, {@link WardCode}), không trùng, tên hợp lệ (ở {@link Province}, {@link Ward}), nguồn có
 * ghi. File sai thì dừng khởi động, database giữ nguyên bản cũ.
 *
 * @param entries các tỉnh theo thứ tự trong file; thứ tự này thành {@code sort_order}
 */
public record DivisionDataset(DatasetVersion version, String source, List<ProvinceEntry> entries)
        implements ValueObject {

    /** Khớp cột {@code dataset_version.source varchar(300)}. */
    public static final int MAX_SOURCE_LENGTH = 300;

    public DivisionDataset {
        Objects.requireNonNull(version, "version");
        if (source.isBlank() || source.length() > MAX_SOURCE_LENGTH) {
            throw new IllegalArgumentException("Nguồn dữ liệu phải có chữ, tối đa " + MAX_SOURCE_LENGTH + " ký tự");
        }
        entries = List.copyOf(entries);
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("File đơn vị hành chính không có tỉnh nào");
        }
        Set<ProvinceCode> provinceCodes = new HashSet<>();
        Set<WardCode> wardCodes = new HashSet<>();
        for (ProvinceEntry entry : entries) {
            if (!provinceCodes.add(entry.code())) {
                throw new IllegalArgumentException(
                        "Mã tỉnh trùng: " + entry.code().value());
            }
            for (WardEntry ward : entry.wards()) {
                // Mã xã duy nhất trên cả nước (QĐ 19/2025/QĐ-TTg), không chỉ trong một tỉnh
                if (!wardCodes.add(ward.code())) {
                    throw new IllegalArgumentException(
                            "Mã phường trùng: " + ward.code().value());
                }
            }
        }
    }

    /** Các tỉnh, {@code sortOrder} theo vị trí trong file. */
    public List<Province> provinces() {
        List<Province> provinces = new ArrayList<>();
        for (int i = 0; i < entries.size(); i++) {
            provinces.add(new Province(entries.get(i).code(), entries.get(i).name(), i));
        }
        return List.copyOf(provinces);
    }

    /** Mọi phường trong file, đều {@code active}: có trong file nghĩa là đang tồn tại. */
    public List<Ward> wards() {
        return entries.stream()
                .flatMap(entry ->
                        entry.wards().stream().map(ward -> new Ward(ward.code(), entry.code(), ward.name(), true)))
                .toList();
    }

    public Set<WardCode> wardCodes() {
        return entries.stream()
                .flatMap(entry -> entry.wards().stream().map(WardEntry::code))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Tỉnh đang có trong database mà file mới không có. Bảng {@code province} không có cột {@code active} và phường
     * tham chiếu tới tỉnh, nên không tắt hay xoá được: file như vậy bị từ chối, người vận hành phải xử lý (FS-20, Q3).
     */
    public Set<ProvinceCode> missingFrom(Set<ProvinceCode> existing) {
        Set<ProvinceCode> inFile = entries.stream().map(ProvinceEntry::code).collect(Collectors.toSet());
        Set<ProvinceCode> missing = new LinkedHashSet<>(existing);
        missing.removeAll(inFile);
        return Set.copyOf(missing);
    }

    /** Một tỉnh trong file, kèm các phường của nó theo thứ tự trong file. */
    public record ProvinceEntry(ProvinceCode code, String name, List<WardEntry> wards) {

        public ProvinceEntry {
            Objects.requireNonNull(code, "code");
            if (!Province.isValidName(name)) {
                throw new IllegalArgumentException("Tên tỉnh " + code.value() + " không hợp lệ: \"" + name + "\"");
            }
            wards = List.copyOf(wards);
        }
    }

    public record WardEntry(WardCode code, String name) {

        public WardEntry {
            Objects.requireNonNull(code, "code");
            if (!Province.isValidName(name)) {
                throw new IllegalArgumentException("Tên phường " + code.value() + " không hợp lệ: \"" + name + "\"");
            }
        }
    }
}
