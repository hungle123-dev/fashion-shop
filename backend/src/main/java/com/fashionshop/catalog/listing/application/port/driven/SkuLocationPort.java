package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.SkuLocation;
import java.util.Optional;
import java.util.UUID;

/** SKU thuộc biến thể nào, size nào; qua {@code SkuQueryUseCase} của context product (SRS-CODE-37). */
public interface SkuLocationPort {

    /** Rỗng khi product không còn SKU này (đã bỏ size). */
    Optional<SkuLocation> find(UUID skuId);
}
