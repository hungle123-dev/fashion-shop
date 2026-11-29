package com.fashionshop.inventory.stock.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class StockLevelTest {

    @Test
    void available_la_on_hand_tru_reserved() {
        StockLevel level = new StockLevel(10, 4);

        assertThat(level.available()).isEqualTo(6);
        assertThat(level.inStock()).isTrue();
        assertThat(new StockLevel(4, 4).inStock()).isFalse();
    }

    @ParameterizedTest(name = "onHand={0}, reserved={1}")
    @CsvSource({"0, -1", "3, 4", "-1, 0"})
    void bat_bien_giong_rang_buoc_cua_bang(int onHand, int reserved) {
        assertThatThrownBy(() -> new StockLevel(onHand, reserved)).isInstanceOf(IllegalArgumentException.class);
    }
}
