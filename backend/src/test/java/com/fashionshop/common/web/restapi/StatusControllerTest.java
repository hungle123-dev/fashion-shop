package com.fashionshop.common.web.restapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Lát web không cần database: kiểm {@link WebSliceTestConfiguration} đủ cho mọi test controller (bảo mật, requestId,
 * handler lỗi, Clock cố định).
 */
@WebMvcTest(StatusController.class)
@Import(WebSliceTestConfiguration.class)
class StatusControllerTest {

    @MockitoBean(answers = Answers.RETURNS_DEEP_STUBS)
    JdbcClient jdbc;

    private final MockMvc mvc;

    StatusControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void status_tra_up_va_gio_tu_clock() throws Exception {
        mvc.perform(get("/api/v1/status"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.time").value(WebSliceTestConfiguration.NOW.toString()));
    }

    @Test
    void post_thieu_csrf_tra_403_csrf_invalid_kem_request_id() throws Exception {
        mvc.perform(post("/api/v1/status").header("X-Request-Id", "lat-web-12345"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("CSRF_INVALID"))
                .andExpect(jsonPath("$.type").value("https://fashionshop.local/errors/csrf-invalid"))
                .andExpect(jsonPath("$.requestId").value("lat-web-12345"));
    }

    @Test
    void api_quan_tri_chua_dang_nhap_tra_401() throws Exception {
        mvc.perform(get("/api/admin/v1/categories"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                .andExpect(jsonPath("$.status").value(401));
    }
}
