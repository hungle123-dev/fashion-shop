package com.fashionshop.inventory;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.product.domain.event.SkuCreated;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.ApplicationModuleTest.BootstrapMode;
import org.springframework.modulith.test.Scenario;

/**
 * Module inventory khởi động cùng các module nó gọi (catalog, settings), và nghe sự kiện của catalog sau commit
 * (SRS-INV-03).
 */
@ApplicationModuleTest(mode = BootstrapMode.DIRECT_DEPENDENCIES, extraIncludes = "common")
@Import(TestcontainersConfiguration.class)
class InventoryModuleIT {

    private final JdbcClient jdbc;

    InventoryModuleIT(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Test
    void sku_moi_cua_catalog_co_dong_ton_kho_bang_0(Scenario scenario) {
        UUID skuId = UUID.randomUUID();
        SkuCreated event = new SkuCreated(
                UUID.randomUUID(), Instant.parse("2026-11-29T03:00:00Z"), Actor.system(), skuId, "TEST01-M");

        scenario.publish(event)
                .andWaitForStateChange(() -> onHand(skuId))
                .andVerify(onHand -> assertThat(onHand).isEqualTo(0));
    }

    private Integer onHand(UUID skuId) {
        return jdbc.sql("SELECT on_hand FROM inventory.stock_item WHERE sku_id = :sku")
                .param("sku", skuId)
                .query(Integer.class)
                .optional()
                .orElse(null);
    }
}
