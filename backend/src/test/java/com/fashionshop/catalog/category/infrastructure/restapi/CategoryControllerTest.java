package com.fashionshop.catalog.category.infrastructure.restapi;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CategoryController.class)
@Import(WebSliceTestConfiguration.class)
class CategoryControllerTest {

    private static final UUID NAM = UUID.fromString("019abcde-0000-7000-8000-000000000001");
    private static final UUID GIAY = UUID.fromString("019abcde-0000-7000-8000-000000000002");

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
}
