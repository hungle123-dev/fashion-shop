package com.fashionshop.catalog.listing.infrastructure.adapter;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NU;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategory;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CategorySnapshotAdapterTest {

    @Test
    void trai_phang_cay_kem_id_cha() {
        CategoryNodeView aoThun = new CategoryNodeView(NAM_AO_THUN.value(), "Áo thun", "nam/ao-thun", List.of());
        List<CategoryNodeView> tree = List.of(
                new CategoryNodeView(NAM.value(), "Nam", "nam", List.of(aoThun)),
                new CategoryNodeView(NU.value(), "Nữ", "nu", List.of()));
        CategorySnapshotAdapter adapter = new CategorySnapshotAdapter(new TreeOnly(tree));

        assertThat(adapter.findVisible())
                .containsExactly(
                        new VisibleCategory(NAM, null, "Nam", "nam"),
                        new VisibleCategory(NAM_AO_THUN, NAM, "Áo thun", "nam/ao-thun"),
                        new VisibleCategory(NU, null, "Nữ", "nu"));
    }

    /** Use case giả chỉ trả cây; adapter không được gọi gì khác. */
    private record TreeOnly(List<CategoryNodeView> tree) implements CategoryQueryUseCase {

        @Override
        public CategoryResolutionView resolve(String path) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<UUID> findIdByPath(String path) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<CategoryNodeView> findVisibleByPath(String path) {
            throw new UnsupportedOperationException();
        }
    }
}
