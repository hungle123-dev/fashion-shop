package com.fashionshop.inventory.stock.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import com.fashionshop.common.domain.valueobject.Actor;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Điều chỉnh tồn (SRS-INV-07). Dữ liệu thô như request (SRS-CODE-14): service đổi sang {@code StockAdjustment}.
 *
 * @param mode {@code DELTA} hoặc {@code SET}
 * @param reasonCode {@code PURCHASE}, {@code STOCKTAKE}, {@code DAMAGED}, {@code LOST}, {@code OTHER}
 */
public record AdjustStockCommand(
        UUID skuId,
        String mode,
        int quantity,
        String reasonCode,
        @Nullable String note,
        Actor actor) implements Command {}
