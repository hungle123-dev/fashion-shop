package com.fashionshop.catalog.listing.application.service;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_GIAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.listing.application.dto.ListingPageView;
import com.fashionshop.catalog.listing.application.dto.ListingQuery;
import com.fashionshop.catalog.listing.application.port.driven.ListingReadPort;
import com.fashionshop.catalog.listing.domain.exception.ListingCategoryNotFoundException;
import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCard;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCriteria;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingPage;
import com.fashionshop.catalog.listing.domain.valueobject.PriceRange;
import com.fashionshop.catalog.listing.domain.valueobject.SearchTerms;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.common.domain.error.ErrorCode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class ListingQueryServiceTest {

    private static final CategoryScope NAM_SCOPE =
            new CategoryScope(NAM, List.of(new CategoryScope.Subcategory(NAM_GIAY, "giay", "Giày")));

    private static final ListingCard CARD = new ListingCard(
            "x2a2b3",
            "ao-thun-den-x2a2b3",
            "Áo thun",
            "Đen",
            "sample/x2a2b3-1.webp",
            "Áo thun đen",
            199_000,
            249_000L,
            20,
            2);

    private final FakeListing listing = new FakeListing();
    private final List<String> scopeLookups = new ArrayList<>();
    private final ListingQueryService service = new ListingQueryService(
            path -> {
                scopeLookups.add(path);
                return path.equals("nam") ? Optional.of(NAM_SCOPE) : Optional.empty();
            },
            listing);

    @Test
    void US01_AC3_danh_muc_khong_co_hoac_dang_an_thi_404() {
        assertThatThrownBy(() -> service.listings(query("nu", List.of(), List.of(), "NEWEST", 1, 24)))
                .isInstanceOf(ListingCategoryNotFoundException.class)
                .extracting("code")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void the_co_url_trang_day_du_va_tong_so_trang_lam_tron_len() {
        listing.page = new ListingPage(List.of(CARD), 49);

        ListingPageView view = service.listings(query("nam", List.of(), List.of(), "NEWEST", 1, 24));

        assertThat(view.items()).singleElement().satisfies(item -> {
            assertThat(item.url()).isEqualTo("/san-pham/ao-thun-den-x2a2b3");
            assertThat(item.imageKey()).isEqualTo("sample/x2a2b3-1.webp");
            assertThat(item.discountPercent()).isEqualTo(20);
        });
        assertThat(view.totalItems()).isEqualTo(49);
        assertThat(view.totalPages()).isEqualTo(3);
        assertThat(view.page()).isEqualTo(1);
        assertThat(view.perPage()).isEqualTo(24);
    }

    @Test
    void US05_AC3_trang_3_bo_qua_48_dong_dau() {
        service.listings(query("nam", List.of(), List.of(), "PRICE_ASC", 3, 24));

        assertThat(listing.offset).isEqualTo(48);
        assertThat(listing.limit).isEqualTo(24);
        assertThat(listing.sort).isEqualTo(ListingSort.PRICE_ASC);
    }

    @Test
    void khong_co_dong_nao_thi_0_trang() {
        ListingPageView view = service.listings(query("nam", List.of(), List.of(), "NEWEST", 1, 24));

        assertThat(view.totalPages()).isZero();
        assertThat(view.facets().price()).isNull();
    }

    @Test
    void bo_loc_chuyen_thanh_tieu_chi_va_facet_duoc_ghep() {
        listing.counts = new ListingFacetCounts(
                Map.of("M", 4L),
                List.of(List.of("M")),
                Map.of("BLACK", 3L),
                Map.of("UNISEX", 2L),
                Map.of(NAM_GIAY, 1L),
                new PriceRange(100_000, 900_000));

        ListingPageView view =
                service.listings(query("nam", List.of("BLACK"), List.of("giay", "khong-co"), "NEWEST", 1, 24));

        assertThat(listing.criteria.colors()).containsExactly(ColorFamily.BLACK);
        assertThat(listing.criteria.subcategoryIds()).containsExactly(NAM_GIAY);
        assertThat(view.facets().size()).containsExactly(new ListingPageView.FacetValueView("M", null, 4));
        assertThat(view.facets().color()).containsExactly(new ListingPageView.FacetValueView("BLACK", "Đen", 3));
        assertThat(view.facets().gender())
                .containsExactly(
                        new ListingPageView.FacetValueView("MEN", null, 2),
                        new ListingPageView.FacetValueView("WOMEN", null, 2));
        assertThat(view.facets().subcategory()).containsExactly(new ListingPageView.FacetValueView("giay", "Giày", 1));
        assertThat(view.facets().price()).isEqualTo(new ListingPageView.PriceRangeView(100_000, 900_000));
    }

    @Test
    void US04_tim_khong_kem_danh_muc_khong_hoi_danh_muc_facet_danh_muc_con_rong() {
        listing.counts = new ListingFacetCounts(Map.of(), List.of(), Map.of(), Map.of(), Map.of(NAM_GIAY, 1L), null);

        ListingPageView view = service.listings(search(null, "  Áo THUN ", "RELEVANCE"));

        assertThat(scopeLookups).isEmpty();
        assertThat(listing.criteria.categoryId()).isNull();
        assertThat(listing.criteria.terms()).isEqualTo(new SearchTerms(List.of("ao", "thun")));
        assertThat(listing.criteria.subcategoryIds()).isEmpty();
        assertThat(listing.sort).isEqualTo(ListingSort.RELEVANCE);
        assertThat(view.facets().subcategory()).isEmpty();
    }

    @Test
    void tim_trong_danh_muc_van_404_khi_danh_muc_khong_co() {
        assertThatThrownBy(() -> service.listings(search("nu", "ao", "NEWEST")))
                .isInstanceOf(ListingCategoryNotFoundException.class);
    }

    @Test
    void tim_trong_danh_muc_giu_ca_danh_muc_va_tu_khoa() {
        service.listings(search("nam", "giày", "PRICE_ASC"));

        assertThat(listing.criteria.categoryId()).isEqualTo(NAM);
        assertThat(listing.criteria.terms()).isEqualTo(new SearchTerms(List.of("giay")));
        assertThat(listing.criteria.subcategoryIds()).containsExactly(NAM_GIAY);
    }

    @Test
    void sap_theo_do_giong_ma_khong_co_tu_khoa_la_loi_lap_trinh() {
        assertThatThrownBy(() -> service.listings(query("nam", List.of(), List.of(), "RELEVANCE", 1, 24)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static ListingQuery query(
            String path, List<String> colors, List<String> subcategories, String sort, int page, int perPage) {
        return new ListingQuery(
                path, null, List.of(), colors, null, null, List.of(), subcategories, sort, page, perPage);
    }

    private static ListingQuery search(@Nullable String path, String q, String sort) {
        return new ListingQuery(path, q, List.of(), List.of(), null, null, List.of(), List.of("giay"), sort, 1, 24);
    }

    /** Bảng đọc giả: ghi lại tham số nhận được, trả dữ liệu đặt sẵn. */
    private static final class FakeListing implements ListingReadPort {

        ListingPage page = new ListingPage(List.of(), 0);
        ListingFacetCounts counts = new ListingFacetCounts(Map.of(), List.of(), Map.of(), Map.of(), Map.of(), null);

        @Nullable
        ListingCriteria criteria;

        @Nullable
        ListingSort sort;

        long offset;
        int limit;

        @Override
        public ListingPage findPage(ListingCriteria criteria, ListingSort sort, long offset, int limit) {
            this.criteria = criteria;
            this.sort = sort;
            this.offset = offset;
            this.limit = limit;
            return page;
        }

        @Override
        public ListingFacetCounts countFacets(ListingCriteria criteria) {
            return counts;
        }

        @Override
        public boolean hasInStockSize(VariantId variantId) {
            throw new UnsupportedOperationException();
        }
    }
}
