package com.fashionshop.catalog.product.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.product.domain.model.ColorFamily;
import org.junit.jupiter.api.Test;

class VariantPathTest {

    private static final ProductSlug SLUG = new ProductSlug("ao-thun-chay-bo");
    private static final VariantCode CODE = new VariantCode("x2a2b3");

    @Test
    void US46_AC1_ghep_slug_san_pham_slug_mau_va_ma() {
        assertThat(VariantPath.of(SLUG, color("Đen"), CODE)).isEqualTo(new VariantPath("ao-thun-chay-bo-den-x2a2b3"));
    }

    @Test
    void ten_mau_nhieu_tu_va_ky_tu_dac_biet_thanh_mot_doan_slug() {
        assertThat(VariantPath.of(SLUG, color("Đen / Trắng"), CODE).value())
                .isEqualTo("ao-thun-chay-bo-den-trang-x2a2b3");
    }

    @Test
    void ten_mau_khong_co_chu_so_thi_bo_doan_mau() {
        assertThat(VariantPath.of(SLUG, color("/"), CODE).value()).isEqualTo("ao-thun-chay-bo-x2a2b3");
    }

    private static VariantColor color(String name) {
        return new VariantColor(name, ColorFamily.BLACK, "#111111");
    }
}
