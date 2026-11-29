package com.fashionshop.inventory.stock.application.port.driven;

import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import java.util.Optional;

/** SKU trong catalog, qua {@code SkuQueryUseCase} của {@code catalog.product} (SRS-CODE-37). */
public interface SkuCatalogPort {

    /** Mã SKU, rỗng khi catalog không có SKU này. */
    Optional<String> findSkuCode(SkuId skuId);
}
