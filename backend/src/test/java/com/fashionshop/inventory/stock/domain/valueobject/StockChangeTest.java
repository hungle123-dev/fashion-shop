package com.fashionshop.inventory.stock.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.inventory.stock.domain.event.StockStatusChanged;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StockChangeTest {

    private static final SkuId SKU = new SkuId(UUID.fromString("00000000-0000-7000-8000-000000000001"));
    private static final UUID EVENT_ID = UUID.fromString("00000000-0000-7000-8000-000000000099");
    private static final IdGenerator IDS = () -> EVENT_ID;
    private static final Instant NOW = Instant.parse("2026-11-29T03:00:00Z");

    @Test
    void het_thanh_con_phat_su_kien_con_hang_kem_version() {
        StockChange change = new StockChange(SKU, StockLevel.EMPTY, new StockLevel(10, 0), 4);

        assertThat(change.statusChanged(IDS, NOW, Actor.system()))
                .contains(new StockStatusChanged(EVENT_ID, NOW, Actor.system(), SKU.value(), true, 4));
        assertThat(change.onHandDelta()).isEqualTo(10);
        assertThat(change.reservedDelta()).isZero();
    }

    @Test
    void con_thanh_het_phat_su_kien_het_hang() {
        StockChange change = new StockChange(SKU, new StockLevel(5, 2), new StockLevel(2, 2), 7);

        assertThat(change.statusChanged(IDS, NOW, Actor.system()))
                .hasValueSatisfying(event -> assertThat(event.inStock()).isFalse());
    }

    @Test
    void doi_trong_vung_con_hang_hoac_van_het_thi_khong_phat() {
        assertThat(new StockChange(SKU, new StockLevel(5, 0), new StockLevel(9, 0), 2)
                        .statusChanged(IDS, NOW, Actor.system()))
                .isEmpty();
        assertThat(new StockChange(SKU, new StockLevel(3, 3), new StockLevel(2, 2), 2)
                        .statusChanged(IDS, NOW, Actor.system()))
                .isEmpty();
    }
}
