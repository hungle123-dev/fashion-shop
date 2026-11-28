package com.fashionshop.settings.setting.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.settings.setting.domain.model.Setting;
import com.fashionshop.settings.setting.domain.model.SettingKey;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Slice JDBC: không có cache ở đây ({@code CacheConfig} không được nạp), nên mỗi lần gọi là đọc database thật. Cache
 * kiểm ở {@code SettingsModuleIT}.
 */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, SettingPersistenceAdapter.class})
class SettingPersistenceAdapterIT {

    private final SettingPersistenceAdapter adapter;
    private final JdbcClient jdbc;

    SettingPersistenceAdapterIT(SettingPersistenceAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @Test
    void migration_chen_du_moi_ma_voi_gia_tri_mac_dinh_khop_setting_key() {
        // Giá trị mặc định ghi hai nơi (enum, migration): test này giữ hai nơi khớp nhau
        List<Setting> settings = adapter.findAll();

        assertThat(settings).extracting(Setting::key).containsExactlyInAnyOrder(SettingKey.values());
        assertThat(settings).allSatisfy(setting -> {
            assertThat(setting.value())
                    .as(setting.key().code())
                    .isEqualTo(setting.key().defaultValue());
            assertThat(setting.updatedBy()).isNull();
            assertThat(setting.version()).isZero();
        });
    }

    @Test
    void doc_gia_tri_da_sua_va_bo_qua_ma_la() {
        jdbc.sql("UPDATE settings.setting SET value = '25000', version = 1 WHERE code = 'CFG-SHIP-STANDARD-FEE'")
                .update();
        jdbc.sql("INSERT INTO settings.setting (code, value) VALUES ('CFG-DA-BO', '1')")
                .update();

        List<Setting> settings = adapter.findAll();

        assertThat(settings).hasSize(SettingKey.values().length);
        assertThat(settings)
                .filteredOn(setting -> setting.key() == SettingKey.SHIP_STANDARD_FEE)
                .singleElement()
                .satisfies(setting -> {
                    assertThat(setting.value()).isEqualTo(25_000);
                    assertThat(setting.version()).isEqualTo(1);
                });
    }
}
