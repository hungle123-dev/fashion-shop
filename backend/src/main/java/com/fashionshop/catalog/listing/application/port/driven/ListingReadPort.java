package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCriteria;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingPage;

/** Đọc bảng {@code catalog.listing_variant} cho trang danh sách (SRS-CAT-11). */
public interface ListingReadPort {

    /** Các dòng khớp mọi bộ lọc, theo {@code sort}, bỏ {@code offset} dòng đầu, lấy tối đa {@code limit} dòng. */
    ListingPage findPage(ListingCriteria criteria, ListingSort sort, long offset, int limit);

    /** Số đếm cho từng nhóm facet, mỗi nhóm bỏ bộ lọc của chính nó (xem {@link ListingFacetCounts}). */
    ListingFacetCounts countFacets(ListingCriteria criteria);
}
