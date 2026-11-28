package com.fashionshop.catalog.product.domain.model;

/** Trạng thái biến thể (02-catalog mục 1). Biến thể không có {@code DRAFT}: nháp hay không là theo sản phẩm. */
public enum VariantStatus {
    ACTIVE,
    /** Không hiện trong ô chọn màu (US-07 #3), trang của nó vẫn mở. */
    DISCONTINUED
}
