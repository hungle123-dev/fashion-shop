package com.fashionshop.inventory.stock.infrastructure.restapi;

import com.fashionshop.inventory.stock.application.port.driving.StockQueryUseCase;
import com.fashionshop.inventory.stock.infrastructure.restapi.uidto.StockStatusRequest;
import com.fashionshop.inventory.stock.infrastructure.restapi.uidto.response.StockStatusResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Tình trạng còn hàng cho trang sản phẩm (SRS-INV-05). {@code no-store}: tồn đổi theo từng đơn, trình duyệt hay proxy
 * giữ bản cũ thì khách chọn size đã hết (SAD 7.3).
 */
@RestController
@RequestMapping("/api/v1/stock")
class StockController {

    private final StockQueryUseCase stockQuery;

    StockController(StockQueryUseCase stockQuery) {
        this.stockQuery = stockQuery;
    }

    @GetMapping
    ResponseEntity<StockStatusResponse> stock(@Valid @ModelAttribute StockStatusRequest request) {
        List<UUID> skuIds = request.distinctSkuIds();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(StockStatusResponse.from(skuIds, stockQuery.statusOf(skuIds)));
    }
}
