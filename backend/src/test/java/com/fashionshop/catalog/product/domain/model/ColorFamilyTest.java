package com.fashionshop.catalog.product.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.error.DomainException.FieldError;
import org.junit.jupiter.api.Test;

class ColorFamilyTest {

    @Test
    void doc_khong_phan_biet_hoa_thuong_va_bo_khoang_trang() {
        assertThat(ColorFamily.parse(" navy ")).isEqualTo(ColorFamily.NAVY);
    }

    @Test
    void ngoai_14_nhom_bao_loi_truong_colorFamily() {
        assertThatThrownBy(() -> ColorFamily.parse("TEAL"))
                .isInstanceOfSatisfying(
                        InvalidProductDataException.class,
                        e -> assertThat(e.fieldErrors())
                                .extracting(FieldError::field)
                                .containsExactly("colorFamily"));
    }
}
