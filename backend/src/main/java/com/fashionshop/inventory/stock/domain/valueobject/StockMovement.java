package com.fashionshop.inventory.stock.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.inventory.stock.domain.model.MovementType;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Một dòng lịch sử tồn kho (US-34): ghi lại cả lượng đổi và tồn sau khi đổi, để đọc lịch sử không phải cộng dồn.
 * Hiện chỉ có điều chỉnh; giữ, nhả, gửi, trả hàng (có {@code orderId}) thêm ở FS-23.
 */
public record StockMovement(
        UUID id,
        SkuId skuId,
        MovementType type,
        int onHandDelta,
        int reservedDelta,
        int onHandAfter,
        int reservedAfter,
        @Nullable ReasonCode reason,
        @Nullable String note,
        Actor actor,
        Instant createdAt)
        implements ValueObject {

    public StockMovement {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(skuId, "skuId");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(createdAt, "createdAt");
    }

    public static StockMovement adjustment(
            UUID id, StockAdjustment adjustment, StockChange change, Actor actor, Instant now) {
        return new StockMovement(
                id,
                change.skuId(),
                adjustment.movementType(),
                change.onHandDelta(),
                change.reservedDelta(),
                change.after().onHand(),
                change.after().reserved(),
                adjustment.reason(),
                adjustment.note(),
                actor,
                now);
    }
}
