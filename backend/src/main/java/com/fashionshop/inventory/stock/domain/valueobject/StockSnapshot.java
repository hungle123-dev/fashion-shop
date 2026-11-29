package com.fashionshop.inventory.stock.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;

/** Tồn của một SKU đọc từ database, kèm {@code stock_version} của chính lần đọc đó. */
public record StockSnapshot(StockLevel level, long stockVersion) implements ValueObject {

    public StockSnapshot {
        Objects.requireNonNull(level, "level");
    }
}
