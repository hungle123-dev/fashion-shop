package com.fashionshop.catalog.product.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Một dòng {@code catalog.sku}. {@code createdAt} có trong bản ghi (không để DB tự điền) vì {@code update} của aggregate
 * xoá rồi chèn lại SKU: để DB điền thì mỗi lần sửa sản phẩm, ngày tạo SKU lại thành ngày sửa.
 */
@Table(schema = "catalog", name = "sku")
public record SkuJdbcEntity(@Id UUID id, String code, String sizeLabel, int sizeSort, Instant createdAt) {}
