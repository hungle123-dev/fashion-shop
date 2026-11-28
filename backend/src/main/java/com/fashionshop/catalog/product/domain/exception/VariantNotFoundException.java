package com.fashionshop.catalog.product.domain.exception;

import com.fashionshop.catalog.product.domain.valueobject.VariantId;
import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/** Sản phẩm không có biến thể với id này. */
public class VariantNotFoundException extends DomainException {

    public VariantNotFoundException(VariantId id) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy biến thể " + id.value());
    }
}
