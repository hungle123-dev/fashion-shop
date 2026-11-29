package com.fashionshop.catalog.product.fixtures;

import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Port giả viết tay (SRS-CODE-33) cho service sửa sản phẩm: giữ sản phẩm trong bộ nhớ, {@code update} trả version + 1
 * như Spring Data, và ghi lại những gì đã lưu để test kiểm.
 */
public final class InMemoryProducts implements ProductRepositoryPort {

    private final Map<ProductId, Product> byId = new HashMap<>();
    public final List<Product> updated = new ArrayList<>();

    /** Đặt sẵn một sản phẩm như đã có trong DB. */
    public InMemoryProducts with(Product product) {
        byId.put(product.id(), product);
        return this;
    }

    @Override
    public int add(Product product) {
        byId.put(product.id(), product);
        return 0;
    }

    @Override
    public int update(Product product) {
        updated.add(product);
        return product.version() + 1;
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<Product> findAll() {
        return List.copyOf(byId.values());
    }

    @Override
    public boolean existsAny() {
        return !byId.isEmpty();
    }

    @Override
    public boolean isVariantCodeTaken(VariantCode code) {
        return false;
    }
}
