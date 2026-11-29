package com.fashionshop.inventory.stock.infrastructure.restapi.uidto.response;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Schema {@code StockStatusList} của {@code api/openapi.yaml} (SRS-INV-05). Không có số lượng, chỉ trạng thái. */
public record StockStatusResponse(List<Item> items) {

    /** @param status {@code OUT_OF_STOCK}, {@code LOW_STOCK}, {@code IN_STOCK} */
    public record Item(UUID skuId, String status) {}

    /** Theo thứ tự gửi lên; SKU không có trong {@code statuses} bị bỏ qua. */
    public static StockStatusResponse from(List<UUID> requested, Map<UUID, String> statuses) {
        return new StockStatusResponse(requested.stream()
                .filter(statuses::containsKey)
                .map(skuId -> new Item(skuId, statuses.get(skuId)))
                .toList());
    }
}
