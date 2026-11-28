package com.fashionshop.catalog.product.infrastructure.persistence.entity;

import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Một dòng {@code catalog.variant}. Có {@code @Id} riêng, nên bảng con của nó ({@code variant_image}, {@code sku}) trỏ
 * về {@code variant.id} chứ không về {@code product.id}.
 */
@Table(schema = "catalog", name = "variant")
public record VariantJdbcEntity(
        @Id UUID id,
        String code,
        String colorName,
        String colorFamily,
        String colorHex,
        long price,
        @Nullable Long compareAtPrice,
        String status,
        int sortOrder,
        @MappedCollection(idColumn = "variant_id") Set<VariantImageJdbcEntity> images,
        @MappedCollection(idColumn = "variant_id") Set<SkuJdbcEntity> skus) {}
