package com.fashionshop.inventory.stock.infrastructure.adapter;

import com.fashionshop.catalog.product.application.dto.SkuView;
import com.fashionshop.catalog.product.application.port.driving.SkuQueryUseCase;
import com.fashionshop.inventory.stock.application.port.driven.SkuCatalogPort;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Gọi {@code SkuQueryUseCase} của catalog (SRS-CODE-37), chỉ lấy phần inventory cần. */
@Component
class SkuCatalogAdapter implements SkuCatalogPort {

    private final SkuQueryUseCase skuQuery;

    SkuCatalogAdapter(SkuQueryUseCase skuQuery) {
        this.skuQuery = skuQuery;
    }

    @Override
    public Optional<String> findSkuCode(SkuId skuId) {
        return Optional.ofNullable(skuQuery.skus(List.of(skuId.value())).get(skuId.value()))
                .map(SkuView::skuCode);
    }
}
