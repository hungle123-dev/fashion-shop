package com.fashionshop.common.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.OptimisticLockingFailureException;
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

/**
 * Body lỗi theo SRS-GEN mục 3: lỗi Spring MVC giữ đúng mã 4xx, lỗi nghiệp vụ theo mã nó mang, chỉ lỗi bất ngờ mới
 * thành 500; lỗi bảo mật để Spring Security xử lý.
 */
class ProblemDetailsHandlerTest {

    private static final UUID REQUEST_ID = UUID.fromString("019abcde-0000-7000-8000-000000000001");

    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new SampleController())
            .setControllerAdvice(new ProblemDetailsHandler())
            .addFilters(new RequestIdFilter(() -> REQUEST_ID))
            .build();

    @Test
    void loi_nghiep_vu_tra_dung_ma_kem_extension_va_errors() throws Exception {
        mvc.perform(get("/sample/slug-taken"))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://fashionshop.local/errors/slug-taken"))
                .andExpect(jsonPath("$.title").value(ErrorCode.SLUG_TAKEN.title()))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.code").value("SLUG_TAKEN"))
                .andExpect(jsonPath("$.detail").value("Slug giay đã có trong danh mục này."))
                .andExpect(jsonPath("$.requestId").value(REQUEST_ID.toString()))
                .andExpect(jsonPath("$.takenSlug").value("giay"))
                .andExpect(jsonPath("$.errors[0].field").value("slug"))
                .andExpect(jsonPath("$.errors[0].code").value("SLUG_TAKEN"));
    }

    @Test
    void tham_so_sai_dinh_dang_tra_400_kem_ten_tham_so() throws Exception {
        mvc.perform(get("/sample/items/khong-phai-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("Tham số id không đúng định dạng."))
                .andExpect(jsonPath("$.errors[0].field").value("id"))
                .andExpect(jsonPath("$.requestId").value(REQUEST_ID.toString()));
    }

    @Test
    void thieu_tham_so_bat_buoc_tra_400_kem_ten_tham_so() throws Exception {
        mvc.perform(get("/sample/search"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Thiếu tham số q."))
                .andExpect(jsonPath("$.errors[0].field").value("q"));
    }

    @Test
    void body_sai_rang_buoc_tra_400_kem_truong_loi() throws Exception {
        mvc.perform(post("/sample/echo").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("name"))
                .andExpect(jsonPath("$.errors[0].code").value("VALIDATION_FAILED"));
    }

    @Test
    void json_hong_tra_400() throws Exception {
        mvc.perform(post("/sample/echo").contentType(MediaType.APPLICATION_JSON).content("{hong"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.detail").value("Nội dung yêu cầu không đọc được."));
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
    void duong_dan_khong_co_tra_404() throws Exception {
        mvc.perform(get("/sample/khong-co"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void xung_dot_phien_ban_tra_412() throws Exception {
        mvc.perform(get("/sample/stale"))
                .andExpect(status().isPreconditionFailed())
                .andExpect(jsonPath("$.code").value("PRECONDITION_FAILED"));
    }

    @Test
    void loi_bat_ngo_tra_500_khong_lo_chi_tiet() throws Exception {
        mvc.perform(get("/sample/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_ERROR"))
                .andExpect(jsonPath("$.requestId").value(REQUEST_ID.toString()))
                .andExpect(jsonPath("$.detail").doesNotExist());
    }

    @Test
    void tu_choi_quyen_khong_bi_doi_thanh_500_ma_chay_tiep_toi_spring_security() {
        assertThatThrownBy(() -> mvc.perform(get("/sample/denied")))
                .satisfies(thrown -> assertThat(NestedExceptionUtils.getMostSpecificCause(thrown))
                        .isInstanceOf(AccessDeniedException.class));
    }

    static class SlugTakenSampleException extends DomainException {
        SlugTakenSampleException() {
            super(ErrorCode.SLUG_TAKEN, "Slug giay đã có trong danh mục này.");
            withExtension("takenSlug", "giay");
            withFieldError("slug", ErrorCode.SLUG_TAKEN);
        }
    }

    record SampleRequest(@NotBlank String name) {}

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
        SampleRequest echo(@Valid @RequestBody SampleRequest body) {
            return body;
        }

        @GetMapping("/sample/slug-taken")
        String slugTaken() {
            throw new SlugTakenSampleException();
        }

        @GetMapping("/sample/stale")
        String stale() {
            throw new OptimisticLockingFailureException("phiên bản cũ");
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
