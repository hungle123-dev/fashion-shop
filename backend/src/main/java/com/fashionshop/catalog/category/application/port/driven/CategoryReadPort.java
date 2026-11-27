package com.fashionshop.catalog.category.application.port.driven;

import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import java.util.List;

/**
 * Đọc danh mục cho các truy vấn có luật nghiệp vụ (SRS-CODE-17). Trả dữ liệu phẳng, không lọc, không sắp: lọc và sắp
 * là việc của {@code CategoryTree}. Lát C2 thêm {@code findRedirect}.
 */
public interface CategoryReadPort {

    /** Mọi dòng {@code catalog.category}. Cây nhỏ (vài trăm danh mục) nên nạp hết mỗi lần. */
    List<CategoryOutline> findAllOutlines();
}
