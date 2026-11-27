package com.fashionshop.platform.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.shared.DomainException;
import com.fashionshop.shared.ErrorCode;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Lỗi của Spring MVC giữ đúng mã 4xx, chỉ lỗi bất ngờ mới thành 500; lỗi bảo mật để Spring Security xử lý (K-036). */
class ProblemDetailsHandlerTest {

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new SampleController())
            .setControllerAdvice(new ProblemDetailsHandler())
            .build();

    @Test
    void tham_so_sai_dinh_dang_tra_400_khong_phai_500() throws Exception {
        mvc.perform(get("/sample/items/khong-phai-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("Tham số id không đúng định dạng."));
    }

    @Test
    void thieu_tham_so_bat_buoc_tra_400() throws Exception {
        mvc.perform(get("/sample/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Thiếu tham số q."));
    }

    @Test
    void sai_phuong_thuc_tra_405_kem_header_allow() throws Exception {
        mvc.perform(delete("/sample/items/" + UUID.randomUUID()))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET"))
                .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void sai_content_type_tra_415() throws Exception {
        mvc.perform(post("/sample/echo").contentType(MediaType.TEXT_PLAIN).content("abc"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
    }

    @Test
    void loi_nghiep_vu_tra_dung_ma_cua_error_code() throws Exception {
        mvc.perform(get("/sample/slug-taken"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SLUG_TAKEN"))
                .andExpect(jsonPath("$.type").value("https://fashionshop.local/errors/slug-taken"));
    }

    @Test
    void loi_bat_ngo_tra_500_khong_lo_chi_tiet() throws Exception {
        mvc.perform(get("/sample/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.detail").value(ErrorCode.INTERNAL_ERROR.title()));
    }

    @Test
    void tu_choi_quyen_khong_bi_doi_thanh_500_ma_chay_tiep_toi_spring_security() {
        assertThatThrownBy(() -> mvc.perform(get("/sample/denied")))
                .satisfies(thrown -> assertThat(NestedExceptionUtils.getMostSpecificCause(thrown))
                        .isInstanceOf(AccessDeniedException.class));
    }

    @RestController
    static class SampleController {

        @GetMapping("/sample/items/{id}")
        String item(@PathVariable UUID id) {
            return id.toString();
        }

        @GetMapping("/sample/search")
        String search(@RequestParam String q) {
            return q;
        }

        @PostMapping(path = "/sample/echo", consumes = MediaType.APPLICATION_JSON_VALUE)
        Map<String, Object> echo(@RequestBody Map<String, Object> body) {
            return body;
        }

        @GetMapping("/sample/slug-taken")
        String slugTaken() {
            throw new DomainException(ErrorCode.SLUG_TAKEN, "Slug giay đã có trong danh mục này.");
        }

        @GetMapping("/sample/boom")
        String boom() {
            throw new IllegalStateException("chi tiết nội bộ không được lộ ra");
        }

        @GetMapping("/sample/denied")
        String denied() {
            throw new AccessDeniedException("thiếu quyền");
        }
    }
}
