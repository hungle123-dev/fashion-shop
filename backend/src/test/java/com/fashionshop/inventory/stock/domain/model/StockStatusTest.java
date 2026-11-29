package com.fashionshop.inventory.stock.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.inventory.stock.domain.valueobject.StockLevel;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StockStatusTest {

    @ParameterizedTest(name = "onHand={0}, reserved={1}, ngưỡng {2} → {3}")
    @CsvSource({
        "0, 0, 3, OUT_OF_STOCK",
        "5, 5, 3, OUT_OF_STOCK", // còn trong kho nhưng đã giữ hết cho đơn
        "1, 0, 3, LOW_STOCK",
        "3, 0, 3, LOW_STOCK", // đúng ngưỡng vẫn là sắp hết (≤)
        "4, 0, 3, IN_STOCK",
        "10, 7, 3, LOW_STOCK", // tính theo available, không theo onHand
        "1, 0, 0, IN_STOCK" // ngưỡng 0: không SKU nào sắp hết
    })
    void trang_thai_theo_so_con_ban_duoc(int onHand, int reserved, int threshold, StockStatus expected) {
        assertThat(StockStatus.of(new StockLevel(onHand, reserved), threshold)).isEqualTo(expected);
    }

    @ParameterizedTest
    @CsvSource({"-1"})
    void nguong_am_la_loi_lap_trinh(int threshold) {
        assertThatThrownBy(() -> StockStatus.of(StockLevel.EMPTY, threshold))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
