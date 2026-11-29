package com.fashionshop.catalog.product.application.port.driving;

import com.fashionshop.catalog.product.application.dto.ProductListingView;
import java.util.List;

/** Truy vấn sản phẩm (SRS-CODE-14). Các truy vấn cho màn quản trị thêm ở lát quản trị sản phẩm. */
public interface ProductQueryUseCase {

    /** Đã có sản phẩm nào chưa, kể cả nháp. Dữ liệu mẫu dùng để không nạp lại khi khởi động lần sau. */
    boolean hasAnyProduct();

    /**
     * Mọi sản phẩm, mọi trạng thái, để context {@code listing} dựng lại toàn bộ bảng đọc (SRS-CAT-10). Không theo thứ tự
     * nào. Cập nhật từng sản phẩm (khi có {@code ProductChanged}) sẽ thêm truy vấn theo id.
     */
    List<ProductListingView> findAllForListing();
}
