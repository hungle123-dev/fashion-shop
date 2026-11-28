package com.fashionshop.catalog.product.application.port.driving;

/** Truy vấn sản phẩm (SRS-CODE-14). Các truy vấn cho màn quản trị thêm ở lát quản trị sản phẩm. */
public interface ProductQueryUseCase {

    /** Đã có sản phẩm nào chưa, kể cả nháp. Dữ liệu mẫu dùng để không nạp lại khi khởi động lần sau. */
    boolean hasAnyProduct();
}
