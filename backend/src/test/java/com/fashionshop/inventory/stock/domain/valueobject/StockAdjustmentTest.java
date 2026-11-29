package com.fashionshop.inventory.stock.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;
import com.fashionshop.inventory.stock.domain.exception.InvalidStockAdjustmentException;
import com.fashionshop.inventory.stock.domain.model.AdjustmentMode;
import com.fashionshop.inventory.stock.domain.model.MovementType;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import org.junit.jupiter.api.Test;

class StockAdjustmentTest {

    @Test
    void nhap_hang_ghi_receive_con_lai_ghi_adjust() {
        assertThat(new StockAdjustment(AdjustmentMode.DELTA, 5, ReasonCode.PURCHASE, null).movementType())
                .isEqualTo(MovementType.RECEIVE);
        assertThat(new StockAdjustment(AdjustmentMode.DELTA, -2, ReasonCode.DAMAGED, null).movementType())
                .isEqualTo(MovementType.ADJUST);
        assertThat(new StockAdjustment(AdjustmentMode.SET, 0, ReasonCode.STOCKTAKE, null).movementType())
                .isEqualTo(MovementType.ADJUST);
    }

    @Test
    void delta_bang_0_va_set_am_la_loi() {
        assertInvalid(() -> new StockAdjustment(AdjustmentMode.DELTA, 0, ReasonCode.STOCKTAKE, null), "quantity");
        assertInvalid(() -> new StockAdjustment(AdjustmentMode.SET, -1, ReasonCode.STOCKTAKE, null), "quantity");
    }

    @Test
    void nhap_hang_chi_di_voi_delta_duong() {
        assertInvalid(() -> new StockAdjustment(AdjustmentMode.DELTA, -1, ReasonCode.PURCHASE, null), "reasonCode");
        assertInvalid(() -> new StockAdjustment(AdjustmentMode.SET, 10, ReasonCode.PURCHASE, null), "reasonCode");
    }

    @Test
    void ly_do_khac_bat_buoc_ghi_chu_khoang_trang_khong_tinh() {
        assertInvalid(() -> new StockAdjustment(AdjustmentMode.DELTA, 1, ReasonCode.OTHER, "   "), "note");

        StockAdjustment adjustment = new StockAdjustment(AdjustmentMode.DELTA, 1, ReasonCode.OTHER, "  Tặng khách ");
        assertThat(adjustment.note()).isEqualTo("Tặng khách");
    }

    @Test
    void ghi_chu_toi_da_500_ky_tu() {
        String note = "a".repeat(StockAdjustment.MAX_NOTE_LENGTH + 1);

        assertInvalid(() -> new StockAdjustment(AdjustmentMode.DELTA, 1, ReasonCode.LOST, note), "note");
    }

    @Test
    void chuoi_mode_va_ly_do_la_bao_loi_dung_truong() {
        assertInvalid(() -> AdjustmentMode.parse("ADD"), "mode");
        assertInvalid(() -> ReasonCode.parse("GIFT"), "reasonCode");
        assertThat(AdjustmentMode.parse(" delta ")).isEqualTo(AdjustmentMode.DELTA);
    }

    private static void assertInvalid(Runnable action, String field) {
        assertThatThrownBy(action::run)
                .isInstanceOf(InvalidStockAdjustmentException.class)
                .satisfies(error -> assertThat(((DomainException) error).fieldErrors())
                        .containsExactly(new DomainException.FieldError(field, ErrorCode.VALIDATION_FAILED)));
    }
}
