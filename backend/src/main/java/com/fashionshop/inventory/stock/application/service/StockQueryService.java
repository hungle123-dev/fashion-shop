package com.fashionshop.inventory.stock.application.service;

import com.fashionshop.inventory.stock.application.port.driven.LowStockThresholdPort;
import com.fashionshop.inventory.stock.application.port.driven.StockItemPort;
import com.fashionshop.inventory.stock.application.port.driving.StockQueryUseCase;
import com.fashionshop.inventory.stock.domain.model.StockStatus;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockSnapshot;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class StockQueryService implements StockQueryUseCase {

    private final StockItemPort stockItems;
    private final LowStockThresholdPort threshold;

    StockQueryService(StockItemPort stockItems, LowStockThresholdPort threshold) {
        this.stockItems = stockItems;
        this.threshold = threshold;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, String> statusOf(Collection<UUID> skuIds) {
        if (skuIds.isEmpty()) {
            return Map.of();
        }
        int lowStock = threshold.lowStockThreshold();
        Map<UUID, String> statuses = new HashMap<>();
        Map<SkuId, StockSnapshot> found =
                stockItems.find(skuIds.stream().map(SkuId::new).toList());
        found.forEach((skuId, snapshot) -> statuses.put(
                skuId.value(), StockStatus.of(snapshot.level(), lowStock).name()));
        return statuses;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAnyOnHand() {
        return stockItems.anyOnHand();
    }
}
