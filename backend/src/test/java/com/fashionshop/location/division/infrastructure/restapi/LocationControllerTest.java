package com.fashionshop.location.division.infrastructure.restapi;

import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.location.division.application.dto.ProvinceView;
import com.fashionshop.location.division.application.dto.WardView;
import com.fashionshop.location.division.application.port.driving.DivisionQueryUseCase;
import com.fashionshop.location.division.domain.exception.ProvinceNotFoundException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(LocationController.class)
@Import(WebSliceTestConfiguration.class)
class LocationControllerTest {

    /** 02-catalog mục 9: dữ liệu chỉ đổi khi deploy, trình duyệt và proxy giữ một ngày. */
    private static final String ONE_DAY = "max-age=86400, public";

    @MockitoBean
    DivisionQueryUseCase divisionQuery;

    private final MockMvc mvc;

    LocationControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void tinh_tra_mang_code_name_va_cache_mot_ngay() throws Exception {
        given(divisionQuery.provinces())
                .willReturn(List.of(
                        new ProvinceView("01", "Thành phố Hà Nội"), new ProvinceView("79", "Thành phố Hồ Chí Minh")));

        // Không cookie, không đăng nhập: GET /api/v1/** là permitAll
        mvc.perform(get("/api/v1/locations/provinces"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", ONE_DAY))
                .andExpect(content().json("""
                        [ { "code": "01", "name": "Thành phố Hà Nội" },
                          { "code": "79", "name": "Thành phố Hồ Chí Minh" } ]""", JsonCompareMode.STRICT));
    }

    @Test
    void phuong_cua_tinh_tra_mang_code_name_va_cache_mot_ngay() throws Exception {
        given(divisionQuery.wards("79")).willReturn(List.of(new WardView("26743", "Phường Bến Thành")));

        mvc.perform(get("/api/v1/locations/provinces/79/wards"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", ONE_DAY))
                .andExpect(content().json("""
                        [ { "code": "26743", "name": "Phường Bến Thành" } ]""", JsonCompareMode.STRICT));
    }

    @Test
    void tinh_khong_co_tra_404_problem_not_found_khong_cache() throws Exception {
        given(divisionQuery.wards("99")).willThrow(new ProvinceNotFoundException("99"));

        mvc.perform(get("/api/v1/locations/provinces/99/wards"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.requestId").exists())
                .andExpect(header().string("Cache-Control", not(ONE_DAY)));
    }
}
