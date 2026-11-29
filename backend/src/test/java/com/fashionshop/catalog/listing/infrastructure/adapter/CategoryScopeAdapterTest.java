package com.fashionshop.catalog.listing.infrastructure.adapter;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_GIAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CategoryScopeAdapterTest {

    private final CategoryScopeAdapter adapter = new CategoryScopeAdapter(new VisibleByPathOnly());

    @Test
    void slug_danh_muc_con_la_doan_cuoi_cua_path() {
        assertThat(adapter.findVisible("nam"))
                .contains(new CategoryScope(
                        NAM,
                        List.of(
                                new CategoryScope.Subcategory(NAM_AO_THUN, "ao-thun", "Áo thun"),
                                new CategoryScope.Subcategory(NAM_GIAY, "giay", "Giày"))));
    }

    @Test
    void category_khong_thay_thi_rong() {
        assertThat(adapter.findVisible("nu")).isEmpty();
    }

    /** Use case giả chỉ biết danh mục "nam"; adapter không được gọi gì khác. */
    private static final class VisibleByPathOnly implements CategoryQueryUseCase {

        @Override
        public Optional<CategoryNodeView> findVisibleByPath(String path) {
            if (!path.equals("nam")) {
                return Optional.empty();
            }
            return Optional.of(new CategoryNodeView(
                    NAM.value(),
                    "Nam",
                    "nam",
                    List.of(
                            new CategoryNodeView(NAM_AO_THUN.value(), "Áo thun", "nam/ao-thun", List.of()),
                            new CategoryNodeView(NAM_GIAY.value(), "Giày", "nam/giay", List.of()))));
        }

        @Override
        public List<CategoryNodeView> tree() {
            throw new UnsupportedOperationException();
        }

        @Override
        public CategoryResolutionView resolve(String path) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<UUID> findIdByPath(String path) {
            throw new UnsupportedOperationException();
        }
    }
}
