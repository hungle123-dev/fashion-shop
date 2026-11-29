package com.fashionshop.inventory.stock.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Lệnh điều chỉnh tồn sai luật (400 {@code VALIDATION_FAILED}, một phần tử {@code errors[]} theo {@code field}):
 * {@code DELTA} bằng 0, {@code SET} âm, {@code PURCHASE} không phải nhập thêm, {@code OTHER} thiếu ghi chú (SRS-INV-07,
 * US-33 #3).
 */
public class InvalidStockAdjustmentException extends DomainException {

    public InvalidStockAdjustmentException(String field, String detail) {
        super(ErrorCode.VALIDATION_FAILED, detail);
        withFieldError(field, ErrorCode.VALIDATION_FAILED);
    }
}
