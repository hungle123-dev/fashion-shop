package com.fashionshop.catalog.product.infrastructure.persistence.entity;

import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/** Một dòng {@code catalog.variant_image}. {@code sortOrder} là vị trí trong danh sách ảnh của biến thể. */
@Table(schema = "catalog", name = "variant_image")
public record VariantImageJdbcEntity(
        @Id UUID id, String storageKey, String alt, int width, int height, int sortOrder) {}
