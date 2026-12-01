package com.fashionshop.catalog.product.infrastructure.persistence.repository;

import com.fashionshop.catalog.product.infrastructure.persistence.entity.ProductJdbcEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

/** Chỉ {@code ProductPersistenceAdapter} dùng. Tên đơn phải duy nhất toàn ứng dụng (ARCH-23). */
public interface ProductJdbcRepository extends ListCrudRepository<ProductJdbcEntity, UUID> {

    /** Id sản phẩm chứa các SKU này; nạp aggregate thì gọi tiếp {@code findAllById}. */
    @Query("""
            SELECT DISTINCT v.product_id FROM catalog.sku s JOIN catalog.variant v ON v.id = s.variant_id
            WHERE s.id IN (:skuIds)""")
    List<UUID> findProductIdsBySkuIds(Collection<UUID> skuIds);

    /** {@code variant.code} có {@code UNIQUE} nên tối đa một dòng. */
    @Query("SELECT product_id FROM catalog.variant WHERE code = :code")
    Optional<UUID> findProductIdByVariantCode(String code);

    @Query("SELECT id FROM catalog.sku")
    List<UUID> findAllSkuIds();

    /** {@code EXISTS} dừng ở dòng đầu tiên, không đếm cả bảng như {@code count()}. */
    @Query("SELECT EXISTS (SELECT 1 FROM catalog.product)")
    boolean existsAny();

    @Query("SELECT EXISTS (SELECT 1 FROM catalog.variant WHERE code = :code)")
    boolean existsVariantCode(String code);
}
