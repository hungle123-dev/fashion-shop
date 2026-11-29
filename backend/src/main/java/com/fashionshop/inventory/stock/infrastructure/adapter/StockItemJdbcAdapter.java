package com.fashionshop.inventory.stock.infrastructure.adapter;

import com.fashionshop.inventory.stock.application.port.driven.StockItemPort;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockLevel;
import com.fashionshop.inventory.stock.domain.valueobject.StockSnapshot;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * {@code inventory.stock_item} bằng {@code JdbcClient}, không qua repository Spring Data (SRS-INV-11). Mỗi câu cập nhật
 * mang điều kiện trong {@code WHERE} (ADR-004) và {@code RETURNING} tồn mới: database kiểm và đổi trong cùng một bước,
 * hai giao dịch chạy song song không ghi đè nhau.
 */
@Component
class StockItemJdbcAdapter implements StockItemPort {

    private static final String RETURNING = " RETURNING on_hand, reserved, stock_version";

    private final JdbcClient jdbc;

    StockItemJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void createIfAbsent(SkuId skuId, String skuCode) {
        jdbc.sql("""
                        INSERT INTO inventory.stock_item (sku_id, sku_code) VALUES (:skuId, :skuCode)
                        ON CONFLICT (sku_id) DO NOTHING""").param("skuId", skuId.value()).param("skuCode", skuCode).update();
    }

    @Override
    public Optional<StockSnapshot> lock(SkuId skuId) {
        return jdbc.sql("SELECT on_hand, reserved, stock_version FROM inventory.stock_item WHERE sku_id = :skuId"
                        + " FOR UPDATE")
                .param("skuId", skuId.value())
                .query((row, n) -> snapshot(row))
                .optional();
    }

    @Override
    public Optional<StockSnapshot> addOnHand(SkuId skuId, int delta) {
        return jdbc.sql("""
                        UPDATE inventory.stock_item
                           SET on_hand = on_hand + :delta, stock_version = stock_version + 1, updated_at = now()
                         WHERE sku_id = :skuId AND on_hand + :delta >= reserved""" + RETURNING)
                .param("skuId", skuId.value())
                .param("delta", delta)
                .query((row, n) -> snapshot(row))
                .optional();
    }

    @Override
    public Optional<StockSnapshot> setOnHand(SkuId skuId, int value) {
        return jdbc.sql("""
                        UPDATE inventory.stock_item
                           SET on_hand = :value, stock_version = stock_version + 1, updated_at = now()
                         WHERE sku_id = :skuId AND reserved <= :value""" + RETURNING)
                .param("skuId", skuId.value())
                .param("value", value)
                .query((row, n) -> snapshot(row))
                .optional();
    }

    @Override
    public Map<SkuId, StockSnapshot> find(Collection<SkuId> skuIds) {
        Map<SkuId, StockSnapshot> found = new HashMap<>();
        if (skuIds.isEmpty()) {
            return found;
        }
        jdbc.sql("""
                        SELECT sku_id, on_hand, reserved, stock_version FROM inventory.stock_item
                        WHERE sku_id IN (:skuIds)""")
                .param("skuIds", skuIds.stream().map(SkuId::value).toList())
                .query(row -> {
                    found.put(new SkuId(row.getObject("sku_id", UUID.class)), snapshot(row));
                });
        return found;
    }

    @Override
    public boolean anyOnHand() {
        return Boolean.TRUE.equals(jdbc.sql("SELECT EXISTS (SELECT 1 FROM inventory.stock_item WHERE on_hand > 0)")
                .query(Boolean.class)
                .single());
    }

    private static StockSnapshot snapshot(ResultSet row) throws SQLException {
        return new StockSnapshot(
                new StockLevel(row.getInt("on_hand"), row.getInt("reserved")), row.getLong("stock_version"));
    }
}
