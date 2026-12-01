package com.fashionshop.catalog.listing.infrastructure.restapi;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.BreadcrumbView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ColorView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ImageView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ProductView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.SkuView;
import com.fashionshop.catalog.listing.application.port.driving.VariantQueryUseCase;
import com.fashionshop.catalog.listing.domain.exception.ListingVariantNotFoundException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VariantController.class)
@Import(WebSliceTestConfiguration.class)
class VariantControllerTest {

    private static final UUID PRODUCT_ID = UUID.fromString("019abcde-0000-7000-8000-000000000100");
    private static final UUID SKU_M = UUID.fromString("019abcde-0000-7000-8000-000000000301");

    @MockitoBean
    VariantQueryUseCase variantQuery;

    private final MockMvc mvc;

    VariantControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void hinh_dang_dung_openapi_ghep_url_anh_va_bo_gia_so_sanh_null() throws Exception {
        given(variantQuery.detail("x2a2b3"))
                .willReturn(new VariantDetailView(
                        "x2a2b3",
                        "/san-pham/ao-thun-den-x2a2b3",
                        "ACTIVE",
                        true,
                        new ProductView(PRODUCT_ID, "Áo thun", "<p>Mát</p>", "Cotton", "Giặt máy", "UNISEX"),
                        "Đen",
                        "#111111",
                        199_000,
                        null,
                        0,
                        List.of(new ImageView("sample/x2a2b3-1.webp", "Mặt trước", 1600, 2000)),
                        List.of(new ColorView("x2a2b3", "Đen", "#111111", "/san-pham/ao-thun-den-x2a2b3", true)),
                        List.of(new SkuView(SKU_M, "M")),
                        null,
                        List.of(new BreadcrumbView("Nam", "nam")),
                        true));

        mvc.perform(get("/api/v1/variants/x2a2b3"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.canonicalPath").value("/san-pham/ao-thun-den-x2a2b3"))
                .andExpect(jsonPath("$.product.id").value(PRODUCT_ID.toString()))
                .andExpect(jsonPath("$.product.description").value("<p>Mát</p>"))
                .andExpect(jsonPath("$.compareAtPrice").doesNotExist())
                .andExpect(jsonPath("$.sizeChart").doesNotExist())
                .andExpect(jsonPath("$.images[0].url").value("/sample/x2a2b3-1.webp"))
                .andExpect(jsonPath("$.images[0].width").value(1600))
                .andExpect(jsonPath("$.colors[0].current").value(true))
                .andExpect(jsonPath("$.skus[0].skuId").value(SKU_M.toString()))
                .andExpect(jsonPath("$.breadcrumb[0].path").value("nam"))
                .andExpect(jsonPath("$.anySizeInStock").value(true));
    }

    @Test
    void khong_co_trang_thi_404_problem_details() throws Exception {
        given(variantQuery.detail("abc")).willThrow(new ListingVariantNotFoundException("abc"));

        mvc.perform(get("/api/v1/variants/abc"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
