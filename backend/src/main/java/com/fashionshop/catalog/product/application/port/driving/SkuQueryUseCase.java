package com.fashionshop.catalog.product.application.port.driving;

import com.fashionshop.catalog.product.application.dto.SkuView;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Tra SKU theo id cho module khác (02-catalog mục 6). */
public interface SkuQueryUseCase {

    /** SKU không có thì không có trong kết quả; không ném lỗi, để người gọi tự quyết (bỏ qua, hay 404). */
    Map<UUID, SkuView> skus(Collection<UUID> skuIds);

    /** Id mọi SKU, mọi trạng thái. Chỉ cho dữ liệu mẫu dev của inventory (FS-17), catalog vài nghìn SKU. */
    List<UUID> allSkuIds();
}
