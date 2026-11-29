package com.fashionshop.inventory.stock.domain.event;

import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * SKU chuyển giữa còn hàng ({@code available > 0}) và hết hàng (SRS-INV-06). Chỉ phát khi qua mốc 0, không phát cho
 * mọi thay đổi. Inventory tự nghe rồi chuyển sang {@code ApplySkuStockStatusUseCase} của catalog (SRS-DEC-11).
 *
 * <p>Chỉ chứa kiểu JDK và {@code common.domain} để Modulith lưu được thành JSON và gửi lại (SRS-CODE-30).
 *
 * @param stockVersion {@code stock_version} sau thay đổi: sự kiện chạy bất đồng bộ có thể tới sai thứ tự, bên nhận chỉ
 *     áp bản có version lớn hơn bản đang lưu (SRS-CAT-10)
 */
public record StockStatusChanged(
        UUID eventId, Instant occurredAt, Actor actor, UUID skuId, boolean inStock, long stockVersion)
        implements DomainEvent {

    public StockStatusChanged {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(skuId, "skuId");
    }
}
