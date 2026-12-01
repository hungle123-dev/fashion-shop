package com.fashionshop.catalog.listing.domain.model;

/**
 * Trạng thái sản phẩm theo cách listing cần (chép từ context product, kiểu riêng vì domain không dùng kiểu của context
 * khác). Trang chi tiết cần đủ ba giá trị: nháp thì 404, ngừng bán thì vẫn mở nhưng không mua được (SRS-CAT-02).
 */
public enum ProductStatus {
    DRAFT,
    ACTIVE,
    DISCONTINUED
}
