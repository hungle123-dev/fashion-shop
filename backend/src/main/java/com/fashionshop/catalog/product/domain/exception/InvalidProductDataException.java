package com.fashionshop.catalog.product.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Dữ liệu sản phẩm, biến thể, SKU, ảnh không hợp lệ (400 {@code VALIDATION_FAILED}, một phần tử {@code errors[]} theo
 * {@code field}). Gồm luật nghiệp vụ SRS ghi rõ (giá gốc phải lớn hơn giá bán, SRS-CAT-15; màu, size không trùng) và
 * lưới an toàn cho định dạng mà {@code …Request} lẽ ra đã chặn (SRS-CODE-20).
 */
public class InvalidProductDataException extends DomainException {

    public InvalidProductDataException(String field, String detail) {
        super(ErrorCode.VALIDATION_FAILED, detail);
        withFieldError(field, ErrorCode.VALIDATION_FAILED);
    }
}
