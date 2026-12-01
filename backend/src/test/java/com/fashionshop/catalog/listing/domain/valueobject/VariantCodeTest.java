package com.fashionshop.catalog.listing.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class VariantCodeTest {

    @ParameterizedTest
    @ValueSource(strings = {"x2a2b3", "X2A2B3", "x2A2b3"})
    void SRS_CAT_06_khong_phan_biet_hoa_thuong(String raw) {
        assertThat(VariantCode.parse(raw)).contains(new VariantCode("x2a2b3"));
    }

    /** Thiếu, thừa ký tự, ký tự dễ nhầm (0 1 i l o) không có trong bảng chữ mã, ký tự lạ. */
    @ParameterizedTest
    @ValueSource(strings = {"", "x2a2b", "x2a2b34", "x2a2b0", "x2a2bl", "x2a2b-", "x2a2b3 "})
    void sai_dinh_dang_thi_rong(String raw) {
        assertThat(VariantCode.parse(raw)).isEmpty();
    }
}
