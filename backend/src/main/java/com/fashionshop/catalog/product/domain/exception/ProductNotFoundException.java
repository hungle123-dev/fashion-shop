package com.fashionshop.catalog.product.domain.exception;

import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/** Không có sản phẩm với id này (404). */
public class ProductNotFoundException extends DomainException {

    public ProductNotFoundException(ProductId id) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy sản phẩm " + id.value());
    }
}
