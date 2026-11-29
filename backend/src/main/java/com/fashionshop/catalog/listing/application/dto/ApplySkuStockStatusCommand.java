package com.fashionshop.catalog.listing.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import java.util.UUID;

/**
 * Trạng thái còn hàng mới của một SKU, do inventory chuyển tiếp từ {@code StockStatusChanged} (SRS-CAT-10,
 * SRS-DEC-11). Dữ liệu thô: listing không import kiểu của inventory.
 *
 * @param eventId id sự kiện gốc, để log khi bỏ qua
 * @param stockVersion version của inventory; chỉ áp khi lớn hơn bản đang lưu
 */
public record ApplySkuStockStatusCommand(UUID eventId, UUID skuId, boolean inStock, long stockVersion)
        implements Command {}
