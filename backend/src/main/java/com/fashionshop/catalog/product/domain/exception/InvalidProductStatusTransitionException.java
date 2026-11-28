package com.fashionshop.catalog.product.domain.exception;

import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/** Chuyển trạng thái sản phẩm không có trong bảng SRS-CAT-16, hoặc về {@code DRAFT} khi đã từng bán. */
public class InvalidProductStatusTransitionException extends DomainException {

    public InvalidProductStatusTransitionException(ProductStatus from, ProductStatus to) {
        super(ErrorCode.INVALID_STATE_TRANSITION, "Không chuyển được sản phẩm từ " + from + " sang " + to + ".");
    }
}
