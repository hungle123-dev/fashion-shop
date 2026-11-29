package com.fashionshop.inventory.stock.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;
import java.util.UUID;

/**
 * Điều chỉnh làm tồn thực nhỏ hơn số đang giữ cho đơn (409 {@code STOCK_BELOW_RESERVED}, US-33 #2): câu cập nhật có
 * điều kiện không đổi được dòng nào.
 */
public class StockBelowReservedException extends DomainException {

    public StockBelowReservedException(UUID skuId, int reserved) {
        super(
                ErrorCode.STOCK_BELOW_RESERVED,
                "Tồn kho sau điều chỉnh nhỏ hơn " + reserved + " món đang giữ cho đơn (SKU " + skuId + ")");
        withExtension("reserved", reserved);
    }
}
