package com.fashionshop.inventory.stock.application.port.driving;

import com.fashionshop.common.domain.usecase.VoidUseCase;
import com.fashionshop.inventory.stock.application.dto.CreateStockItemCommand;

/** Tạo dòng tồn bằng 0 cho SKU mới; đã có thì không làm gì (SRS-INV-03, idempotent theo SRS-GEN-17). */
public interface CreateStockItemUseCase extends VoidUseCase<CreateStockItemCommand> {}
