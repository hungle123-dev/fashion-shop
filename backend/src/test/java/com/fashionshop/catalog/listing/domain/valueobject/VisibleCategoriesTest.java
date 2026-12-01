package com.fashionshop.catalog.listing.domain.valueobject;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.categoryId;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.visibleCategories;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class VisibleCategoriesTest {

    @Test
    void lineage_di_tu_goc_toi_chinh_no() {
        assertThat(visibleCategories().lineageOf(NAM_AO_THUN))
                .extracting(VisibleCategory::name)
                .containsExactly("Nam", "Áo thun");
    }

    @Test
    void danh_muc_goc_chi_co_chinh_no() {
        assertThat(visibleCategories().lineageOf(NAM))
                .extracting(VisibleCategory::name)
                .containsExactly("Nam");
    }

    @Test
    void danh_muc_khong_hien_thi_thi_rong() {
        VisibleCategories categories = visibleCategories();

        assertThat(categories.contains(categoryId(99))).isFalse();
        assertThat(categories.lineageOf(categoryId(99))).isEmpty();
    }

    @Test
    void du_lieu_vong_cha_con_khong_lam_treo() {
        CategoryId a = categoryId(10);
        CategoryId b = categoryId(11);
        VisibleCategories looped = VisibleCategories.from(
                List.of(new VisibleCategory(a, b, "A", "a"), new VisibleCategory(b, a, "B", "b")));

        assertThat(looped.lineageOf(a)).extracting(VisibleCategory::name).containsExactly("B", "A");
    }
}
