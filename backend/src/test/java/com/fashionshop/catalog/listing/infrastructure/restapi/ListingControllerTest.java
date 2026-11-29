package com.fashionshop.catalog.listing.infrastructure.restapi;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.catalog.listing.application.dto.ListingPageView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.FacetValueView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.FacetsView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.ItemView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.PriceRangeView;
import com.fashionshop.catalog.listing.application.dto.ListingQuery;
import com.fashionshop.catalog.listing.application.port.driving.ListingQueryUseCase;
import com.fashionshop.catalog.listing.domain.exception.ListingCategoryNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ListingController.class)
@Import(WebSliceTestConfiguration.class)
class ListingControllerTest {

    private static final FacetsView NO_FACETS = new FacetsView(List.of(), List.of(), List.of(), List.of(), null);

    @MockitoBean
    ListingQueryUseCase listingQuery;

    private final MockMvc mvc;

    ListingControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void tham_so_snake_case_va_tham_so_lap_vao_dung_truong_mac_dinh_dung() throws Exception {
        given(listingQuery.listings(any())).willReturn(new ListingPageView(List.of(), 1, 24, 0, 0, NO_FACETS));

        mvc.perform(get("/api/v1/listings?category_path=nam/giay&size=M&size=L&color=BLACK&color=NAVY"
                        + "&price_min=500000&price_max=1000000&gender=WOMEN&subcategory=chay-bo"))
                .andExpect(status().isOk());

        then(listingQuery)
                .should()
                .listings(new ListingQuery(
                        "nam/giay",
                        null,
                        List.of("M", "L"),
                        List.of("BLACK", "NAVY"),
                        500_000L,
                        1_000_000L,
                        List.of("WOMEN"),
                        List.of("chay-bo"),
                        "NEWEST",
                        1,
                        24));
    }

    @Test
    void hinh_dang_dung_openapi_ghep_url_anh_va_bo_truong_null() throws Exception {
        given(listingQuery.listings(any()))
                .willReturn(new ListingPageView(
                        List.of(new ItemView(
                                "x2a2b3",
                                "/san-pham/ao-thun-den-x2a2b3",
                                "Áo thun",
                                "Đen",
                                "sample/x2a2b3-1.webp",
                                "Áo thun đen",
                                199_000,
                                null,
                                0,
                                3)),
                        2,
                        24,
                        30,
                        2,
                        new FacetsView(
                                List.of(new FacetValueView("M", null, 0)),
                                List.of(new FacetValueView("BLACK", "Đen", 12)),
                                List.of(new FacetValueView("WOMEN", null, 5)),
                                List.of(),
                                new PriceRangeView(199_000, 990_000))));

        mvc.perform(get("/api/v1/listings?category_path=nam&page=2&sort=PRICE_DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].variantCode").value("x2a2b3"))
                .andExpect(jsonPath("$.items[0].url").value("/san-pham/ao-thun-den-x2a2b3"))
                .andExpect(jsonPath("$.items[0].imageUrl").value("/sample/x2a2b3-1.webp"))
                .andExpect(jsonPath("$.items[0].compareAtPrice").doesNotExist())
                .andExpect(jsonPath("$.items[0].discountPercent").value(0))
                .andExpect(jsonPath("$.items[0].colorCount").value(3))
                .andExpect(jsonPath("$.page").value(2))
                .andExpect(jsonPath("$.perPage").value(24))
                .andExpect(jsonPath("$.totalItems").value(30))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.facets.size[0].value").value("M"))
                .andExpect(jsonPath("$.facets.size[0].label").doesNotExist())
                .andExpect(jsonPath("$.facets.size[0].count").value(0))
                .andExpect(jsonPath("$.facets.color[0].label").value("Đen"))
                .andExpect(jsonPath("$.facets.subcategory").isArray())
                .andExpect(jsonPath("$.facets.price.min").value(199_000))
                .andExpect(jsonPath("$.facets.price.max").value(990_000));
    }

    @Test
    void thieu_ca_category_path_lan_q_tra_400() throws Exception {
        mvc.perform(get("/api/v1/listings"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("scopePresent"));
        then(listingQuery).should(never()).listings(any());
    }

    @Test
    void US04_chi_co_q_thi_mac_dinh_sap_theo_do_giong() throws Exception {
        given(listingQuery.listings(any())).willReturn(new ListingPageView(List.of(), 1, 24, 0, 0, NO_FACETS));

        mvc.perform(get("/api/v1/listings").queryParam("q", "Áo thun")).andExpect(status().isOk());

        then(listingQuery)
                .should()
                .listings(new ListingQuery(
                        null, "Áo thun", List.of(), List.of(), null, null, List.of(), List.of(), "RELEVANCE", 1, 24));
    }

    @Test
    void co_q_van_chon_duoc_cach_sap_khac() throws Exception {
        given(listingQuery.listings(any())).willReturn(new ListingPageView(List.of(), 1, 24, 0, 0, NO_FACETS));

        mvc.perform(get("/api/v1/listings?category_path=nam&q=giay&sort=PRICE_ASC"))
                .andExpect(status().isOk());

        then(listingQuery)
                .should()
                .listings(new ListingQuery(
                        "nam", "giay", List.of(), List.of(), null, null, List.of(), List.of(), "PRICE_ASC", 1, 24));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\u0301"})
    void US04_AC4_q_rong_sau_chuan_hoa_tra_400(String q) throws Exception {
        mvc.perform(get("/api/v1/listings").queryParam("q", q))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("keywordValid"));
        then(listingQuery).should(never()).listings(any());
    }

    @Test
    void sap_theo_do_giong_ma_khong_co_q_tra_400() throws Exception {
        mvc.perform(get("/api/v1/listings?category_path=nam&sort=RELEVANCE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("sortValid"));
        then(listingQuery).should(never()).listings(any());
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "color=XANH",
                "gender=UNISEX",
                "sort=CHEAPEST",
                "page=0",
                "page=abc",
                "per_page=49",
                "price_min=-1",
                "price_min=900&price_max=100",
                "size=M&size=",
                "size=QUA_HAI_MUOI_KY_TU_XXXX"
            })
    void gia_tri_sai_dinh_dang_tra_400_validation_failed(String params) throws Exception {
        mvc.perform(get("/api/v1/listings?category_path=nam&" + params))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        then(listingQuery).should(never()).listings(any());
    }

    @Test
    void danh_muc_khong_co_tra_404_problem() throws Exception {
        given(listingQuery.listings(any())).willThrow(new ListingCategoryNotFoundException("khong-co"));

        mvc.perform(get("/api/v1/listings?category_path=khong-co"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
