package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.util.List;
import java.util.Map;

/** Ghi bảng đọc {@code catalog.listing_variant}. Truy vấn danh sách cho khách thêm ở FS-15. */
public interface ListingVariantPort {

    /**
     * Khoá bảng tới hết giao dịch rồi đọc {@code in_stock_sizes} của mọi dòng. Khoá để hai lệnh dựng lại, hoặc lệnh dựng
     * lại và một lần cập nhật tồn kho (FS-17), không chen vào giữa lúc đọc và lúc ghi. Khách vẫn đọc bảng được trong
     * lúc khoá.
     */
    Map<VariantId, List<String>> lockAndFindInStockSizes();

    /** Xoá mọi dòng rồi ghi các dòng mới, trong giao dịch đang chạy. */
    void replaceAll(List<ListingVariant> rows);
}
