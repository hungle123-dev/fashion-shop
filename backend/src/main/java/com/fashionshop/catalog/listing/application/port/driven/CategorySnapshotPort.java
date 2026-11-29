package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategory;
import java.util.List;

/** Danh mục listing cần, lấy từ context category (SRS-CODE-37). */
public interface CategorySnapshotPort {

    /** Mọi danh mục khách đang thấy, kèm cha; danh mục ẩn và cả nhánh dưới nó không có (SRS-CAT-07). */
    List<VisibleCategory> findVisible();
}
