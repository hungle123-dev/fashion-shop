package com.fashionshop.inventory.stock.infrastructure.scheduler;

import com.fashionshop.catalog.product.application.port.driving.SkuQueryUseCase;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.inventory.stock.application.dto.AdjustStockCommand;
import com.fashionshop.inventory.stock.application.port.driving.AdjustStockUseCase;
import com.fashionshop.inventory.stock.application.port.driving.StockQueryUseCase;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Nhập hàng mẫu khi khởi động ở profile {@code dev} (FS-17), thay màn quản trị tồn kho cho tới FS-49. Đi qua
 * {@code AdjustStockUseCase} như một lần nhập hàng thật: có lịch sử, có {@code StockStatusChanged}, nên bảng đọc của
 * catalog có {@code in_stock_sizes} thật.
 *
 * <p>Số lượng suy ra từ id SKU, lần chạy nào cũng như nhau, đủ cả ba trạng thái để thử trang sản phẩm: khoảng 15% hết
 * hàng (không nhập), 15% sắp hết (1 – 3), còn lại 5 – 30.
 *
 * <p>Đã có SKU nào có hàng thì bỏ qua, để khởi động lại không nhập chồng. Không cần xoá dữ liệu dev: SKU tạo từ trước
 * FS-17 chưa có dòng tồn thì điều chỉnh tự tạo (SRS-INV-07).
 */
@Component
@Profile("dev")
// Sau SampleProductJob (@Order(1)): cần SKU mẫu đã có trong catalog
@Order(3)
class SampleStockJob implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleStockJob.class);

    private final SkuQueryUseCase skuQuery;
    private final StockQueryUseCase stockQuery;
    private final AdjustStockUseCase adjustStock;

    SampleStockJob(SkuQueryUseCase skuQuery, StockQueryUseCase stockQuery, AdjustStockUseCase adjustStock) {
        this.skuQuery = skuQuery;
        this.stockQuery = stockQuery;
        this.adjustStock = adjustStock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (stockQuery.hasAnyOnHand()) {
            log.info("Đã có tồn kho, bỏ qua nhập hàng mẫu");
            return;
        }
        List<UUID> skuIds = skuQuery.allSkuIds();
        int received = 0;
        for (UUID skuId : skuIds) {
            int quantity = sampleQuantity(skuId);
            if (quantity > 0) {
                adjustStock.execute(
                        new AdjustStockCommand(skuId, "DELTA", quantity, "PURCHASE", "Dữ liệu mẫu", Actor.system()));
                received++;
            }
        }
        log.info("Đã nhập hàng mẫu cho {}/{} SKU", received, skuIds.size());
    }

    /** 0 – 14: hết hàng; 15 – 29: 1 – 3 món; 30 – 99: 5 – 30 món. */
    static int sampleQuantity(UUID skuId) {
        int bucket = Math.floorMod(skuId.hashCode(), 100);
        if (bucket < 15) {
            return 0;
        }
        if (bucket < 30) {
            return 1 + bucket % 3;
        }
        return 5 + bucket % 26;
    }
}
