package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.ProductListingView;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driving.ProductQueryUseCase;
import java.util.List;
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

    /**
     * Nạp aggregate thay vì viết {@code …ReadPort} riêng (SRS-CODE-17): đây là lệnh dựng lại hiếm khi chạy, không phải
     * truy vấn của khách, và dùng lại được mapper cùng {@code VariantPath} của domain.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductListingView> findAllForListing() {
        return products.findAll().stream().map(ProductViews::forListing).toList();
    }
}
