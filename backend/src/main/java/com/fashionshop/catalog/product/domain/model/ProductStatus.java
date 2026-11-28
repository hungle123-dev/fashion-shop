package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import java.util.Locale;

/** Trạng thái sản phẩm (02-catalog mục 1). Luật chuyển ở {@link Product#changeStatus}. */
public enum ProductStatus {
    /** Nháp, khách không thấy (US-31 #1). */
    DRAFT,
    /** Đang bán. */
    ACTIVE,
    /** Ngừng bán: trang vẫn mở, không mua được (RULE-CAT-07). */
    DISCONTINUED;

    /** Đọc giá trị người dùng gửi, không phân biệt hoa thường (SRS-CODE-11). Sai thì lỗi gắn trường {@code status}. */
    public static ProductStatus parse(String raw) {
        try {
            return valueOf(raw.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new InvalidProductDataException("status", "Trạng thái sản phẩm không hợp lệ: " + raw);
        }
    }
}
