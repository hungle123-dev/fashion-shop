package com.fashionshop.inventory.stock.infrastructure.restapi;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fashionshop.WebSliceTestConfiguration;
import com.fashionshop.inventory.stock.application.port.driving.StockQueryUseCase;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StockController.class)
@Import(WebSliceTestConfiguration.class)
class StockControllerTest {

    private static final UUID S = UUID.fromString("00000000-0000-7000-8000-000000000001");
    private static final UUID M = UUID.fromString("00000000-0000-7000-8000-000000000002");
    private static final UUID UNKNOWN = UUID.fromString("00000000-0000-7000-8000-000000000404");

    @MockitoBean
    StockQueryUseCase stockQuery;

    private final MockMvc mvc;

    StockControllerTest(MockMvc mvc) {
        this.mvc = mvc;
    }

    @Test
    void tra_trang_thai_theo_thu_tu_gui_bo_trung_bo_sku_khong_co_va_khong_cache() throws Exception {
        given(stockQuery.statusOf(List.of(M, S, UNKNOWN))).willReturn(Map.of(S, "LOW_STOCK", M, "OUT_OF_STOCK"));

        mvc.perform(get("/api/v1/stock?sku_id=" + M + "&sku_id=" + S + "&sku_id=" + M + "&sku_id=" + UNKNOWN))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].skuId").value(M.toString()))
                .andExpect(jsonPath("$.items[0].status").value("OUT_OF_STOCK"))
                .andExpect(jsonPath("$.items[1].skuId").value(S.toString()))
                .andExpect(jsonPath("$.items[1].status").value("LOW_STOCK"))
                .andExpect(jsonPath("$.items[0].onHand").doesNotExist());
    }

    @Test
    void thieu_sku_id_la_400() throws Exception {
        mvc.perform(get("/api/v1/stock"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
        then(stockQuery).should(never()).statusOf(any());
    }

    @Test
    void sku_id_khong_phai_uuid_la_400() throws Exception {
        mvc.perform(get("/api/v1/stock?sku_id=abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"));
    }

    @Test
    void qua_50_sku_la_400() throws Exception {
        String query = IntStream.rangeClosed(1, 51)
                .mapToObj(i -> "sku_id=" + new UUID(0, i))
                .collect(Collectors.joining("&"));

        mvc.perform(get("/api/v1/stock?" + query))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("skuIds"));
        then(stockQuery).should(never()).statusOf(any());
    }
}
