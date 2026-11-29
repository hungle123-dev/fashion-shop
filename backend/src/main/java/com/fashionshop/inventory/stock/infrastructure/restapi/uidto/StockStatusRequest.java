package com.fashionshop.inventory.stock.infrastructure.restapi.uidto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.BindParam;

/**
 * Tham số query của {@code GET /api/v1/stock?sku_id=…&sku_id=…} (SRS-INV-05). Thiếu, quá 50 hoặc không phải UUID thì 400
 * {@code VALIDATION_FAILED}: trang sản phẩm gửi đúng danh sách {@code skuId} của catalog, giá trị lạ là lỗi phía gọi.
 */
public record StockStatusRequest(
        @BindParam("sku_id") @NotEmpty @Size(max = StockStatusRequest.MAX_SKUS) @Nullable
        List<@NotNull UUID> skuIds) {

    public static final int MAX_SKUS = 50;

    /** Đã qua {@code @NotEmpty} nên khác null; bỏ id trùng, giữ thứ tự gửi lên. */
    public List<UUID> distinctSkuIds() {
        return skuIds == null ? List.of() : skuIds.stream().distinct().toList();
    }
}
