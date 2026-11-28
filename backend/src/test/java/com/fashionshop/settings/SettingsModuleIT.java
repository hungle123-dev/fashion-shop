package com.fashionshop.settings;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.settings.setting.application.port.driving.SettingQueryUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest(extraIncludes = "common") // bean Clock, IdGenerator, DomainEventPublisher (SRS 12 mục 12)
@Import(TestcontainersConfiguration.class)
class SettingsModuleIT {

    private final SettingQueryUseCase settingQuery;
    private final JdbcClient jdbc;
    private final CacheManager cacheManager;

    SettingsModuleIT(SettingQueryUseCase settingQuery, JdbcClient jdbc, CacheManager cacheManager) {
        this.settingQuery = settingQuery;
        this.jdbc = jdbc;
        this.cacheManager = cacheManager;
    }

    @AfterEach
    void khoiPhucMacDinh() {
        jdbc.sql("UPDATE settings.setting SET value = '3' WHERE code = 'CFG-INV-LOW-STOCK'")
                .update();
        cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
    }

    @Test
    void doc_cau_hinh_qua_use_case() {
        assertThat(settingQuery.get("CFG-SHIP-STANDARD-FEE").value()).isEqualTo(30_000);
    }

    @Test
    void cache_trong_bo_nho_bang_caffeine_khong_phai_redis() {
        assertThat(cacheManager).isInstanceOf(CaffeineCacheManager.class);
    }

    @Test
    void doc_lai_trong_thoi_han_cache_khong_cham_database() {
        assertThat(settingQuery.get("CFG-INV-LOW-STOCK").value()).isEqualTo(3);

        // Sửa thẳng database, bỏ qua use case (không xoá cache): trong 30 giây vẫn thấy giá trị cũ
        jdbc.sql("UPDATE settings.setting SET value = '7' WHERE code = 'CFG-INV-LOW-STOCK'")
                .update();

        assertThat(settingQuery.get("CFG-INV-LOW-STOCK").value()).isEqualTo(3);
    }
}
