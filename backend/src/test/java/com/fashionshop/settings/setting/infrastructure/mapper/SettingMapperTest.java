package com.fashionshop.settings.setting.infrastructure.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.settings.setting.domain.model.Setting;
import com.fashionshop.settings.setting.domain.model.SettingKey;
import com.fashionshop.settings.setting.infrastructure.persistence.entity.SettingJdbcEntity;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SettingMapperTest {

    private static final Instant UPDATED_AT = Instant.parse("2026-11-28T01:00:00Z");
    private static final UUID STAFF = UUID.fromString("019abcde-0000-7000-8000-000000000009");

    @Test
    void khu_hoi_giu_nguyen_moi_truong() {
        // SRS-CODE-27: dựng lại từ đúng những gì toEntity ghi ra thì bằng ban đầu
        Setting original = Setting.restore(SettingKey.PAY_COD_MAX, 4_000_000, 3, STAFF, UPDATED_AT);

        Setting restored =
                SettingMapper.toDomain(SettingMapper.toEntity(original)).orElseThrow();

        assertThat(restored).usingRecursiveComparison().isEqualTo(original);
    }

    @Test
    void doi_chuoi_trong_database_sang_so() {
        SettingJdbcEntity entity = new SettingJdbcEntity("CFG-SHIP-FREE-THRESHOLD", "1000000", null, UPDATED_AT, 0);

        assertThat(SettingMapper.toDomain(entity)).hasValueSatisfying(setting -> {
            assertThat(setting.key()).isEqualTo(SettingKey.SHIP_FREE_THRESHOLD);
            assertThat(setting.value()).isEqualTo(1_000_000);
            assertThat(setting.updatedBy()).isNull();
        });
    }

    @Test
    void bo_qua_ma_khong_con_trong_danh_muc() {
        SettingJdbcEntity entity = new SettingJdbcEntity("CFG-DA-BO", "1", null, UPDATED_AT, 0);

        assertThat(SettingMapper.toDomain(entity)).isEmpty();
    }
}
