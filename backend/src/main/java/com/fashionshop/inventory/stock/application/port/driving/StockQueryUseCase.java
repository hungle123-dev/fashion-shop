package com.fashionshop.inventory.stock.application.port.driving;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

/** Đọc tồn kho (03-inventory mục 3, 5). {@code availableOf} cho giỏ hàng thêm ở FS-21. */
public interface StockQueryUseCase {

    /**
     * Trạng thái hiển thị theo SRS-INV-04: {@code OUT_OF_STOCK}, {@code LOW_STOCK}, {@code IN_STOCK}. SKU chưa có dòng
     * tồn kho không có trong kết quả (SRS-INV-05 "SKU không tồn tại bị bỏ qua"); người gọi coi là hết hàng (SRS-INV-02).
     */
    Map<UUID, String> statusOf(Collection<UUID> skuIds);

    /** Đã có SKU nào có hàng chưa. Dữ liệu mẫu dùng để không nhập lại khi khởi động lần sau. */
    boolean hasAnyOnHand();
}
