package com.fashionshop.catalog.category.application.port.driven;

import com.fashionshop.catalog.category.domain.valueobject.CategoryId;
import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import com.fashionshop.catalog.category.domain.valueobject.CategoryPath;
import java.util.List;
import java.util.Optional;

/**
 * Đọc danh mục cho các truy vấn có luật nghiệp vụ (SRS-CODE-17). Trả dữ liệu phẳng, không lọc, không sắp: lọc và sắp
 * là việc của {@code CategoryTree}.
 */
public interface CategoryReadPort {

    /** Mọi dòng {@code catalog.category}. Cây nhỏ (vài trăm danh mục) nên nạp hết mỗi lần. */
    List<CategoryOutline> findAllOutlines();

    /** Danh mục hiện giữ một path cũ ({@code category_redirect}, SRS-CAT-07). Không kiểm danh mục đó còn hiển thị. */
    Optional<CategoryId> findRedirect(CategoryPath oldPath);
}
