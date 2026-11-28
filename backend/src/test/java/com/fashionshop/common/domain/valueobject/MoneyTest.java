package com.fashionshop.common.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void tu_choi_khi_so_tien_am() {
        assertThatIllegalArgumentException().isThrownBy(() -> Money.of(-1));
    }

    @Test
    void bang_nhau_theo_gia_tri() {
        assertThat(Money.of(199_000)).isEqualTo(Money.of(199_000));
    }

    @Test
    void so_sanh_lon_hon() {
        assertThat(Money.of(2).isGreaterThan(Money.of(1))).isTrue();
        assertThat(Money.of(1).isGreaterThan(Money.of(1))).isFalse();
    }

    @Test
    void tru_ra_hieu() {
        assertThat(Money.of(250_000).minus(Money.of(199_000))).isEqualTo(Money.of(51_000));
    }

    @Test
    void tu_choi_khi_hieu_am() {
        assertThatIllegalArgumentException().isThrownBy(() -> Money.of(1).minus(Money.of(2)));
    }
}
