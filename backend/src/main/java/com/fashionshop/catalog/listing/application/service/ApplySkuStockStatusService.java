package com.fashionshop.catalog.listing.application.service;

import com.fashionshop.catalog.listing.application.dto.ApplySkuStockStatusCommand;
import com.fashionshop.catalog.listing.application.port.driven.ListingVariantPort;
import com.fashionshop.catalog.listing.application.port.driven.SkuLocationPort;
import com.fashionshop.catalog.listing.application.port.driven.SkuStockStatePort;
import com.fashionshop.catalog.listing.application.port.driving.ApplySkuStockStatusUseCase;
import com.fashionshop.catalog.listing.domain.event.ListingStockChanged;
import com.fashionshop.catalog.listing.domain.valueobject.ListingSizes;
import com.fashionshop.catalog.listing.domain.valueobject.SkuLocation;
import com.fashionshop.catalog.listing.domain.valueobject.SkuStockState;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Áp trạng thái còn hàng (SRS-CAT-10):
 *
 * <ol>
 *   <li>Khoá chung bảng đọc trước tiên, để lệnh dựng lại không đọc {@code sku_stock_state} giữa chừng.
 *   <li>Lưu trạng thái nếu mới hơn bản đang lưu; sự kiện cũ hay gửi lại thì dừng.
 *   <li>Tính lại {@code in_stock_sizes} của biến thể từ {@code sku_stock_state}, theo thứ tự size của biến thể.
 *   <li>Đổi thật thì phát {@code ListingStockChanged} để trang sản phẩm được làm mới.
 * </ol>
 *
 * <p>Trường hợp không áp được (SKU đã bị bỏ, biến thể không lên danh sách) thì ghi log rồi thôi, không ném lỗi: ném lỗi
 * làm sự kiện bị gửi lại mãi mà lần nào cũng thế (SRS-CODE-21).
 */
@Service
class ApplySkuStockStatusService implements ApplySkuStockStatusUseCase {

    private static final Logger log = LoggerFactory.getLogger(ApplySkuStockStatusService.class);

    private final SkuLocationPort skus;
    private final SkuStockStatePort states;
    private final ListingVariantPort listing;
    private final DomainEventPublisher eventPublisher;
    private final IdGenerator ids;
    private final Clock clock;

    ApplySkuStockStatusService(
            SkuLocationPort skus,
            SkuStockStatePort states,
            ListingVariantPort listing,
            DomainEventPublisher eventPublisher,
            IdGenerator ids,
            Clock clock) {
        this.skus = skus;
        this.states = states;
        this.listing = listing;
        this.eventPublisher = eventPublisher;
        this.ids = ids;
        this.clock = clock;
    }

    @Override
    @Transactional
    public void execute(ApplySkuStockStatusCommand command) {
        Optional<SkuLocation> location = skus.find(command.skuId());
        if (location.isEmpty()) {
            log.info("Bỏ qua trạng thái tồn của SKU không còn trong catalog: sku={}", command.skuId());
            return;
        }
        listing.lockForStockUpdate();
        Instant now = clock.instant();
        SkuStockState state = new SkuStockState(
                command.skuId(),
                location.get().variantId(),
                location.get().size(),
                command.inStock(),
                command.stockVersion());
        if (!states.saveIfNewer(state, now)) {
            log.info(
                    "Bỏ qua sự kiện tồn kho cũ hoặc gửi lại: event={}, sku={}, version={}",
                    command.eventId(),
                    command.skuId(),
                    command.stockVersion());
            return;
        }

        Optional<ListingSizes> row = listing.findSizes(state.variantId());
        if (row.isEmpty()) {
            // Biến thể chưa lên danh sách: trạng thái đã lưu, lần dựng lại sau sẽ dùng
            return;
        }
        List<String> inStock = row.get().inStockFrom(states.inStockSizes(state.variantId()));
        if (inStock.equals(row.get().inStockSizes())) {
            return;
        }
        listing.updateInStockSizes(state.variantId(), inStock);
        eventPublisher.publish(new ListingStockChanged(
                ids.next(), now, Actor.system(), row.get().variantCode()));
    }
}
