package com.fashionshop.inventory.stock.application.service;

import com.fashionshop.inventory.stock.application.dto.CreateStockItemCommand;
import com.fashionshop.inventory.stock.application.port.driven.StockItemPort;
import com.fashionshop.inventory.stock.application.port.driving.CreateStockItemUseCase;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Tạo dòng tồn cho SKU mới (SRS-INV-03). {@code ON CONFLICT DO NOTHING} làm lệnh idempotent: sự kiện gửi lại, hay điều
 * chỉnh tồn đã tạo dòng trước khi sự kiện tới, đều không đổi gì (SRS-GEN-17).
 */
@Service
class CreateStockItemService implements CreateStockItemUseCase {

    private final StockItemPort stockItems;

    CreateStockItemService(StockItemPort stockItems) {
        this.stockItems = stockItems;
    }

    @Override
    @Transactional
    public void execute(CreateStockItemCommand command) {
        stockItems.createIfAbsent(new SkuId(command.skuId()), command.skuCode());
    }
}
