package com.fashionshop.catalog.product.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Version người sửa gửi lên ({@code If-Match}) khác version đang lưu: có người sửa trước, dữ liệu trên màn hình đã cũ
 * (412, SRS-GEN-12, SRS-CODE-24).
 */
public class ProductVersionMismatchException extends DomainException {

    public ProductVersionMismatchException(int expected, int actual) {
        super(
                ErrorCode.PRECONDITION_FAILED,
                "Sản phẩm đã được sửa (version " + actual + "), bản đang sửa là version " + expected + ".");
    }
}
