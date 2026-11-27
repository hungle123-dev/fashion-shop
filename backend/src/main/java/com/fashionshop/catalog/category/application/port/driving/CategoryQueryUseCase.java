package com.fashionshop.catalog.category.application.port.driving;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import java.util.List;

/** Truy vấn danh mục cho khách (SRS-CODE-14). Lát C2 thêm {@code resolve(String path)}. */
public interface CategoryQueryUseCase {

    /** Cây danh mục đang hiển thị, các nút gốc kèm con cháu (US-01 #1, #3). */
    List<CategoryNodeView> tree();
}
