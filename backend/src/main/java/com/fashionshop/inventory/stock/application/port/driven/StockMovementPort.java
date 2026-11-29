package com.fashionshop.inventory.stock.application.port.driven;

import com.fashionshop.inventory.stock.domain.valueobject.StockMovement;

/** Ghi lịch sử {@code inventory.stock_movement}. Đọc lịch sử (SRS-INV-08) thêm ở FS-49. */
public interface StockMovementPort {

    void append(StockMovement movement);
}
