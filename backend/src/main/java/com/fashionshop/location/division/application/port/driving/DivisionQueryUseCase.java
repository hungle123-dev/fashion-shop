package com.fashionshop.location.division.application.port.driving;

import com.fashionshop.location.division.application.dto.DivisionView;
import com.fashionshop.location.division.application.dto.ProvinceView;
import com.fashionshop.location.division.application.dto.WardView;
import java.util.List;
import java.util.Optional;

/** Truy vấn đơn vị hành chính cho khách và cho module khác (02-catalog mục 9, SRS-CODE-14). */
public interface DivisionQueryUseCase {

    /** Mọi tỉnh, thành phố theo thứ tự trong file nạp. */
    List<ProvinceView> provinces();

    /**
     * Phường, xã đang hoạt động của tỉnh này, sắp theo tên tiếng Việt (US-14 #2). Tỉnh có mà chưa có phường nào hoạt
     * động thì trả danh sách rỗng.
     *
     * @throws com.fashionshop.location.division.domain.exception.ProvinceNotFoundException mã tỉnh sai định dạng hoặc
     *     không có
     */
    List<WardView> wards(String provinceCode);

    /**
     * Tên tỉnh, tên phường nếu phường đang hoạt động và thuộc đúng tỉnh này; ngược lại rỗng (02-catalog mục 9). Nhận mã
     * thô từ request của module gọi; mã sai định dạng cũng ra rỗng. Trả {@code Optional} thay vì ném lỗi để module gọi
     * (ordering, customer) tự đổi thành {@code VALIDATION_FAILED} mà không phải bắt exception của location (ARCH-18).
     */
    Optional<DivisionView> resolve(String provinceCode, String wardCode);
}
