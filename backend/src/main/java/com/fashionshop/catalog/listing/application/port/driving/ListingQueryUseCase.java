package com.fashionshop.catalog.listing.application.port.driving;

import com.fashionshop.catalog.listing.application.dto.ListingPageView;
import com.fashionshop.catalog.listing.application.dto.ListingQuery;

/** Trang danh sách sản phẩm cho khách (SRS-CAT-11, US-01 – 03, 05). */
public interface ListingQueryUseCase {

    /**
     * Một trang thẻ theo danh mục, bộ lọc, cách sắp, kèm facet. Trang vượt quá số trang thì {@code items} rỗng, vẫn có
     * tổng số và facet để frontend dựng lại phân trang.
     *
     * @throws com.fashionshop.catalog.listing.domain.exception.ListingCategoryNotFoundException danh mục sai định dạng,
     *     không có, hoặc đang ẩn
     */
    ListingPageView listings(ListingQuery query);
}
