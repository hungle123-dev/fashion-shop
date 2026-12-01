package com.fashionshop.catalog.product.infrastructure.adapter;

import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.infrastructure.mapper.ProductMapper;
import com.fashionshop.catalog.product.infrastructure.persistence.repository.ProductJdbcRepository;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.stereotype.Component;

/**
 * Lưu {@link Product} bằng Spring Data JDBC. Gọi thẳng {@code insert}/{@code update} của {@link JdbcAggregateTemplate}
 * thay vì {@code save}: id do ứng dụng sinh nên {@code save} không tự biết dòng mới hay cũ (SRS-CODE-24).
 *
 * <p>{@code update} xoá rồi chèn lại toàn bộ biến thể, ảnh, SKU của sản phẩm (SRS-CODE-25). Chấp nhận được vì một
 * sản phẩm chỉ vài chục dòng con và không bảng nào ngoài catalog có khoá ngoại tới {@code sku}, {@code variant}.
 */
@Component
class ProductPersistenceAdapter implements ProductRepositoryPort {

    private final JdbcAggregateTemplate aggregates;
    private final ProductJdbcRepository repository;

    ProductPersistenceAdapter(JdbcAggregateTemplate aggregates, ProductJdbcRepository repository) {
        this.aggregates = aggregates;
        this.repository = repository;
    }

    @Override
    public int add(Product product) {
        return aggregates.insert(ProductMapper.toEntity(product)).version();
    }

    @Override
    public int update(Product product) {
        return aggregates.update(ProductMapper.toEntity(product)).version();
    }

    @Override
    public Optional<Product> findById(ProductId id) {
        return repository.findById(id.value()).map(ProductMapper::toDomain);
    }

    @Override
    public Optional<Product> findByVariantCode(VariantCode code) {
        return repository
                .findProductIdByVariantCode(code.value())
                .flatMap(repository::findById)
                .map(ProductMapper::toDomain);
    }

    @Override
    public List<Product> findAll() {
        return repository.findAll().stream().map(ProductMapper::toDomain).toList();
    }

    @Override
    public List<Product> findBySkuIds(Set<SkuId> skuIds) {
        if (skuIds.isEmpty()) {
            return List.of();
        }
        List<UUID> productIds = repository.findProductIdsBySkuIds(
                skuIds.stream().map(SkuId::value).toList());
        return repository.findAllById(productIds).stream()
                .map(ProductMapper::toDomain)
                .toList();
    }

    @Override
    public List<SkuId> findAllSkuIds() {
        return repository.findAllSkuIds().stream().map(SkuId::new).toList();
    }

    @Override
    public boolean existsAny() {
        return repository.existsAny();
    }

    @Override
    public boolean isVariantCodeTaken(VariantCode code) {
        return repository.existsVariantCode(code.value());
    }
}
