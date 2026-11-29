package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import java.util.Optional;

/** Danh mục khách đang thấy theo path, kèm danh mục con trực tiếp; lấy từ context category (SRS-CODE-37). */
public interface CategoryScopePort {

    /** Rỗng khi path sai định dạng, không có, hoặc danh mục (hay tổ tiên) đang ẩn. */
    Optional<CategoryScope> findVisible(String path);
}
