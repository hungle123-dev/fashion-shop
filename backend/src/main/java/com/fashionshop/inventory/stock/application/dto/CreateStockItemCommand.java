package com.fashionshop.inventory.stock.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import java.util.UUID;

/** Tạo dòng tồn bằng 0 cho SKU mới (SRS-INV-03), từ sự kiện {@code SkuCreated} của catalog. */
public record CreateStockItemCommand(UUID skuId, String skuCode) implements Command {}
