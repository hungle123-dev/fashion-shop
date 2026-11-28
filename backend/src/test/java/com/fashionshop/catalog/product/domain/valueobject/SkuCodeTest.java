package com.fashionshop.catalog.product.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import org.junit.jupiter.api.Test;

class SkuCodeTest {

    private static final VariantCode CODE = new VariantCode("x7km2p");

    @Test
    void ghep_ma_bien_the_viet_hoa_voi_size() {
        assertThat(SkuCode.of(CODE, new SizeLabel("M"))).isEqualTo(new SkuCode("X7KM2P-M"));
    }

    @Test
    void ky_tu_ngoai_chu_so_trong_size_thanh_gach() {
        assertThat(SkuCode.of(CODE, new SizeLabel("42.5"))).isEqualTo(new SkuCode("X7KM2P-42-5"));
        assertThat(SkuCode.of(CODE, new SizeLabel("xl"))).isEqualTo(new SkuCode("X7KM2P-XL"));
        assertThat(SkuCode.of(CODE, new SizeLabel("(S)"))).isEqualTo(new SkuCode("X7KM2P-S"));
    }

    @Test
    void tu_choi_size_khong_co_chu_hay_so() {
        assertThatThrownBy(() -> SkuCode.of(CODE, new SizeLabel("--"))).isInstanceOf(InvalidProductDataException.class);
    }
}
