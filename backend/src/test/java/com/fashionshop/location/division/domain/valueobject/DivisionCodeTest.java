package com.fashionshop.location.division.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Mã tỉnh 2 chữ số, mã xã 5 chữ số (Quyết định 19/2025/QĐ-TTg). */
class DivisionCodeTest {

    @Test
    void nhan_ma_tinh_2_chu_so_va_ma_xa_5_chu_so() {
        assertThat(ProvinceCode.parse("01")).contains(new ProvinceCode("01"));
        assertThat(WardCode.parse("26743")).contains(new WardCode("26743"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "1", "001", "ab", " 01", "01 ", "７９"})
    void ma_tinh_sai_dinh_dang_parse_ra_rong(String raw) {
        assertThat(ProvinceCode.parse(raw)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "2674", "267430", "2674a", "26743/"})
    void ma_xa_sai_dinh_dang_parse_ra_rong(String raw) {
        assertThat(WardCode.parse(raw)).isEmpty();
    }

    @Test
    void dung_thang_ma_sai_dinh_dang_la_loi_lap_trinh() {
        assertThatThrownBy(() -> new ProvinceCode("1")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new WardCode("1")).isInstanceOf(IllegalArgumentException.class);
    }
}
