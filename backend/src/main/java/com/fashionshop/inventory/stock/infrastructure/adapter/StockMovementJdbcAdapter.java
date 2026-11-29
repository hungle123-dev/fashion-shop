package com.fashionshop.inventory.stock.infrastructure.adapter;

import com.fashionshop.inventory.stock.application.port.driven.StockMovementPort;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import com.fashionshop.inventory.stock.domain.valueobject.StockMovement;
import java.time.ZoneOffset;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** Ghi {@code inventory.stock_movement}: chỉ chèn, không sửa (lịch sử). */
@Component
class StockMovementJdbcAdapter implements StockMovementPort {

    private final JdbcClient jdbc;

    StockMovementJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void append(StockMovement movement) {
        ReasonCode reason = movement.reason();
        jdbc.sql("""
                        INSERT INTO inventory.stock_movement
                          (id, sku_id, type, on_hand_delta, reserved_delta, on_hand_after, reserved_after,
                           reason_code, note, actor_type, actor_id, created_at)
                        VALUES
                          (:id, :skuId, :type, :onHandDelta, :reservedDelta, :onHandAfter, :reservedAfter,
                           :reasonCode, :note, :actorType, :actorId, :createdAt)""")
                .param("id", movement.id())
                .param("skuId", movement.skuId().value())
                .param("type", movement.type().name())
                .param("onHandDelta", movement.onHandDelta())
                .param("reservedDelta", movement.reservedDelta())
                .param("onHandAfter", movement.onHandAfter())
                .param("reservedAfter", movement.reservedAfter())
                .param("reasonCode", reason == null ? null : reason.name())
                .param("note", movement.note())
                .param("actorType", movement.actor().type().name())
                .param("actorId", movement.actor().id())
                .param("createdAt", movement.createdAt().atOffset(ZoneOffset.UTC))
                .update();
    }
}
