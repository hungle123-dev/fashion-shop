package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.listing.application.port.driven.SkuLocationPort;
import com.fashionshop.catalog.listing.domain.valueobject.SkuLocation;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.product.application.port.driving.SkuQueryUseCase;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

/** Gọi {@code SkuQueryUseCase} của context product (SRS-CODE-37), chỉ lấy biến thể và size. */
@Component
class SkuLocationAdapter implements SkuLocationPort {

    private final SkuQueryUseCase skuQuery;

    SkuLocationAdapter(SkuQueryUseCase skuQuery) {
        this.skuQuery = skuQuery;
    }

    @Override
    public Optional<SkuLocation> find(UUID skuId) {
        return Optional.ofNullable(skuQuery.skus(List.of(skuId)).get(skuId))
                .map(view -> new SkuLocation(new VariantId(view.variantId()), view.size()));
    }
}
