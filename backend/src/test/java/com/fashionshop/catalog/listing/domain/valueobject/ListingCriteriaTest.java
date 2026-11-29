package com.fashionshop.catalog.listing.domain.valueobject;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_GIAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.GenderFilter;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ListingCriteriaTest {

    private final CategoryScope nam = new CategoryScope(
            NAM,
            List.of(
                    new CategoryScope.Subcategory(NAM_AO_THUN, "ao-thun", "Áo thun"),
                    new CategoryScope.Subcategory(NAM_GIAY, "giay", "Giày")));

    @Test
    void khong_loc_gi_thi_chi_con_danh_muc_dang_xem() {
        ListingCriteria criteria = ListingCriteria.of(nam, ListingFilter.NONE);

        assertThat(criteria.categoryId()).isEqualTo(NAM);
        assertThat(criteria.sizes()).isEmpty();
        assertThat(criteria.colors()).isEmpty();
        assertThat(criteria.genders()).isEmpty();
        assertThat(criteria.subcategoryIds()).isEmpty();
        assertThat(criteria.priceMin()).isNull();
    }

    @Test
    void US02_AC8_nu_khop_ca_unisex_tre_em_thi_khong() {
        assertThat(ListingCriteria.of(nam, filterGenders(GenderFilter.WOMEN)).genders())
                .containsExactlyInAnyOrder("WOMEN", "UNISEX");
        assertThat(ListingCriteria.of(nam, filterGenders(GenderFilter.MEN, GenderFilter.KIDS))
                        .genders())
                .containsExactlyInAnyOrder("MEN", "UNISEX", "KIDS");
        assertThat(ListingCriteria.of(nam, filterGenders(GenderFilter.KIDS)).genders())
                .containsExactly("KIDS");
    }

    @Test
    void slug_danh_muc_con_giai_ra_id_slug_la_bi_bo_qua() {
        ListingFilter filter =
                new ListingFilter(Set.of(), Set.of(), null, null, Set.of(), Set.of("giay", "chay-bo", "nam"));

        assertThat(ListingCriteria.of(nam, filter).subcategoryIds()).containsExactly(NAM_GIAY);
    }

    @Test
    void chi_toan_slug_la_thi_nhu_khong_loc_danh_muc_con() {
        ListingFilter filter = new ListingFilter(Set.of(), Set.of(), null, null, Set.of(), Set.of("da-xoa"));

        assertThat(ListingCriteria.of(nam, filter).subcategoryIds()).isEmpty();
    }

    @Test
    void size_mau_va_khoang_gia_chuyen_nguyen() {
        ListingFilter filter = new ListingFilter(
                Set.of("M", "L"), Set.of(ColorFamily.BLACK), 500_000L, 1_000_000L, Set.of(), Set.of());

        ListingCriteria criteria = ListingCriteria.of(nam, filter);

        assertThat(criteria.sizes()).containsExactlyInAnyOrder("M", "L");
        assertThat(criteria.colors()).containsExactly(ColorFamily.BLACK);
        assertThat(criteria.priceMin()).isEqualTo(500_000L);
        assertThat(criteria.priceMax()).isEqualTo(1_000_000L);
    }

    @Test
    void gia_tu_lon_hon_gia_den_la_loi_lap_trinh() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new ListingFilter(Set.of(), Set.of(), 2L, 1L, Set.of(), Set.of()));
    }

    private static ListingFilter filterGenders(GenderFilter... genders) {
        return new ListingFilter(Set.of(), Set.of(), null, null, Set.of(genders), Set.of());
    }
}
