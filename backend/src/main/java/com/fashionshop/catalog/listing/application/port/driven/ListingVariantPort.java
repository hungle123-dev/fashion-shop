package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.ListingSizes;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Ghi bảng đọc {@code catalog.listing_variant}. Truy vấn danh sách cho khách ở {@code ListingReadPort}. */
public interface ListingVariantPort {

    /**
     * Khoá bảng tới hết giao dịch rồi đọc size còn hàng của mọi biến thể từ {@code catalog.sku_stock_state} (SRS-CAT-10).
     * Khoá để hai lệnh dựng lại, hoặc lệnh dựng lại và một lần áp tồn kho, không chen vào giữa lúc đọc và lúc ghi.
     * Khách vẫn đọc bảng được trong lúc khoá.
     *
     * <p>Đọc từ bảng trạng thái, không từ {@code in_stock_sizes} đang có: sự kiện tồn kho có thể tới trước khi bảng đọc
     * có dòng của biến thể (lúc khởi động), khi đó trạng thái chỉ nằm trong {@code sku_stock_state}.
     */
    Map<VariantId, List<String>> lockAndFindInStockSizes();

    /** Xoá mọi dòng rồi ghi các dòng mới, trong giao dịch đang chạy. */
    void replaceAll(List<ListingVariant> rows);

    /**
     * Khoá chung bảng ({@code ROW EXCLUSIVE}) tới hết giao dịch, trước khi áp tồn kho: lệnh dựng lại (khoá
     * {@code EXCLUSIVE}) phải chờ lần áp này commit rồi mới đọc {@code sku_stock_state}, và ngược lại. Nhiều lần áp tồn
     * kho chạy song song không chặn nhau.
     */
    void lockForStockUpdate();

    /**
     * Đọc và khoá dòng ({@code FOR UPDATE}) tới hết giao dịch; rỗng khi biến thể không lên danh sách (nháp, ẩn, chưa có
     * ảnh). Khoá <b>trước</b> khi đọc {@code sku_stock_state}: hai SKU của cùng biến thể (M, L) đổi trạng thái cùng lúc
     * thì lần sau phải chờ lần trước commit, rồi đọc thấy cả trạng thái của lần trước. Không khoá thì lần sau ghi đè
     * {@code in_stock_sizes} bằng giá trị thiếu size của lần trước.
     */
    Optional<ListingSizes> findSizes(VariantId variantId);

    void updateInStockSizes(VariantId variantId, List<String> inStockSizes);
}
