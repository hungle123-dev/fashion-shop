package com.fashionshop.settings.setting.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SettingKeyTest {

    @Test
    void tim_theo_ma_cfg() {
        assertThat(SettingKey.fromCode("CFG-INV-LOW-STOCK")).contains(SettingKey.INV_LOW_STOCK);
        assertThat(SettingKey.fromCode("CFG-SHIP-STANDARD-FEE")).contains(SettingKey.SHIP_STANDARD_FEE);
    }

    @Test
    void ma_khong_co_tra_rong() {
        assertThat(SettingKey.fromCode("CFG-KHONG-CO")).isEmpty();
        assertThat(SettingKey.fromCode("cfg-inv-low-stock")).isEmpty(); // mã phân biệt hoa thường
    }

    @Test
    void du_muoi_ma_theo_bang_quy_uoc_chung_muc_9() {
        assertThat(SettingKey.values()).hasSize(10);
        assertThat(Arrays.stream(SettingKey.values()).map(SettingKey::code))
                .doesNotHaveDuplicates()
                .allMatch(code -> code.matches("CFG-[A-Z]+(-[A-Z]+)+"));
    }

    @ParameterizedTest
    @EnumSource(SettingKey.class)
    void gia_tri_mac_dinh_nam_trong_khoang_hop_le(SettingKey key) {
        assertThat(key.defaultValue()).isBetween(key.min(), key.max());
    }

    @ParameterizedTest
    @EnumSource(SettingKey.class)
    void ma_vua_cot_code_varchar_40(SettingKey key) {
        assertThat(key.code()).hasSizeLessThanOrEqualTo(40);
    }
}
