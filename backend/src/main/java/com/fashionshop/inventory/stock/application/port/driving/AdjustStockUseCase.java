package com.fashionshop.inventory.stock.application.port.driving;

import com.fashionshop.common.domain.usecase.UseCase;
import com.fashionshop.inventory.stock.application.dto.AdjustStockCommand;
import com.fashionshop.inventory.stock.application.dto.StockAdjustmentView;

/**
 * Điều chỉnh tồn của một SKU (SRS-INV-07, US-33). API quản trị gắn lên ở FS-49; hiện dữ liệu mẫu dev dùng để nhập hàng.
 *
 * @throws com.fashionshop.inventory.stock.domain.exception.StockSkuNotFoundException SKU không có trong catalog
 * @throws com.fashionshop.inventory.stock.domain.exception.StockBelowReservedException tồn mới nhỏ hơn số đang giữ
 * @throws com.fashionshop.inventory.stock.domain.exception.InvalidStockAdjustmentException lệnh sai luật
 */
public interface AdjustStockUseCase extends UseCase<AdjustStockCommand, StockAdjustmentView> {}
