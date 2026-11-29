package com.fashionshop.inventory.stock.domain.valueobject;

import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.model.ValueObject;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.inventory.stock.domain.event.StockStatusChanged;
import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Tồn của một SKU trước và sau một lần cập nhật, kèm {@code stock_version} mới.
 *
 * @param stockVersion version sau cập nhật: mọi câu cập nhật đều tăng 1 (SRS-INV-06)
 */
public record StockChange(SkuId skuId, StockLevel before, StockLevel after, long stockVersion) implements ValueObject {

    public StockChange {
        Objects.requireNonNull(skuId, "skuId");
        Objects.requireNonNull(before, "before");
        Objects.requireNonNull(after, "after");
    }

    /** Qua mốc 0 theo chiều nào đó: hết → còn, hoặc còn → hết. */
    public boolean crossesZero() {
        return before.inStock() != after.inStock();
    }

    /** Sự kiện cho catalog, chỉ khi qua mốc 0 (SRS-INV-06); tồn đổi trong vùng còn hàng thì không phát. */
    public Optional<StockStatusChanged> statusChanged(IdGenerator ids, Instant now, Actor actor) {
        if (!crossesZero()) {
            return Optional.empty();
        }
        return Optional.of(
                new StockStatusChanged(ids.next(), now, actor, skuId.value(), after.inStock(), stockVersion));
    }

    public int onHandDelta() {
        return after.onHand() - before.onHand();
    }

    public int reservedDelta() {
        return after.reserved() - before.reserved();
    }
}
