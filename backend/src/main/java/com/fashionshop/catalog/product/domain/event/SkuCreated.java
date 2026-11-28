package com.fashionshop.catalog.product.domain.event;

import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Một SKU mới được tạo (SRS-CAT-15, US-30 #1). Inventory nghe để tạo dòng tồn kho bằng 0 (SRS-INV-03, FS-17).
 *
 * <p>Chỉ chứa kiểu JDK và {@code common.domain}: context khác nghe được mà không phải import domain của product (luật
 * 3, 5), và Modulith lưu được thành JSON để gửi lại (SRS-CODE-30). Vì thế id là {@code UUID}, mã là {@code String},
 * không phải {@code SkuId}, {@code SkuCode}.
 */
public record SkuCreated(UUID eventId, Instant occurredAt, Actor actor, UUID skuId, String skuCode)
        implements DomainEvent {

    public SkuCreated {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(skuId, "skuId");
        Objects.requireNonNull(skuCode, "skuCode");
    }
}
