package com.fashionshop.catalog.adapter.in.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.catalog.application.port.in.CategoryNodeView;
import com.fashionshop.catalog.application.port.in.GetCategoryTreeQuery;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** Ánh xạ đường dẫn và hình dạng JSON. Bảo mật kiểm ở CategoryApiIT với cấu hình thật. */
@WebMvcTest(CategoryController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(WebSliceTestConfiguration.class)
class CategoryControllerTest {

    private final MockMvc mvc;

    CategoryControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void tra_cay_danh_muc_long_nhau() throws Exception {
        mvc.perform(get("/api/v1/categories/tree"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Nam"))
                .andExpect(jsonPath("$[0].path").value("nam"))
                .andExpect(jsonPath("$[0].children[0].name").value("Giày"))
                .andExpect(jsonPath("$[0].children[0].path").value("nam/giay"))
                .andExpect(jsonPath("$[0].children[0].children").isEmpty());
    }

    @TestConfiguration
    static class FakeUseCase {

        @Bean
        GetCategoryTreeQuery getCategoryTree() {
            CategoryNodeView giay = new CategoryNodeView(UUID.randomUUID(), "Giày", "nam/giay", List.of());
            return () -> List.of(new CategoryNodeView(UUID.randomUUID(), "Nam", "nam", List.of(giay)));
        }
    }
}
