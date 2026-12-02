package com.fashionshop.location.division.application.port.driven;

import com.fashionshop.location.division.domain.valueobject.DatasetVersion;
import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Ghi file đơn vị hành chính vào database (SRS-LOC-01). Mọi phương thức chạy trong giao dịch của service. */
public interface DivisionDatasetPort {

    /**
     * Khoá bảng phiên bản tới hết giao dịch: chạy nhiều bản backend cùng khởi động thì chỉ một bản nạp, bản kia chờ rồi
     * thấy phiên bản đã nạp. Gọi trước {@link #latestVersion()}.
     */
    void lockVersions();

    /** Phiên bản lớn nhất đã nạp; rỗng khi chưa nạp lần nào. */
    Optional<DatasetVersion> latestVersion();

    Set<ProvinceCode> provinceCodes();

    /** Thêm tỉnh mới, sửa tên và thứ tự tỉnh đã có. */
    void upsertProvinces(List<Province> provinces);

    /** Thêm phường mới; phường đã có thì sửa tên, tỉnh, trạng thái theo bản mới (phường từng bị tắt được bật lại). */
    void upsertWards(List<Ward> wards);

    /**
     * Tắt phường đang hoạt động mà không có trong {@code kept}. Không xoá (SRS-LOC-01).
     *
     * @return số phường vừa bị tắt
     */
    int deactivateWardsNotIn(Set<WardCode> kept);

    void recordVersion(DatasetVersion version, String source, Instant loadedAt);
}
