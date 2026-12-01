package com.fashionshop.catalog.listing.application.port.driving;

import com.fashionshop.catalog.listing.application.dto.VariantDetailView;

/** Trang chi tiết biến thể cho khách (SRS-CAT-13, US-06 – 08). */
public interface VariantQueryUseCase {

    /**
     * @param rawCode mã lấy từ URL, không phân biệt hoa thường (SRS-CAT-06)
     * @throws com.fashionshop.catalog.listing.domain.exception.ListingVariantNotFoundException mã sai định dạng, không
     *     có, sản phẩm nháp, hoặc biến thể chưa có ảnh (SRS-CAT-02)
     */
    VariantDetailView detail(String rawCode);
}
