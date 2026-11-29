package com.fashionshop.catalog.category.application.port.driving;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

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

    /**
     * Id của danh mục đang giữ đúng path này, <b>kể cả danh mục ẩn</b> và không theo bảng chuyển hướng. Cho phía quản
     * trị và dữ liệu mẫu (gắn sản phẩm vào danh mục ẩn là hợp lệ); trang khách dùng {@link #resolve}.
     */
    Optional<UUID> findIdByPath(String path);

    /**
     * Danh mục khách đang thấy ở đúng path này, kèm một tầng danh mục con đang hiển thị ({@code children} của từng con
     * rỗng). Không theo bảng chuyển hướng: bên gọi đã có path chuẩn từ {@link #resolve}. Rỗng khi path sai định dạng,
     * không có, hoặc danh mục (hay tổ tiên) đang ẩn. Trả {@code Optional} thay vì ném lỗi để context khác không phải
     * bắt exception của category (ARCH-18); API danh sách sản phẩm (SRS-CAT-11) dùng.
     */
    Optional<CategoryNodeView> findVisibleByPath(String path);
}
