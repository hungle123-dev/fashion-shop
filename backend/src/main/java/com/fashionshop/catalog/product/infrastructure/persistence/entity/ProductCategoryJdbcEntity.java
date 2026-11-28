package com.fashionshop.catalog.product.infrastructure.persistence.entity;

import java.util.UUID;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Một dòng {@code catalog.product_category} (danh mục phụ, RULE-CAT-01). Không có {@code @Id}: khoá chính là cặp
 * {@code (product_id, category_id)}, cột {@code product_id} do Spring Data điền từ dòng cha.
 */
@Table(schema = "catalog", name = "product_category")
public record ProductCategoryJdbcEntity(UUID categoryId) {}
