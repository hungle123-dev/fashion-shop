package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.SkuView;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driving.SkuQueryUseCase;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Nạp các sản phẩm chứa SKU cần tra, rồi đổi từng SKU sang {@link SkuView} bằng {@link ProductViews}. */
@Service
class SkuQueryService implements SkuQueryUseCase {

    private final ProductRepositoryPort products;

    SkuQueryService(ProductRepositoryPort products) {
        this.products = products;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, SkuView> skus(Collection<UUID> skuIds) {
        if (skuIds.isEmpty()) {
            return Map.of();
        }
        Set<UUID> wanted = Set.copyOf(skuIds);
        Set<SkuId> ids = wanted.stream().map(SkuId::new).collect(Collectors.toSet());
        Map<UUID, SkuView> views = new HashMap<>();
        for (Product product : products.findBySkuIds(ids)) {
            for (SkuView view : ProductViews.skus(product)) {
                if (wanted.contains(view.skuId())) {
                    views.put(view.skuId(), view);
                }
            }
        }
        return views;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UUID> allSkuIds() {
        return products.findAllSkuIds().stream().map(SkuId::value).toList();
    }
}
