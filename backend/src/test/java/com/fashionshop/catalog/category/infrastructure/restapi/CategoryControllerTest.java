package com.fashionshop.catalog.category.infrastructure.restapi;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.catalog.category.application.dto.CategoryLinkView;
import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.category.domain.exception.CategoryNotFoundException;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CategoryController.class)
@Import(WebSliceTestConfiguration.class)
class CategoryControllerTest {

    private static final UUID NAM = UUID.fromString("019abcde-0000-7000-8000-000000000001");
    private static final UUID GIAY = UUID.fromString("019abcde-0000-7000-8000-000000000002");
    private static final UUID CHAY_BO = UUID.fromString("019abcde-0000-7000-8000-000000000003");

    @MockitoBean
    CategoryQueryUseCase categoryQuery;

    private final MockMvc mvc;

    CategoryControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void cay_tra_mang_nut_goc_dung_hinh_dang_openapi() throws Exception {
        given(categoryQuery.tree())
                .willReturn(List.of(new CategoryNodeView(
                        NAM, "Nam", "nam", List.of(new CategoryNodeView(GIAY, "Giày", "nam/giay", List.of())))));

        mvc.perform(get("/api/v1/categories/tree"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(NAM.toString()))
                .andExpect(jsonPath("$[0].name").value("Nam"))
                .andExpect(jsonPath("$[0].path").value("nam"))
                .andExpect(jsonPath("$[0].children[0].path").value("nam/giay"))
                // Nút lá vẫn có children: [] (bắt buộc trong OpenAPI, SRS-CODE-19 không dùng non_empty)
                .andExpect(jsonPath("$[0].children[0].children").isArray())
                .andExpect(jsonPath("$[0].children[0].children.length()").value(0));
    }

    @Test
    void cay_rong_tra_mang_rong_va_khach_chua_dang_nhap_goi_duoc() throws Exception {
        given(categoryQuery.tree()).willReturn(List.of());

        // Không cookie, không đăng nhập: GET /api/v1/** là permitAll
        mvc.perform(get("/api/v1/categories/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    // --- categories/resolve (lát C2, SRS-CAT-07) ---

    @Test
    void resolve_tim_thay_tra_hinh_dang_category_found_va_bo_seo_null() throws Exception {
        given(categoryQuery.resolve("nam/giay"))
                .willReturn(new CategoryResolutionView.Found(
                        GIAY,
                        "Giày",
                        "nam/giay",
                        "Giày nam",
                        null,
                        List.of(new CategoryLinkView("Nam", "nam"), new CategoryLinkView("Giày", "nam/giay")),
                        List.of(new CategoryNodeView(CHAY_BO, "Chạy bộ", "nam/giay/chay-bo", List.of()))));

        mvc.perform(get("/api/v1/categories/resolve").param("path", "nam/giay"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(GIAY.toString()))
                .andExpect(jsonPath("$.name").value("Giày"))
                .andExpect(jsonPath("$.path").value("nam/giay"))
                .andExpect(jsonPath("$.seoTitle").value("Giày nam"))
                .andExpect(jsonPath("$.seoDescription").doesNotExist())
                .andExpect(jsonPath("$.breadcrumb[0].name").value("Nam"))
                .andExpect(jsonPath("$.breadcrumb[1].path").value("nam/giay"))
                .andExpect(jsonPath("$.children[0].id").value(CHAY_BO.toString()))
                .andExpect(jsonPath("$.children[0].children.length()").value(0))
                .andExpect(jsonPath("$.redirectTo").doesNotExist());
    }

    @Test
    void resolve_path_cu_tra_hinh_dang_category_redirect_chi_co_redirect_to() throws Exception {
        given(categoryQuery.resolve("giay-chay"))
                .willReturn(new CategoryResolutionView.Redirect("/danh-muc/giay-chay-bo"));

        mvc.perform(get("/api/v1/categories/resolve").param("path", "giay-chay"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        { "redirectTo": "/danh-muc/giay-chay-bo" }""", JsonCompareMode.STRICT));
    }

    @Test
    void resolve_khong_thay_tra_404_problem_not_found() throws Exception {
        given(categoryQuery.resolve("khong-co")).willThrow(new CategoryNotFoundException("khong-co"));

        mvc.perform(get("/api/v1/categories/resolve").param("path", "khong-co"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.requestId").exists());
    }

    @Test
    void resolve_thieu_tham_so_path_tra_400_validation_failed() throws Exception {
        mvc.perform(get("/api/v1/categories/resolve"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("path"));
    }
}
