package com.fashionshop.catalog.listing.domain.event;

import com.fashionshop.common.domain.event.CacheTagsChanged;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Size còn hàng của một biến thể đổi trong bảng đọc (02-catalog mục 8): trang sản phẩm của biến thể cũ đi (US-47 #1,
 * {@code anySizeInStock}). Chỉ tag {@code variant:<code>}, không tag {@code listing}: trang danh sách tự hết hạn sau 60
 * giây, tránh làm mới hàng loạt mỗi lần tồn kho đổi.
 *
 * <p>Listener làm mới cache của Storefront ({@code common.revalidation}) chưa có; sự kiện vẫn phát để khi có thì không
 * phải sửa listing.
 */
public record ListingStockChanged(UUID eventId, Instant occurredAt, Actor actor, String variantCode)
        implements CacheTagsChanged {

    public ListingStockChanged {
        Objects.requireNonNull(eventId, "eventId");
        Objects.requireNonNull(occurredAt, "occurredAt");
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(variantCode, "variantCode");
    }

    @Override
    public Set<String> cacheTags() {
        return Set.of("variant:" + variantCode);
    }
}
