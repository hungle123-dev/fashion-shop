package com.fashionshop.inventory.stock.application.service;

import com.fashionshop.common.domain.event.DomainEventPublisher;
import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.inventory.stock.application.dto.AdjustStockCommand;
import com.fashionshop.inventory.stock.application.dto.StockAdjustmentView;
import com.fashionshop.inventory.stock.application.port.driven.LowStockThresholdPort;
import com.fashionshop.inventory.stock.application.port.driven.SkuCatalogPort;
import com.fashionshop.inventory.stock.application.port.driven.StockItemPort;
import com.fashionshop.inventory.stock.application.port.driven.StockMovementPort;
import com.fashionshop.inventory.stock.application.port.driving.AdjustStockUseCase;
import com.fashionshop.inventory.stock.domain.exception.StockBelowReservedException;
import com.fashionshop.inventory.stock.domain.exception.StockSkuNotFoundException;
import com.fashionshop.inventory.stock.domain.model.AdjustmentMode;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import com.fashionshop.inventory.stock.domain.model.StockStatus;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockAdjustment;
import com.fashionshop.inventory.stock.domain.valueobject.StockChange;
import com.fashionshop.inventory.stock.domain.valueobject.StockLevel;
import com.fashionshop.inventory.stock.domain.valueobject.StockMovement;
import com.fashionshop.inventory.stock.domain.valueobject.StockSnapshot;
import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Điều chỉnh tồn (SRS-INV-07) trong một giao dịch:
 *
 * <ol>
 *   <li>SKU phải có trong catalog (404 nếu không), rồi tạo dòng tồn nếu chưa có: {@code SkuCreated} chạy bất đồng bộ
 *       nên có thể chưa tới.
 *   <li>Khoá dòng ({@code FOR UPDATE}) để biết tồn ngay trước khi đổi, cần cho việc xét qua mốc 0.
 *   <li>Câu cập nhật có điều kiện (ADR-004): không đổi được dòng nào nghĩa là tồn mới nhỏ hơn số đang giữ → 409.
 *   <li>Ghi lịch sử, phát {@code StockStatusChanged} nếu qua mốc 0 (SRS-INV-06).
 * </ol>
 *
 * <p>Chưa phát {@code StockAdjusted} cho audit: làm cùng API quản trị và module audit (FS-49, FS-42).
 */
@Service
class AdjustStockService implements AdjustStockUseCase {

    private final SkuCatalogPort catalog;
    private final StockItemPort stockItems;
    private final StockMovementPort movements;
    private final LowStockThresholdPort threshold;
    private final DomainEventPublisher eventPublisher;
    private final IdGenerator ids;
    private final Clock clock;

    AdjustStockService(
            SkuCatalogPort catalog,
            StockItemPort stockItems,
            StockMovementPort movements,
            LowStockThresholdPort threshold,
            DomainEventPublisher eventPublisher,
            IdGenerator ids,
            Clock clock) {
        this.catalog = catalog;
        this.stockItems = stockItems;
        this.movements = movements;
        this.threshold = threshold;
        this.eventPublisher = eventPublisher;
        this.ids = ids;
        this.clock = clock;
    }

    @Override
    @Transactional
    public StockAdjustmentView execute(AdjustStockCommand command) {
        StockAdjustment adjustment = new StockAdjustment(
                AdjustmentMode.parse(command.mode()),
                command.quantity(),
                ReasonCode.parse(command.reasonCode()),
                command.note());
        SkuId skuId = new SkuId(command.skuId());
        String skuCode = catalog.findSkuCode(skuId).orElseThrow(() -> new StockSkuNotFoundException(skuId.value()));

        stockItems.createIfAbsent(skuId, skuCode);
        StockLevel before = stockItems
                .lock(skuId)
                .orElseThrow(() -> new IllegalStateException("Vừa tạo dòng tồn mà không đọc được: " + skuId))
                .level();
        StockSnapshot after = apply(skuId, adjustment)
                .orElseThrow(() -> new StockBelowReservedException(skuId.value(), before.reserved()));

        Instant now = clock.instant();
        StockChange change = new StockChange(skuId, before, after.level(), after.stockVersion());
        movements.append(StockMovement.adjustment(ids.next(), adjustment, change, command.actor(), now));
        change.statusChanged(ids, now, command.actor()).ifPresent(eventPublisher::publish);

        StockLevel level = after.level();
        return new StockAdjustmentView(
                skuId.value(),
                level.onHand(),
                level.reserved(),
                level.available(),
                StockStatus.of(level, threshold.lowStockThreshold()).name());
    }

    private Optional<StockSnapshot> apply(SkuId skuId, StockAdjustment adjustment) {
        return switch (adjustment.mode()) {
            case DELTA -> stockItems.addOnHand(skuId, adjustment.quantity());
            case SET -> stockItems.setOnHand(skuId, adjustment.quantity());
        };
    }
}
