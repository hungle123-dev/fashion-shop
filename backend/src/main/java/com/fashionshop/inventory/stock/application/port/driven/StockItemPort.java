package com.fashionshop.inventory.stock.application.port.driven;

import com.fashionshop.inventory.stock.domain.valueobject.SkuId;
import com.fashionshop.inventory.stock.domain.valueobject.StockSnapshot;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;

/**
 * Đọc và đổi {@code inventory.stock_item}. Không có {@code save(aggregate)}: lưu cả dòng sẽ ghi đè {@code reserved} của
 * lần giữ hàng chạy song song (SRS-INV-11). Mỗi thay đổi là một câu SQL có điều kiện, tăng {@code stock_version}.
 */
public interface StockItemPort {

    /** {@code INSERT … ON CONFLICT DO NOTHING} với tồn 0 (SRS-INV-03). */
    void createIfAbsent(SkuId skuId, String skuCode);

    /** Đọc và khoá dòng tới hết giao dịch ({@code FOR UPDATE}), để tồn "trước" đúng là tồn ngay trước câu cập nhật. */
    Optional<StockSnapshot> lock(SkuId skuId);

    /** {@code on_hand += delta} nếu kết quả vẫn ≥ {@code reserved}; rỗng khi điều kiện không thoả. */
    Optional<StockSnapshot> addOnHand(SkuId skuId, int delta);

    /** {@code on_hand = value} nếu {@code value ≥ reserved}; rỗng khi điều kiện không thoả. */
    Optional<StockSnapshot> setOnHand(SkuId skuId, int value);

    /** Tồn của các SKU đã có dòng; SKU chưa có dòng không có trong kết quả. */
    Map<SkuId, StockSnapshot> find(Collection<SkuId> skuIds);

    boolean anyOnHand();
}
