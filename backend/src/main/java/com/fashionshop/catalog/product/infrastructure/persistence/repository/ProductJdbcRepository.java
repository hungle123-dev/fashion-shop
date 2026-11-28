package com.fashionshop.catalog.product.infrastructure.persistence.repository;

import com.fashionshop.catalog.product.infrastructure.persistence.entity.ProductJdbcEntity;
import java.util.UUID;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;

/** Chỉ {@code ProductPersistenceAdapter} dùng. Tên đơn phải duy nhất toàn ứng dụng (ARCH-23). */
public interface ProductJdbcRepository extends ListCrudRepository<ProductJdbcEntity, UUID> {

    /** {@code EXISTS} dừng ở dòng đầu tiên, không đếm cả bảng như {@code count()}. */
    @Query("SELECT EXISTS (SELECT 1 FROM catalog.product)")
    boolean existsAny();

    @Query("SELECT EXISTS (SELECT 1 FROM catalog.variant WHERE code = :code)")
    boolean existsVariantCode(String code);
}
