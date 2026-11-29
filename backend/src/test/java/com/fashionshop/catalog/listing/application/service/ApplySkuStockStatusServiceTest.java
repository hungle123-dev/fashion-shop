package com.fashionshop.catalog.listing.application.service;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.listing.application.dto.ApplySkuStockStatusCommand;
import com.fashionshop.catalog.listing.application.port.driven.ListingVariantPort;
import com.fashionshop.catalog.listing.application.port.driven.SkuStockStatePort;
import com.fashionshop.catalog.listing.domain.event.ListingStockChanged;
import com.fashionshop.catalog.listing.domain.valueobject.ListingSizes;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.SkuLocation;
import com.fashionshop.catalog.listing.domain.valueobject.SkuStockState;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ApplySkuStockStatusServiceTest {

    private static final Instant NOW = Instant.parse("2026-11-29T03:00:00Z");
    private static final UUID SKU_M = uuid(11);
    private static final UUID SKU_L = uuid(12);
    private static final VariantId VARIANT = variantId(1);

    private final FakeStock fake = new FakeStock();
    private final List<DomainEvent> published = new ArrayList<>();
    private final ApplySkuStockStatusService service = new ApplySkuStockStatusService(
            skuId -> Optional.ofNullable(fake.locations.get(skuId)),
            fake,
            fake,
            new RecordingPublisher(published),
            () -> uuid(999),
            Clock.fixed(NOW, ZoneOffset.UTC));

    ApplySkuStockStatusServiceTest() {
        fake.locations.put(SKU_M, new SkuLocation(VARIANT, "M"));
        fake.locations.put(SKU_L, new SkuLocation(VARIANT, "L"));
        fake.row = new ListingSizes("x2a2b3", List.of("S", "M", "L"), List.of());
    }

    @Test
    void SRS_CAT_10_het_hang_thanh_con_hang_ghi_size_va_phat_su_kien() {
        service.execute(command(SKU_M, true, 1));

        assertThat(fake.row.inStockSizes()).containsExactly("M");
        assertThat(fake.calls).containsExactly("lock", "save", "findSizes", "update");
        assertThat(published).singleElement().isInstanceOfSatisfying(ListingStockChanged.class, event -> {
            assertThat(event.variantCode()).isEqualTo("x2a2b3");
            assertThat(event.occurredAt()).isEqualTo(NOW);
        });
    }

    @Test
    void giu_thu_tu_size_cua_bien_the_khi_nhieu_sku_cung_con_hang() {
        service.execute(command(SKU_L, true, 1));
        service.execute(command(SKU_M, true, 1));

        assertThat(fake.row.inStockSizes()).containsExactly("M", "L");
    }

    @Test
    void su_kien_cu_hon_ban_da_luu_thi_bo_qua() {
        service.execute(command(SKU_M, true, 5));
        published.clear();

        service.execute(command(SKU_M, false, 4));

        assertThat(fake.row.inStockSizes()).containsExactly("M");
        assertThat(published).isEmpty();
    }

    @Test
    void sku_khong_con_trong_catalog_thi_khong_lam_gi() {
        service.execute(command(uuid(99), true, 1));

        assertThat(fake.calls).isEmpty();
        assertThat(published).isEmpty();
    }

    @Test
    void bien_the_chua_len_danh_sach_van_luu_trang_thai_cho_lan_dung_lai() {
        fake.row = null;

        service.execute(command(SKU_M, true, 1));

        assertThat(fake.states).containsKey(SKU_M);
        assertThat(fake.calls).containsExactly("lock", "save", "findSizes");
        assertThat(published).isEmpty();
    }

    @Test
    void size_con_hang_khong_doi_thi_khong_ghi_khong_phat() {
        fake.row = new ListingSizes("x2a2b3", List.of("S", "M", "L"), List.of("M"));
        fake.states.put(SKU_M, new SkuStockState(SKU_M, VARIANT, "M", true, 1));

        service.execute(command(SKU_L, false, 1));

        assertThat(fake.calls).doesNotContain("update");
        assertThat(published).isEmpty();
    }

    private static ApplySkuStockStatusCommand command(UUID skuId, boolean inStock, long version) {
        return new ApplySkuStockStatusCommand(uuid(500), skuId, inStock, version);
    }

    /** Port giả viết tay (SRS-CODE-33): một object giữ cả bảng trạng thái và một dòng bảng đọc. */
    private static final class FakeStock implements SkuStockStatePort, ListingVariantPort {

        final Map<UUID, SkuLocation> locations = new HashMap<>();
        final Map<UUID, SkuStockState> states = new HashMap<>();
        final List<String> calls = new ArrayList<>();
        ListingSizes row;

        @Override
        public boolean saveIfNewer(SkuStockState state, Instant now) {
            calls.add("save");
            SkuStockState stored = states.get(state.skuId());
            if (stored != null && stored.stockVersion() >= state.stockVersion()) {
                return false;
            }
            states.put(state.skuId(), state);
            return true;
        }

        @Override
        public List<String> inStockSizes(VariantId variantId) {
            return states.values().stream()
                    .filter(s -> s.variantId().equals(variantId) && s.inStock())
                    .map(SkuStockState::size)
                    .toList();
        }

        @Override
        public void lockForStockUpdate() {
            calls.add("lock");
        }

        @Override
        public Optional<ListingSizes> findSizes(VariantId variantId) {
            calls.add("findSizes");
            return Optional.ofNullable(row);
        }

        @Override
        public void updateInStockSizes(VariantId variantId, List<String> inStockSizes) {
            calls.add("update");
            row = new ListingSizes(row.variantCode(), row.sizes(), inStockSizes);
        }

        @Override
        public Map<VariantId, List<String>> lockAndFindInStockSizes() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void replaceAll(List<ListingVariant> rows) {
            throw new UnsupportedOperationException();
        }
    }

    private record RecordingPublisher(List<DomainEvent> published) implements DomainEventPublisher {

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
