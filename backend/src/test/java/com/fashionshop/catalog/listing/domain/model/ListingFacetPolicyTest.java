package com.fashionshop.catalog.listing.domain.model;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_GIAY;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacets;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacets.Value;
import com.fashionshop.catalog.listing.domain.valueobject.PriceRange;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ListingFacetPolicyTest {

    private final ListingFacetPolicy policy = new ListingFacetPolicy(new CategoryScope(
            NAM,
            List.of(
                    new CategoryScope.Subcategory(NAM_AO_THUN, "ao-thun", "Áo thun"),
                    new CategoryScope.Subcategory(NAM_GIAY, "giay", "Giày"))));

    @Test
    void US02_AC4_size_theo_thu_tu_ghep_tu_cac_mau_so_0_van_co_mat_khong_co_nhan() {
        // Màu Navy thiếu S: thứ tự vẫn S, M, L, XL (SizeOrder), XL hết hàng ở mọi màu vẫn hiện với số 0
        ListingFacets facets = policy.facets(new ListingFacetCounts(
                Map.of("S", 3L, "M", 1L, "L", 2L, "XL", 0L),
                List.of(List.of("S", "M", "L", "XL"), List.of("M", "L", "XL")),
                Map.of(),
                Map.of(),
                Map.of(),
                null));

        assertThat(facets.size())
                .containsExactly(
                        new Value("S", null, 3),
                        new Value("M", null, 1),
                        new Value("L", null, 2),
                        new Value("XL", null, 0));
    }

    @Test
    void mau_sap_theo_thu_tu_nhom_mau_kem_nhan_tieng_viet() {
        ListingFacets facets = policy.facets(counts(Map.of("NAVY", 2L, "BLACK", 0L), Map.of(), Map.of()));

        assertThat(facets.color()).containsExactly(new Value("BLACK", "Đen", 0), new Value("NAVY", "Xanh navy", 2));
    }

    @Test
    void US02_AC8_hang_unisex_cong_vao_ca_nam_lan_nu_khong_vao_tre_em() {
        ListingFacets facets = policy.facets(counts(Map.of(), Map.of("MEN", 4L, "UNISEX", 3L, "KIDS", 1L), Map.of()));

        assertThat(facets.gender())
                .containsExactly(new Value("MEN", null, 7), new Value("WOMEN", null, 3), new Value("KIDS", null, 1));
    }

    @Test
    void danh_muc_khong_co_hang_tre_em_thi_khong_hien_lua_chon_tre_em() {
        ListingFacets facets = policy.facets(counts(Map.of(), Map.of("MEN", 2L), Map.of()));

        assertThat(facets.gender()).containsExactly(new Value("MEN", null, 2));
    }

    @Test
    void moi_danh_muc_con_dang_hien_thi_deu_co_mat_theo_thu_tu_admin() {
        ListingFacets facets = policy.facets(counts(Map.of(), Map.of(), Map.of(NAM_GIAY, 5L)));

        assertThat(facets.subcategory())
                .containsExactly(new Value("ao-thun", "Áo thun", 0), new Value("giay", "Giày", 5));
    }

    @Test
    void tim_kiem_khong_kem_danh_muc_thi_facet_danh_muc_con_rong() {
        ListingFacets facets =
                new ListingFacetPolicy(null).facets(counts(Map.of("BLACK", 1L), Map.of(), Map.of(NAM_GIAY, 5L)));

        assertThat(facets.subcategory()).isEmpty();
        assertThat(facets.color()).containsExactly(new Value("BLACK", "Đen", 1));
    }

    @Test
    void khoang_gia_chuyen_nguyen_null_khi_khong_co_dong() {
        assertThat(policy.facets(counts(Map.of(), Map.of(), Map.of())).price()).isNull();
        assertThat(policy.facets(new ListingFacetCounts(
                                Map.of(), List.of(), Map.of(), Map.of(), Map.of(), new PriceRange(100, 900)))
                        .price())
                .isEqualTo(new PriceRange(100, 900));
    }

    private static ListingFacetCounts counts(
            Map<String, Long> colors,
            Map<String, Long> genders,
            Map<com.fashionshop.catalog.listing.domain.valueobject.CategoryId, Long> subcategories) {
        return new ListingFacetCounts(Map.of(), List.of(), colors, genders, subcategories, null);
    }
}
