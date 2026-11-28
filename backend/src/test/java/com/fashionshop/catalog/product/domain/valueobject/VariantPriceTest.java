package com.fashionshop.catalog.product.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.error.DomainException.FieldError;
import com.fashionshop.common.domain.error.ErrorCode;
import com.fashionshop.common.domain.valueobject.Money;
import org.junit.jupiter.api.Test;

class VariantPriceTest {

    @Test
    void US30_AC2_gia_so_sanh_bang_gia_ban_bao_loi_truong_compareAtPrice() {
        assertThatThrownBy(() -> new VariantPrice(Money.of(199_000), Money.of(199_000)))
                .isInstanceOfSatisfying(InvalidProductDataException.class, e -> {
                    assertThat(e.code()).isEqualTo(ErrorCode.VALIDATION_FAILED);
                    assertThat(e.fieldErrors())
                            .containsExactly(new FieldError("compareAtPrice", ErrorCode.VALIDATION_FAILED));
                });
    }

    @Test
    void US30_AC2_gia_so_sanh_nho_hon_gia_ban_bao_loi() {
        assertThatThrownBy(() -> new VariantPrice(Money.of(199_000), Money.of(150_000)))
                .isInstanceOf(InvalidProductDataException.class);
    }

    @Test
    void tu_choi_gia_ban_bang_0() {
        assertThatThrownBy(() -> new VariantPrice(Money.of(0), null)).isInstanceOf(InvalidProductDataException.class);
    }

    @Test
    void dung_tu_so_nguoi_dung_gui() {
        assertThat(VariantPrice.of(199_000, 250_000L))
                .isEqualTo(new VariantPrice(Money.of(199_000), Money.of(250_000)));
        assertThat(VariantPrice.of(199_000, null)).isEqualTo(new VariantPrice(Money.of(199_000), null));
    }

    @Test
    void gia_am_bao_loi_dung_truong_thay_vi_illegal_argument() {
        assertThatThrownBy(() -> VariantPrice.of(-1, null))
                .isInstanceOfSatisfying(
                        InvalidProductDataException.class,
                        e -> assertThat(e.fieldErrors())
                                .extracting(FieldError::field)
                                .containsExactly("price"));
        assertThatThrownBy(() -> VariantPrice.of(199_000, -1L))
                .isInstanceOfSatisfying(
                        InvalidProductDataException.class,
                        e -> assertThat(e.fieldErrors())
                                .extracting(FieldError::field)
                                .containsExactly("compareAtPrice"));
    }

    @Test
    void US06_AC2_phan_tram_giam_lam_tron_xuong() {
        // (250.000 − 199.000) × 100 / 250.000 = 20,4 → 20
        assertThat(new VariantPrice(Money.of(199_000), Money.of(250_000)).discountPercent())
                .isEqualTo(20);
        // 2/3 = 66,67% → 66, không làm tròn lên 67
        assertThat(new VariantPrice(Money.of(1), Money.of(3)).discountPercent()).isEqualTo(66);
    }

    @Test
    void khong_co_gia_so_sanh_thi_giam_0_phan_tram() {
        assertThat(new VariantPrice(Money.of(199_000), null).discountPercent()).isZero();
    }
}
