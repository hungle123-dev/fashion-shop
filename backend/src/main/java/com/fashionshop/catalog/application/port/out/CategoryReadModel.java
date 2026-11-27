package com.fashionshop.catalog.application.port.out;

import com.fashionshop.catalog.domain.CategoryOutline;
import com.fashionshop.catalog.domain.CategoryTree;
import java.util.List;

/** Đọc danh mục cho các màn hiển thị, không nạp aggregate (SRS-CODE-17). */
public interface CategoryReadModel {

    /** Mọi danh mục, kể cả đang ẩn. Lọc và dựng cây là việc của {@link CategoryTree}. */
    List<CategoryOutline> findAllOutlines();
}
