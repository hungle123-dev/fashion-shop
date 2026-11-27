package com.fashionshop.common.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class RequestIdFilterTest {

    private static final UUID GENERATED = UUID.fromString("019abcde-0000-7000-8000-000000000001");

    private final RequestIdFilter filter = new RequestIdFilter(() -> GENERATED);

    @Test
    void giu_request_id_hop_le_tu_client() throws Exception {
        MockHttpServletResponse response = run("tu-client-12345");

        assertThat(response.getHeader(RequestIdFilter.HEADER)).isEqualTo("tu-client-12345");
    }

    @Test
    void sinh_moi_khi_client_khong_gui() throws Exception {
        MockHttpServletResponse response = run(null);

        assertThat(response.getHeader(RequestIdFilter.HEADER)).isEqualTo(GENERATED.toString());
    }

    @Test
    void sinh_moi_khi_gia_tri_tu_client_co_ky_tu_la_hoac_qua_ngan() throws Exception {
        assertThat(run("<script>alert(1)</script>").getHeader(RequestIdFilter.HEADER))
                .isEqualTo(GENERATED.toString());
        assertThat(run("abc").getHeader(RequestIdFilter.HEADER)).isEqualTo(GENERATED.toString());
        assertThat(run("dong-1\nGIA-DONG-LOG").getHeader(RequestIdFilter.HEADER))
                .isEqualTo(GENERATED.toString());
    }

    @Test
    void dat_mdc_va_request_attribute_trong_luc_xu_ly_roi_xoa_mdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestIdFilter.HEADER, "tu-client-12345");
        AtomicReference<String> mdcDuringChain = new AtomicReference<>();

        filter.doFilter(request, new MockHttpServletResponse(), (req, res) -> mdcDuringChain.set(MDC.get("requestId")));

        assertThat(mdcDuringChain).hasValue("tu-client-12345");
        assertThat(RequestIdFilter.currentRequestId(request)).isEqualTo("tu-client-12345");
        assertThat(MDC.get("requestId")).isNull();
    }

    private MockHttpServletResponse run(String headerValue) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        if (headerValue != null) {
            request.addHeader(RequestIdFilter.HEADER, headerValue);
        }
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (req, res) -> {});
        return response;
    }
}
