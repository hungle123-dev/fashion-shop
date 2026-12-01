package com.fashionshop.catalog.product.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Random;
import org.junit.jupiter.api.Test;

class VariantCodeTest {

    @Test
    void ma_ngau_nhien_gom_6_ky_tu_trong_bang_chu() {
        Random random = new Random(42);

        for (int i = 0; i < 1_000; i++) {
            assertThat(VariantCode.random(random).value()).matches("[23456789abcdefghjkmnpqrstuvwxyz]{6}");
        }
    }

    @Test
    void cung_seed_thi_cung_ma() {
        assertThat(VariantCode.random(new Random(7))).isEqualTo(VariantCode.random(new Random(7)));
    }

    @Test
    void doc_ma_tu_ben_ngoai_sai_dinh_dang_thi_rong() {
        assertThat(VariantCode.parse("x7km2p")).contains(new VariantCode("x7km2p"));
        assertThat(VariantCode.parse("X7KM2P")).isEmpty();
        assertThat(VariantCode.parse("x7km2")).isEmpty();
        assertThat(VariantCode.parse("x7km2p'--")).isEmpty();
    }

    @Test
    void tu_choi_ky_tu_de_nham_va_chu_hoa() {
        assertThatIllegalArgumentException().isThrownBy(() -> new VariantCode("x7km2o"));
        assertThatIllegalArgumentException().isThrownBy(() -> new VariantCode("x7km21"));
        assertThatIllegalArgumentException().isThrownBy(() -> new VariantCode("X7KM2P"));
        assertThatIllegalArgumentException().isThrownBy(() -> new VariantCode("x7km2"));
    }
}
