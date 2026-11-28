package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driving.ProductQueryUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ProductQueryService implements ProductQueryUseCase {

    private final ProductRepositoryPort products;

    ProductQueryService(ProductRepositoryPort products) {
        this.products = products;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAnyProduct() {
        return products.existsAny();
    }
}
