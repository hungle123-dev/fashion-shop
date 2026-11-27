package com.fashionshop.catalog.category.application.port.driving;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import java.util.List;

/** Truy vấn danh mục cho khách (SRS-CODE-14). */
public interface CategoryQueryUseCase {

    /** Cây danh mục đang hiển thị, các nút gốc kèm con cháu (US-01 #1, #3). */
    List<CategoryNodeView> tree();

    /**
     * Giải path của trang danh mục (SRS-CAT-07). Nhận path thô từ URL.
     *
     * @throws com.fashionshop.catalog.category.domain.exception.CategoryNotFoundException path sai định dạng, không có,
     *     đang ẩn, hoặc chuyển hướng tới danh mục đang ẩn
     */
    CategoryResolutionView resolve(String path);
}
