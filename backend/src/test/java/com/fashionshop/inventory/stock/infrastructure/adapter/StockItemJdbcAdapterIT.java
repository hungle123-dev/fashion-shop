package com.fashionshop.inventory.stock.infrastructure.adapter;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.inventory.stock.domain.model.MovementType;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockLevel;
import com.fashionshop.inventory.stock.domain.valueobject.StockMovement;
import com.fashionshop.inventory.stock.domain.valueobject.StockSnapshot;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Câu SQL có điều kiện chạy trên PostgreSQL thật (ADR-004). Mỗi test rollback sau khi chạy. */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, StockItemJdbcAdapter.class, StockMovementJdbcAdapter.class})
class StockItemJdbcAdapterIT {

    private static final SkuId SKU = new SkuId(UUID.fromString("00000000-0000-7000-8000-000000000001"));

    private final StockItemJdbcAdapter stockItems;
    private final StockMovementJdbcAdapter movements;
    private final JdbcClient jdbc;

    StockItemJdbcAdapterIT(StockItemJdbcAdapter stockItems, StockMovementJdbcAdapter movements, JdbcClient jdbc) {
        this.stockItems = stockItems;
        this.movements = movements;
        this.jdbc = jdbc;
    }

    @Test
    void tao_dong_moi_bang_0_tao_lai_khong_doi_gi() {
        stockItems.createIfAbsent(SKU, "X7KM2P-M");
        stockItems.addOnHand(SKU, 5);
        stockItems.createIfAbsent(SKU, "X7KM2P-M");

        assertThat(stockItems.lock(SKU)).contains(new StockSnapshot(new StockLevel(5, 0), 1));
    }

    @Test
    void cong_tru_tang_version_va_khong_cho_xuong_duoi_so_dang_giu() {
        stockItems.createIfAbsent(SKU, "X7KM2P-M");
        stockItems.addOnHand(SKU, 10);
        jdbc.sql("UPDATE inventory.stock_item SET reserved = 4 WHERE sku_id = :sku")
                .param("sku", SKU.value())
                .update();

        assertThat(stockItems.addOnHand(SKU, -6)).contains(new StockSnapshot(new StockLevel(4, 4), 2));
        assertThat(stockItems.addOnHand(SKU, -1)).isEmpty();
        assertThat(stockItems.lock(SKU)).contains(new StockSnapshot(new StockLevel(4, 4), 2));
    }

    @Test
    void dat_gia_tri_tuyet_doi_khong_duoi_so_dang_giu() {
        stockItems.createIfAbsent(SKU, "X7KM2P-M");
        jdbc.sql("UPDATE inventory.stock_item SET on_hand = 5, reserved = 2 WHERE sku_id = :sku")
                .param("sku", SKU.value())
                .update();

        assertThat(stockItems.setOnHand(SKU, 1)).isEmpty();
        assertThat(stockItems.setOnHand(SKU, 2)).contains(new StockSnapshot(new StockLevel(2, 2), 1));
    }

    @Test
    void sku_chua_co_dong_thi_cap_nhat_rong_doc_khong_thay() {
        assertThat(stockItems.addOnHand(SKU, 1)).isEmpty();
        assertThat(stockItems.lock(SKU)).isEmpty();
        assertThat(stockItems.find(List.of(SKU))).isEmpty();
        assertThat(stockItems.anyOnHand()).isFalse();
    }

    @Test
    void doc_nhieu_sku_mot_lan() {
        SkuId other = new SkuId(UUID.fromString("00000000-0000-7000-8000-000000000002"));
        stockItems.createIfAbsent(SKU, "X7KM2P-M");
        stockItems.createIfAbsent(other, "X7KM2P-L");
        stockItems.addOnHand(other, 3);

        assertThat(stockItems.find(List.of(SKU, other)))
                .containsEntry(SKU, new StockSnapshot(StockLevel.EMPTY, 0))
                .containsEntry(other, new StockSnapshot(new StockLevel(3, 0), 1));
        assertThat(stockItems.anyOnHand()).isTrue();
    }

    @Test
    void ghi_lich_su_du_cot() {
        stockItems.createIfAbsent(SKU, "X7KM2P-M");
        UUID staff = UUID.fromString("00000000-0000-7000-8000-000000009999");
        movements.append(new StockMovement(
                UUID.fromString("00000000-0000-7000-8000-000000000077"),
                SKU,
                MovementType.ADJUST,
                -2,
                0,
                3,
                0,
                ReasonCode.OTHER,
                "Tặng khách",
                Actor.staff(staff),
                Instant.parse("2026-11-29T03:00:00Z")));

        assertThat(jdbc.sql("""
                        SELECT type, on_hand_delta, on_hand_after, reason_code, note, actor_type, actor_id
                        FROM inventory.stock_movement WHERE sku_id = :sku""")
                        .param("sku", SKU.value())
                        .query((row, n) -> List.of(
                                row.getString("type"),
                                row.getInt("on_hand_delta"),
                                row.getInt("on_hand_after"),
                                row.getString("reason_code"),
                                row.getString("note"),
                                row.getString("actor_type"),
                                row.getObject("actor_id", UUID.class)))
                        .single())
                .containsExactly("ADJUST", -2, 3, "OTHER", "Tặng khách", "STAFF", staff);
    }
}
