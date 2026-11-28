package com.fashionshop.catalog.product.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Một dòng {@code catalog.product} kèm bảng con (SRS-CODE-23, 25). Spring Data JDBC coi cả cây là một aggregate:
 * {@code insert} chèn mọi bảng con, {@code update} xoá hết bảng con rồi chèn lại, {@code findById} nạp đủ.
 *
 * <p>{@code idColumn} là cột ở bảng con trỏ về dòng cha. Bảng con dùng {@code Set} vì thứ tự đã nằm trong cột
 * ({@code sort_order}); mapper sắp lại khi đọc.
 */
@Table(schema = "catalog", name = "product")
public record ProductJdbcEntity(
        @Id UUID id,
        String name,
        String slug,
        String description,
        String material,
        String care,
        UUID primaryCategoryId,
        String gender,
        @Nullable UUID sizeChartId,
        String status,
        boolean everPublished,
        @Nullable Instant launchedAt,
        @Version Integer version,
        Instant createdAt,
        Instant updatedAt,
        @MappedCollection(idColumn = "product_id") Set<ProductCategoryJdbcEntity> secondaryCategories,
        @MappedCollection(idColumn = "product_id") Set<VariantJdbcEntity> variants) {}
