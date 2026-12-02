package com.fashionshop.location.division.application.port.driven;

import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.util.List;
import java.util.Optional;

/**
 * Đọc đơn vị hành chính. Trả dữ liệu thô, kể cả phường không hoạt động: lọc và sắp là luật của
 * {@code WardSelectionPolicy} (SRS-CODE-17).
 */
public interface DivisionReadPort {

    /** Theo {@code sort_order}. */
    List<Province> findProvinces();

    Optional<Province> findProvince(ProvinceCode code);

    /** Mọi phường của tỉnh, kể cả phường không hoạt động, thứ tự bất kỳ. */
    List<Ward> findWardsOf(ProvinceCode province);

    /** Phường có mã này, kể cả không hoạt động. */
    Optional<Ward> findWard(WardCode code);
}
