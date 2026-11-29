package com.fashionshop.inventory.stock.infrastructure.event;

import com.fashionshop.catalog.product.domain.event.SkuCreated;
import com.fashionshop.inventory.stock.application.dto.CreateStockItemCommand;
import com.fashionshop.inventory.stock.application.port.driving.CreateStockItemUseCase;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Sự kiện của catalog. {@code SkuCreated}: catalog tạo SKU mới thì tạo dòng tồn 0 (SRS-INV-03). Chạy sau khi catalog commit, giao dịch riêng; lỗi thì JOB-04 gửi
 * lại (SRS-GEN-16, 18). Lệnh idempotent nên chạy lại không sao (SRS-GEN-17).
 */
@Component
class CatalogEventListener {

    private final CreateStockItemUseCase createStockItem;

    CatalogEventListener(CreateStockItemUseCase createStockItem) {
        this.createStockItem = createStockItem;
    }

    @ApplicationModuleListener
    void on(SkuCreated event) {
        createStockItem.execute(new CreateStockItemCommand(event.skuId(), event.skuCode()));
    }
}
