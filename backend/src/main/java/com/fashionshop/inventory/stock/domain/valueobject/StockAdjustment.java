package com.fashionshop.inventory.stock.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import com.fashionshop.inventory.stock.domain.exception.InvalidStockAdjustmentException;
import com.fashionshop.inventory.stock.domain.model.AdjustmentMode;
import com.fashionshop.inventory.stock.domain.model.MovementType;
import com.fashionshop.inventory.stock.domain.model.ReasonCode;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Một lệnh điều chỉnh tồn đã qua luật nghiệp vụ (SRS-INV-07, US-33). Chỉ mô tả ý định; tồn sau điều chỉnh do câu SQL
 * có điều kiện quyết định (ADR-004), vì chỉ database biết {@code reserved} tại đúng lúc ghi.
 *
 * @param quantity {@code DELTA}: lượng cộng (dương) hoặc trừ (âm), khác 0. {@code SET}: {@code on_hand} mới, ≥ 0
 * @param note đã bỏ khoảng trắng đầu cuối; null khi không có
 */
public record StockAdjustment(
        AdjustmentMode mode,
        int quantity,
        ReasonCode reason,
        @Nullable String note) implements ValueObject {

    public static final int MAX_NOTE_LENGTH = 500;

    public StockAdjustment {
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(reason, "reason");
        if (mode == AdjustmentMode.DELTA && quantity == 0) {
            throw new InvalidStockAdjustmentException("quantity", "Số lượng điều chỉnh phải khác 0");
        }
        if (mode == AdjustmentMode.SET && quantity < 0) {
            throw new InvalidStockAdjustmentException("quantity", "Tồn kho mới không được âm");
        }
        if (reason == ReasonCode.PURCHASE && (mode != AdjustmentMode.DELTA || quantity < 0)) {
            throw new InvalidStockAdjustmentException("reasonCode", "Nhập hàng chỉ dùng để cộng thêm tồn kho");
        }
        note = note == null || note.isBlank() ? null : note.strip();
        if (note != null && note.length() > MAX_NOTE_LENGTH) {
            throw new InvalidStockAdjustmentException("note", "Ghi chú tối đa " + MAX_NOTE_LENGTH + " ký tự");
        }
        if (reason == ReasonCode.OTHER && note == null) {
            throw new InvalidStockAdjustmentException("note", "Lý do Khác cần ghi chú");
        }
    }

    /** Nhập hàng ghi {@code RECEIVE}, còn lại ghi {@code ADJUST} (SRS-INV-07). */
    public MovementType movementType() {
        return reason == ReasonCode.PURCHASE ? MovementType.RECEIVE : MovementType.ADJUST;
    }
}
