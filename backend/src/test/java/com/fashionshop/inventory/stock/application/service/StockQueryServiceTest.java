package com.fashionshop.inventory.stock.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StockQueryServiceTest {

    private static final UUID OUT = new UUID(0, 1);
    private static final UUID LOW = new UUID(0, 2);
    private static final UUID IN = new UUID(0, 3);
    private static final UUID MISSING = new UUID(0, 4);

    private final InMemoryStock stock = new InMemoryStock()
            .with(new SkuId(OUT), 2, 2)
            .with(new SkuId(LOW), 3, 0)
            .with(new SkuId(IN), 9, 1);
    private final StockQueryService service = new StockQueryService(stock, () -> 3);

    @Test
    void trang_thai_theo_nguong_cau_hinh_sku_chua_co_dong_bi_bo_qua() {
        assertThat(service.statusOf(List.of(OUT, LOW, IN, MISSING)))
                .containsOnlyKeys(OUT, LOW, IN)
                .containsEntry(OUT, "OUT_OF_STOCK")
                .containsEntry(LOW, "LOW_STOCK")
                .containsEntry(IN, "IN_STOCK");
    }

    @Test
    void biet_da_co_sku_nao_co_hang_chua() {
        assertThat(service.hasAnyOnHand()).isTrue();
        assertThat(new StockQueryService(new InMemoryStock(), () -> 3).hasAnyOnHand())
                .isFalse();
    }
}
