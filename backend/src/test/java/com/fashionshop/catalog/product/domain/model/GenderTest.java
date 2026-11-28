package com.fashionshop.catalog.product.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.error.DomainException.FieldError;
import org.junit.jupiter.api.Test;

class GenderTest {

    @Test
    void doc_khong_phan_biet_hoa_thuong() {
        assertThat(Gender.parse("men")).isEqualTo(Gender.MEN);
    }

    @Test
    void gia_tri_la_bao_loi_truong_gender() {
        assertThatThrownBy(() -> Gender.parse("adult"))
                .isInstanceOfSatisfying(
                        InvalidProductDataException.class,
                        e -> assertThat(e.fieldErrors())
                                .extracting(FieldError::field)
                                .containsExactly("gender"));
    }
}
