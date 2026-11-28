package com.fashionshop.catalog.product.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Chưa đủ điều kiện về {@code ACTIVE} (SRS-CAT-16, US-31 #2): không có biến thể {@code ACTIVE} nào, hoặc có biến thể
 * {@code ACTIVE} thiếu ảnh hay thiếu SKU. Cùng một mã {@code PRODUCT_MISSING_IMAGE} cho cả ba trường hợp, theo SRS.
 */
public class ProductMissingImageException extends DomainException {

    public ProductMissingImageException(String detail) {
        super(ErrorCode.PRODUCT_MISSING_IMAGE, detail);
    }
}
