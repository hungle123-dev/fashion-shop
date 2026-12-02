package com.fashionshop.location.division.domain.model;

import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import java.text.Collator;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Phường nào khách chọn được và theo thứ tự nào (SRS-LOC-01, US-14 #2). Domain service (SRS-CODE-13): không trạng
 * thái, không gọi port. Luật nằm ở đây chứ không ở SQL, vì adapter không chứa luật nghiệp vụ (SRS-CODE-17).
 */
public final class WardSelectionPolicy {

    private static final Locale VIETNAMESE = Locale.of("vi");

    /**
     * Phường đang hoạt động, sắp theo tên bằng Collator tiếng Việt ("Phường Ấn …" đứng cạnh "Phường An …" chứ không
     * xuống cuối như khi so mã Unicode), trùng tên thì theo mã để thứ tự luôn cố định.
     */
    public List<Ward> selectable(Collection<Ward> wards) {
        // Collator mới mỗi lần gọi: getInstance trả bản sao, không chia sẻ trạng thái giữa các luồng
        Collator vietnamese = Collator.getInstance(VIETNAMESE);
        return wards.stream()
                .filter(Ward::active)
                .sorted(Comparator.comparing(Ward::name, vietnamese)
                        .thenComparing(ward -> ward.code().value()))
                .toList();
    }

    /**
     * Địa chỉ dùng được khi phường đang hoạt động và thuộc đúng tỉnh đã chọn. Phường đã tắt thì checkout yêu cầu chọn
     * lại (SRS-LOC-01).
     */
    public boolean isSelectableIn(Ward ward, ProvinceCode province) {
        return ward.active() && ward.belongsTo(province);
    }
}
