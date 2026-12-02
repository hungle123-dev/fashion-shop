package com.fashionshop.location.division.domain.valueobject;

import static com.fashionshop.location.division.fixtures.DivisionFixtures.province;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.ward;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.location.division.domain.valueobject.DivisionDataset.ProvinceEntry;
import com.fashionshop.location.division.domain.valueobject.DivisionDataset.WardEntry;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DivisionDatasetTest {

    private static final DatasetVersion VERSION = DatasetVersion.parse("2026-09-20");

    @Test
    void sort_order_theo_vi_tri_trong_file_va_moi_phuong_deu_dang_hoat_dong() {
        DivisionDataset dataset = new DivisionDataset(
                VERSION,
                "Nguồn",
                List.of(
                        entry("79", "Thành phố Hồ Chí Minh", wardEntry("26743", "Phường Bến Thành")),
                        entry("01", "Thành phố Hà Nội", wardEntry("00004", "Phường Ba Đình"))));

        assertThat(dataset.provinces())
                .containsExactly(province("79", "Thành phố Hồ Chí Minh", 0), province("01", "Thành phố Hà Nội", 1));
        assertThat(dataset.wards())
                .containsExactly(
                        ward("26743", "79", "Phường Bến Thành", true), ward("00004", "01", "Phường Ba Đình", true));
        assertThat(dataset.wardCodes()).containsExactlyInAnyOrder(new WardCode("26743"), new WardCode("00004"));
    }

    @Test
    void tu_choi_ma_tinh_trung() {
        assertThatThrownBy(() -> new DivisionDataset(
                        VERSION, "Nguồn", List.of(entry("01", "Hà Nội"), entry("01", "Hà Nội lần hai"))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Mã tỉnh trùng: 01");
    }

    @Test
    void tu_choi_ma_xa_trung_ke_ca_khac_tinh() {
        assertThatThrownBy(() -> new DivisionDataset(
                        VERSION,
                        "Nguồn",
                        List.of(
                                entry("01", "Hà Nội", wardEntry("00004", "Phường Ba Đình")),
                                entry("79", "Hồ Chí Minh", wardEntry("00004", "Phường trùng mã")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Mã phường trùng: 00004");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", " Phường Ba Đình", "Phường Ba Đình "})
    void tu_choi_ten_rong_hoac_co_khoang_trang_dau_cuoi(String name) {
        assertThatThrownBy(() -> wardEntry("00004", name)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry("01", name)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void tu_choi_ten_qua_100_ky_tu() {
        assertThatThrownBy(() -> wardEntry("00004", "x".repeat(101))).isInstanceOf(IllegalArgumentException.class);
        assertThat(wardEntry("00004", "x".repeat(100)).name()).hasSize(100);
    }

    @Test
    void tu_choi_file_khong_co_tinh_hoac_khong_ghi_nguon() {
        assertThatThrownBy(() -> new DivisionDataset(VERSION, "Nguồn", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DivisionDataset(VERSION, " ", List.of(entry("01", "Hà Nội"))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DivisionDataset(VERSION, "x".repeat(301), List.of(entry("01", "Hà Nội"))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void liet_ke_tinh_dang_co_ma_file_moi_khong_co() {
        DivisionDataset dataset = new DivisionDataset(VERSION, "Nguồn", List.of(entry("01", "Hà Nội")));

        assertThat(dataset.missingFrom(Set.of(new ProvinceCode("01"), new ProvinceCode("24"))))
                .containsExactly(new ProvinceCode("24"));
        assertThat(dataset.missingFrom(Set.of(new ProvinceCode("01")))).isEmpty();
    }

    private static ProvinceEntry entry(String code, String name, WardEntry... wards) {
        return new ProvinceEntry(new ProvinceCode(code), name, List.of(wards));
    }

    private static WardEntry wardEntry(String code, String name) {
        return new WardEntry(new WardCode(code), name);
    }
}
