package com.fashionshop.location.division.application.service;

import static com.fashionshop.location.division.fixtures.DivisionFixtures.province;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.ward;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.location.division.application.dto.DivisionView;
import com.fashionshop.location.division.application.dto.ProvinceView;
import com.fashionshop.location.division.application.dto.WardView;
import com.fashionshop.location.division.domain.exception.ProvinceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DivisionQueryServiceTest {

    private final InMemoryDivisions divisions = new InMemoryDivisions()
            .with(province("79", "Thành phố Hồ Chí Minh", 1))
            .with(province("01", "Thành phố Hà Nội", 0))
            .with(province("24", "Thành phố Bắc Ninh", 2))
            .with(ward("26743", "79", "Phường Bến Thành", true))
            .with(ward("26734", "79", "Phường Sài Gòn", true))
            .with(ward("26737", "79", "Phường Đã Nhập", false))
            .with(ward("00004", "01", "Phường Ba Đình", true));
    private final DivisionQueryService service = new DivisionQueryService(divisions);

    @Test
    void tinh_theo_thu_tu_trong_file() {
        assertThat(service.provinces())
                .containsExactly(
                        new ProvinceView("01", "Thành phố Hà Nội"),
                        new ProvinceView("79", "Thành phố Hồ Chí Minh"),
                        new ProvinceView("24", "Thành phố Bắc Ninh"));
    }

    @Test
    void US14_AC2_chon_tinh_chi_tra_phuong_dang_hoat_dong_cua_tinh_do() {
        assertThat(service.wards("79"))
                .containsExactly(new WardView("26743", "Phường Bến Thành"), new WardView("26734", "Phường Sài Gòn"));
    }

    @Test
    void tinh_co_ma_chua_co_phuong_nao_tra_danh_sach_rong() {
        assertThat(service.wards("24")).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"99", "7", "abc", "79/../01"})
    void tinh_khong_co_hoac_ma_sai_dinh_dang_bao_khong_tim_thay(String code) {
        assertThatThrownBy(() -> service.wards(code)).isInstanceOf(ProvinceNotFoundException.class);
    }

    @Test
    void resolve_phuong_dang_hoat_dong_thuoc_dung_tinh_tra_ten() {
        assertThat(service.resolve("79", "26743"))
                .contains(new DivisionView("79", "Thành phố Hồ Chí Minh", "26743", "Phường Bến Thành"));
    }

    @Test
    void resolve_phuong_khong_thuoc_tinh_da_chon_ra_rong() {
        assertThat(service.resolve("01", "26743")).isEmpty();
    }

    @Test
    void resolve_phuong_khong_con_hoat_dong_ra_rong_de_checkout_yeu_cau_chon_lai() {
        assertThat(service.resolve("79", "26737")).isEmpty();
    }

    @Test
    void resolve_ma_khong_co_hoac_sai_dinh_dang_ra_rong() {
        assertThat(service.resolve("79", "99999")).isEmpty();
        assertThat(service.resolve("79", "2674")).isEmpty();
        assertThat(service.resolve("x", "26743")).isEmpty();
    }
}
