package com.fashionshop.catalog.product.application.port.driving;

import com.fashionshop.catalog.product.application.dto.ProductDetailView;
import com.fashionshop.catalog.product.application.dto.ProductListingView;
import java.util.List;
import java.util.Optional;

/** Truy vấn sản phẩm (SRS-CODE-14). Các truy vấn cho màn quản trị thêm ở lát quản trị sản phẩm. */
public interface ProductQueryUseCase {

    /** Đã có sản phẩm nào chưa, kể cả nháp. Dữ liệu mẫu dùng để không nạp lại khi khởi động lần sau. */
    boolean hasAnyProduct();

    /**
     * Mọi sản phẩm, mọi trạng thái, để context {@code listing} dựng lại toàn bộ bảng đọc (SRS-CAT-10). Không theo thứ tự
     * nào. Cập nhật từng sản phẩm (khi có {@code ProductChanged}) sẽ thêm truy vấn theo id.
     */
    List<ProductListingView> findAllForListing();

    /**
     * Sản phẩm chứa biến thể có mã này, mọi trạng thái, cho trang chi tiết biến thể (SRS-CAT-13). Mã phải đã chuẩn hoá
     * chữ thường; sai định dạng hay không có thì rỗng, không ném lỗi.
     */
    Optional<ProductDetailView> findByVariantCode(String variantCode);
}
