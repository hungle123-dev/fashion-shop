package com.fashionshop.settings.setting.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.settings.setting.application.dto.SettingView;
import com.fashionshop.settings.setting.application.port.driven.SettingRepositoryPort;
import com.fashionshop.settings.setting.domain.exception.SettingNotFoundException;
import com.fashionshop.settings.setting.domain.model.Setting;
import com.fashionshop.settings.setting.domain.model.SettingKey;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class SettingQueryServiceTest {

    private static final Instant UPDATED_AT = Instant.parse("2026-11-28T01:00:00Z");

    private final FakeSettingRepository settings = new FakeSettingRepository();
    private final SettingQueryService service = new SettingQueryService(settings);

    @Test
    void tra_gia_tri_dang_luu() {
        settings.stored = List.of(Setting.restore(SettingKey.SHIP_STANDARD_FEE, 25_000, 1, null, UPDATED_AT));

        assertThat(service.get("CFG-SHIP-STANDARD-FEE")).isEqualTo(new SettingView("CFG-SHIP-STANDARD-FEE", 25_000));
    }

    @Test
    void chua_co_dong_trong_database_thi_tra_gia_tri_mac_dinh() {
        settings.stored = List.of();

        assertThat(service.get("CFG-INV-LOW-STOCK")).isEqualTo(new SettingView("CFG-INV-LOW-STOCK", 3));
    }

    @Test
    void ma_khong_co_trong_danh_muc_nem_setting_not_found() {
        assertThatThrownBy(() -> service.get("CFG-KHONG-CO")).isInstanceOf(SettingNotFoundException.class);
    }

    private static final class FakeSettingRepository implements SettingRepositoryPort {
        private List<Setting> stored = List.of();

        @Override
        public List<Setting> findAll() {
            return stored;
        }
    }
}
