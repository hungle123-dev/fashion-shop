package com.fashionshop.location.division.domain.model;

import static com.fashionshop.location.division.fixtures.DivisionFixtures.ward;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import java.util.List;
import org.junit.jupiter.api.Test;

class WardSelectionPolicyTest {

    private final WardSelectionPolicy policy = new WardSelectionPolicy();

    @Test
    void US14_AC2_chi_gom_phuong_dang_hoat_dong() {
        List<Ward> wards =
                List.of(ward("26743", "79", "Phường Bến Thành", true), ward("26734", "79", "Phường Cũ Đã Nhập", false));

        assertThat(policy.selectable(wards)).extracting(Ward::name).containsExactly("Phường Bến Thành");
    }

    @Test
    void sap_theo_ten_tieng_viet_khong_theo_ma_unicode() {
        // Theo mã Unicode, "Đ" (U+0110) và "Ă" (U+0102) đứng sau mọi chữ Latin không dấu, nên rơi xuống cuối
        List<Ward> wards = List.of(
                ward("00003", "01", "Xã Đông Anh", true),
                ward("00001", "01", "Xã Ân Thi", true),
                ward("00002", "01", "Xã Bình Minh", true),
                ward("00004", "01", "Xã An Khánh", true));

        assertThat(policy.selectable(wards))
                .extracting(Ward::name)
                .containsExactly("Xã An Khánh", "Xã Ân Thi", "Xã Bình Minh", "Xã Đông Anh");
    }

    @Test
    void trung_ten_thi_theo_ma_de_thu_tu_co_dinh() {
        List<Ward> wards = List.of(ward("00009", "01", "Xã Tân Lập", true), ward("00002", "01", "Xã Tân Lập", true));

        assertThat(policy.selectable(wards))
                .extracting(ward -> ward.code().value())
                .containsExactly("00002", "00009");
    }

    @Test
    void dia_chi_dung_duoc_khi_phuong_dang_hoat_dong_va_thuoc_dung_tinh() {
        ProvinceCode hoChiMinh = new ProvinceCode("79");

        assertThat(policy.isSelectableIn(ward("26743", "79", "Phường Bến Thành", true), hoChiMinh))
                .isTrue();
        assertThat(policy.isSelectableIn(ward("26743", "79", "Phường Bến Thành", false), hoChiMinh))
                .isFalse();
        assertThat(policy.isSelectableIn(ward("00004", "01", "Phường Ba Đình", true), hoChiMinh))
                .isFalse();
    }
}
