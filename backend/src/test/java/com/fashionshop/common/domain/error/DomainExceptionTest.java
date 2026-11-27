package com.fashionshop.common.domain.error;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class DomainExceptionTest {

    @Test
    void tu_choi_extension_trung_truong_chuan_cua_body_loi() {
        SampleException ex = new SampleException();

        assertThatThrownBy(() -> ex.withExtension("code", "KHAC")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void giu_ma_detail_extension_va_loi_theo_truong() {
        DomainException ex = new SampleException()
                .withExtension("total", 150_000)
                .withFieldError("lines[0].quantity", ErrorCode.INSUFFICIENT_STOCK);

        assertThat(ex.code()).isEqualTo(ErrorCode.INSUFFICIENT_STOCK);
        assertThat(ex.detail()).isEqualTo("Không đủ hàng.").isEqualTo(ex.getMessage());
        assertThat(ex.extensions()).containsEntry("total", 150_000);
        assertThat(ex.fieldErrors())
                .containsExactly(new DomainException.FieldError("lines[0].quantity", ErrorCode.INSUFFICIENT_STOCK));
    }

    static final class SampleException extends DomainException {
        SampleException() {
            super(ErrorCode.INSUFFICIENT_STOCK, "Không đủ hàng.");
        }
    }
}
