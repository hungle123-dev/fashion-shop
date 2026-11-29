package com.fashionshop.catalog.listing.application.service;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aProduct;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aVariant;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.visibleCategoryList;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.listing.application.dto.ListingRebuildView;
import com.fashionshop.catalog.listing.application.dto.RebuildListingCommand;
import com.fashionshop.catalog.listing.application.port.driven.ListingVariantPort;
import com.fashionshop.catalog.listing.domain.valueobject.ListingSizes;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.ProductSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.common.domain.valueobject.Actor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RebuildListingServiceTest {

    private final FakeListing listing = new FakeListing();

    @Test
    void SRS_CAT_10_ghi_lai_moi_bien_the_hien_thi_voi_size_con_hang_tu_trang_thai_ton() {
        listing.storedSizes = Map.of(variantId(1), List.of("M"));
        List<ProductSnapshot> products = List.of(
                aProduct(aVariant(1, "x2a2b3", "Đen"), aVariant(2, "x2a2b4", "Trắng")),
                aProduct(false, NAM_AO_THUN, Set.of(), aVariant(3, "x2a2b5", "Xám")));
        RebuildListingService service = new RebuildListingService(() -> products, () -> visibleCategoryList(), listing);

        ListingRebuildView view = service.execute(new RebuildListingCommand(Actor.system()));

        assertThat(view.variantCount()).isEqualTo(2);
        assertThat(listing.calls).containsExactly("lock", "replaceAll");
        assertThat(listing.written).extracting(ListingVariant::variantId).containsExactly(variantId(1), variantId(2));
        assertThat(listing.written.getFirst().inStockSizes()).containsExactly("M");
    }

    @Test
    void khong_con_san_pham_hien_thi_thi_bang_doc_thanh_rong() {
        RebuildListingService service = new RebuildListingService(List::of, () -> visibleCategoryList(), listing);

        assertThat(service.execute(new RebuildListingCommand(Actor.system())).variantCount())
                .isZero();
        assertThat(listing.calls).containsExactly("lock", "replaceAll");
        assertThat(listing.written).isEmpty();
    }

    /** Port giả viết tay (SRS-CODE-33): ghi lại thứ tự gọi để kiểm khoá trước, ghi sau. */
    private static final class FakeListing implements ListingVariantPort {

        Map<VariantId, List<String>> storedSizes = Map.of();
        final List<String> calls = new ArrayList<>();
        List<ListingVariant> written = List.of();

        @Override
        public Map<VariantId, List<String>> lockAndFindInStockSizes() {
            calls.add("lock");
            return storedSizes;
        }

        @Override
        public void replaceAll(List<ListingVariant> rows) {
            calls.add("replaceAll");
            written = rows;
        }

        @Override
        public void lockForStockUpdate() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<ListingSizes> findSizes(VariantId variantId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void updateInStockSizes(VariantId variantId, List<String> inStockSizes) {
            throw new UnsupportedOperationException();
        }
    }
}
