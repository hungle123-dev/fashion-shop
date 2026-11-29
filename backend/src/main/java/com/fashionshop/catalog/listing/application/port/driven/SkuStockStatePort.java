package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.SkuStockState;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.time.Instant;
import java.util.List;

/** Bảng {@code catalog.sku_stock_state}: trạng thái còn hàng mới nhất của từng SKU (SRS-CAT-10). */
public interface SkuStockStatePort {

    /**
     * Ghi trạng thái nếu SKU chưa có dòng, hoặc {@code stockVersion} lớn hơn bản đang lưu. Kiểm và ghi trong một câu
     * ({@code ON CONFLICT … WHERE}), nên hai sự kiện của cùng SKU chạy song song không ghi đè sai thứ tự.
     *
     * @return {@code false} khi bỏ qua vì là sự kiện cũ hoặc gửi lại
     */
    boolean saveIfNewer(SkuStockState state, Instant now);

    /** Nhãn size còn hàng của biến thể, không theo thứ tự nào. */
    List<String> inStockSizes(VariantId variantId);
}
