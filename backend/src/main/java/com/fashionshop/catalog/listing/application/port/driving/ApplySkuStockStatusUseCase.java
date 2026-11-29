package com.fashionshop.catalog.listing.application.port.driving;

import com.fashionshop.catalog.listing.application.dto.ApplySkuStockStatusCommand;
import com.fashionshop.common.domain.usecase.VoidUseCase;

/**
 * Áp trạng thái còn hàng của một SKU vào bảng đọc (SRS-CAT-10). Inventory gọi từ listener chuyển tiếp, sau commit, có
 * gửi lại. Idempotent: sự kiện cũ hoặc gửi lại (version không lớn hơn bản đang lưu) không đổi gì (SRS-GEN-17).
 */
public interface ApplySkuStockStatusUseCase extends VoidUseCase<ApplySkuStockStatusCommand> {}
