package com.fashionshop.inventory.stock.application.service;

import com.fashionshop.inventory.stock.application.port.driven.StockItemPort;
import com.fashionshop.inventory.stock.application.port.driven.StockMovementPort;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockLevel;
import com.fashionshop.inventory.stock.domain.valueobject.StockMovement;
import com.fashionshop.inventory.stock.domain.valueobject.StockSnapshot;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Port giả viết tay (SRS-CODE-33): làm đúng ngữ nghĩa câu SQL có điều kiện của adapter (đổi được thì tăng version, không
 * thoả điều kiện thì rỗng) để test service không cần database. Adapter thật kiểm bằng IT.
 */
final class InMemoryStock implements StockItemPort, StockMovementPort {

    final Map<SkuId, StockSnapshot> rows = new HashMap<>();
    final Map<SkuId, String> codes = new HashMap<>();
    final List<StockMovement> movements = new ArrayList<>();

    InMemoryStock with(SkuId skuId, int onHand, int reserved) {
        rows.put(skuId, new StockSnapshot(new StockLevel(onHand, reserved), 1));
        codes.put(skuId, "code-" + skuId.value());
        return this;
    }

    @Override
    public void createIfAbsent(SkuId skuId, String skuCode) {
        rows.putIfAbsent(skuId, new StockSnapshot(StockLevel.EMPTY, 0));
        codes.putIfAbsent(skuId, skuCode);
    }

    @Override
    public Optional<StockSnapshot> lock(SkuId skuId) {
        return Optional.ofNullable(rows.get(skuId));
    }

    @Override
    public Optional<StockSnapshot> addOnHand(SkuId skuId, int delta) {
        StockSnapshot current = rows.get(skuId);
        return update(skuId, current.level().onHand() + delta);
    }

    @Override
    public Optional<StockSnapshot> setOnHand(SkuId skuId, int value) {
        return update(skuId, value);
    }

    private Optional<StockSnapshot> update(SkuId skuId, int onHand) {
        StockSnapshot current = rows.get(skuId);
        if (current == null || onHand < current.level().reserved()) {
            return Optional.empty();
        }
        StockSnapshot next =
                new StockSnapshot(new StockLevel(onHand, current.level().reserved()), current.stockVersion() + 1);
        rows.put(skuId, next);
        return Optional.of(next);
    }

    @Override
    public Map<SkuId, StockSnapshot> find(Collection<SkuId> skuIds) {
        Map<SkuId, StockSnapshot> found = new HashMap<>();
        skuIds.stream().filter(rows::containsKey).forEach(id -> found.put(id, rows.get(id)));
        return found;
    }

    @Override
    public boolean anyOnHand() {
        return rows.values().stream().anyMatch(row -> row.level().onHand() > 0);
    }

    @Override
    public void append(StockMovement movement) {
        movements.add(movement);
    }
}
