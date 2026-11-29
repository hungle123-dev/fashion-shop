package com.fashionshop.inventory.stock.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;
import java.util.UUID;

/** SKU không có trong catalog (404 {@code NOT_FOUND}, SRS-INV-07): không tạo dòng tồn cho SKU không có thật. */
public class StockSkuNotFoundException extends DomainException {

    public StockSkuNotFoundException(UUID skuId) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy SKU " + skuId);
    }
}
