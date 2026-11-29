package com.fashionshop.inventory.stock.infrastructure.event;

import com.fashionshop.catalog.listing.application.dto.ApplySkuStockStatusCommand;
import com.fashionshop.catalog.listing.application.port.driving.ApplySkuStockStatusUseCase;
import com.fashionshop.inventory.stock.domain.event.StockStatusChanged;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/**
 * Chuyển tiếp sự kiện của chính inventory sang catalog (SRS-INV-06, SRS-DEC-11, SRS 12 mục 10.2). Catalog không được
 * import {@code StockStatusChanged}: inventory đã phụ thuộc catalog, catalog nghe sự kiện của inventory sẽ thành vòng
 * phụ thuộc kiểu. Phụ thuộc chỉ còn {@code inventory → catalog}, đúng chiều đã có.
 *
 * <p>Vẫn chạy sau commit, giao dịch riêng, có gửi lại (SRS-GEN-16, 18). Gọi thẳng use case {@code driving} của listing,
 * không qua port {@code driven}, vì không có service ở giữa để thay port giả (SRS-CODE-21).
 */
@Component
class StockEventListener {

    private final ApplySkuStockStatusUseCase applyStockStatus;

    StockEventListener(ApplySkuStockStatusUseCase applyStockStatus) {
        this.applyStockStatus = applyStockStatus;
    }

    @ApplicationModuleListener
    void on(StockStatusChanged event) {
        applyStockStatus.execute(
                new ApplySkuStockStatusCommand(event.eventId(), event.skuId(), event.inStock(), event.stockVersion()));
    }
}
