package com.fashionshop.settings;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.settings.api.SettingsApi;
import com.fashionshop.shared.DomainException;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

/** Chứng minh: Flyway theo thư mục module, @Table(schema = ...) của Spring Data JDBC (SRS-CODE-23), named interface. */
@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class SettingsModuleIT {

    private final SettingsApi settings;

    SettingsModuleIT(SettingsApi settings) {
        this.settings = settings;
    }

    @Test
    void doc_gia_tri_mac_dinh_tu_migration() {
        assertThat(settings.longValue("CFG-SHIP-FREE-THRESHOLD")).isEqualTo(1_000_000L);
        assertThat(settings.longValue("CFG-PAY-ONLINE-HOLD-MINUTES")).isEqualTo(15L);
    }

    @Test
    void ma_khong_ton_tai_bao_not_found() {
        assertThatThrownBy(() -> settings.longValue("CFG-KHONG-CO")).isInstanceOf(DomainException.class);
    }
}
