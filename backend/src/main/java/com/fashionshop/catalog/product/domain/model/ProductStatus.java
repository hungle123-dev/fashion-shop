package com.fashionshop.catalog.product.domain.model;

/** Trạng thái sản phẩm (02-catalog mục 1). Luật chuyển ở {@link Product#changeStatus}. */
public enum ProductStatus {
    /** Nháp, khách không thấy (US-31 #1). */
    DRAFT,
    /** Đang bán. */
    ACTIVE,
    /** Ngừng bán: trang vẫn mở, không mua được (RULE-CAT-07). */
    DISCONTINUED
}
