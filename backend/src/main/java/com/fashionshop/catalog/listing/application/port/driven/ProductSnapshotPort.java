package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.ProductSnapshot;
import java.util.List;

/** Dữ liệu sản phẩm listing cần, lấy từ context product (SRS-CODE-37). */
public interface ProductSnapshotPort {

    /** Mọi sản phẩm, mọi trạng thái; {@code ListingPolicy} tự lọc biến thể hiển thị. */
    List<ProductSnapshot> findAll();
}
