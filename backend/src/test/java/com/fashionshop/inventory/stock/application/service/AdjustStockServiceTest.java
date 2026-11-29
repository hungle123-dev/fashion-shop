package com.fashionshop.inventory.stock.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.inventory.stock.application.dto.AdjustStockCommand;
import com.fashionshop.inventory.stock.application.dto.StockAdjustmentView;
import com.fashionshop.inventory.stock.domain.event.StockStatusChanged;
import com.fashionshop.inventory.stock.domain.exception.InvalidStockAdjustmentException;
import com.fashionshop.inventory.stock.domain.exception.StockBelowReservedException;
import com.fashionshop.inventory.stock.domain.exception.StockSkuNotFoundException;
import com.fashionshop.inventory.stock.domain.model.MovementType;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockMovement;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class AdjustStockServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-29T03:00:00Z");
    private static final SkuId SKU = new SkuId(UUID.fromString("00000000-0000-7000-8000-000000000001"));
    private static final Actor STAFF = Actor.staff(UUID.fromString("00000000-0000-7000-8000-000000009999"));

    private final InMemoryStock stock = new InMemoryStock();
    private final RecordingPublisher publisher = new RecordingPublisher();
    private final AtomicLong sequence = new AtomicLong();
    private final IdGenerator ids = () -> new UUID(0, sequence.incrementAndGet());
    private final AdjustStockService service = new AdjustStockService(
            skuId -> skuId.equals(SKU) ? Optional.of("X7KM2P-M") : Optional.empty(),
            stock,
            stock,
            () -> 3,
            publisher,
            ids,
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void nhap_hang_cho_sku_chua_co_dong_tao_dong_ghi_lich_su_va_bao_con_hang() {
        StockAdjustmentView view = service.execute(command("DELTA", 10, "PURCHASE", null));

        assertThat(view).isEqualTo(new StockAdjustmentView(SKU.value(), 10, 0, 10, "IN_STOCK"));
        assertThat(stock.codes).containsEntry(SKU, "X7KM2P-M");

        StockMovement movement = stock.movements.getFirst();
        assertThat(movement.type()).isEqualTo(MovementType.RECEIVE);
        assertThat(movement.onHandDelta()).isEqualTo(10);
        assertThat(movement.onHandAfter()).isEqualTo(10);
        assertThat(movement.reason()).isEqualTo(ReasonCode.PURCHASE);
        assertThat(movement.actor()).isEqualTo(STAFF);
        assertThat(movement.createdAt()).isEqualTo(NOW);

        assertThat(publisher.published).singleElement().isInstanceOfSatisfying(StockStatusChanged.class, event -> {
            assertThat(event.skuId()).isEqualTo(SKU.value());
            assertThat(event.inStock()).isTrue();
            assertThat(event.stockVersion()).isEqualTo(1);
            assertThat(event.occurredAt()).isEqualTo(NOW);
        });
    }

    @Test
    void doi_ton_ma_van_con_hang_thi_khong_phat_su_kien() {
        stock.with(SKU, 10, 0);

        StockAdjustmentView view = service.execute(command("DELTA", -8, "DAMAGED", null));

        assertThat(view.status()).isEqualTo("LOW_STOCK");
        assertThat(stock.movements.getFirst().type()).isEqualTo(MovementType.ADJUST);
        assertThat(stock.movements.getFirst().onHandDelta()).isEqualTo(-8);
        assertThat(publisher.published).isEmpty();
    }

    @Test
    void kiem_ke_ve_bang_so_dang_giu_thi_het_hang() {
        stock.with(SKU, 10, 4);

        StockAdjustmentView view = service.execute(command("SET", 4, "STOCKTAKE", null));

        assertThat(view.available()).isZero();
        assertThat(view.status()).isEqualTo("OUT_OF_STOCK");
        assertThat(stock.movements.getFirst().onHandDelta()).isEqualTo(-6);
        assertThat(publisher.published)
                .singleElement()
                .isInstanceOfSatisfying(
                        StockStatusChanged.class,
                        event -> assertThat(event.inStock()).isFalse());
    }

    @Test
    void ton_moi_nho_hon_so_dang_giu_thi_409_va_khong_ghi_gi() {
        stock.with(SKU, 10, 4);

        assertThatThrownBy(() -> service.execute(command("SET", 3, "STOCKTAKE", null)))
                .isInstanceOf(StockBelowReservedException.class);
        assertThatThrownBy(() -> service.execute(command("DELTA", -7, "LOST", null)))
                .isInstanceOf(StockBelowReservedException.class);
        assertThat(stock.movements).isEmpty();
        assertThat(publisher.published).isEmpty();
    }

    @Test
    void sku_khong_co_trong_catalog_thi_404_va_khong_tao_dong() {
        UUID unknown = UUID.fromString("00000000-0000-7000-8000-000000000404");

        assertThatThrownBy(() -> service.execute(new AdjustStockCommand(unknown, "DELTA", 1, "PURCHASE", null, STAFF)))
                .isInstanceOf(StockSkuNotFoundException.class);
        assertThat(stock.rows).isEmpty();
    }

    @Test
    void lenh_sai_luat_bi_chan_truoc_khi_cham_ton_kho() {
        assertThatThrownBy(() -> service.execute(command("DELTA", 1, "OTHER", " ")))
                .isInstanceOf(InvalidStockAdjustmentException.class);
        assertThat(stock.rows).isEmpty();
    }

    private static AdjustStockCommand command(String mode, int quantity, String reason, String note) {
        return new AdjustStockCommand(SKU.value(), mode, quantity, reason, note, STAFF);
    }

    private static final class RecordingPublisher implements DomainEventPublisher {
        final List<DomainEvent> published = new ArrayList<>();

        @Override
        public void publish(DomainEvent event) {
            published.add(event);
        }

        @Override
        public void publishAll(Collection<? extends DomainEvent> events) {
            published.addAll(events);
        }
    }
}
