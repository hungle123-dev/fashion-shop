package com.fashionshop.catalog.listing.domain.model;

/**
 * Cách sắp danh sách (SRS-CAT-11, US-03). Thứ tự phụ của mọi cách: {@code launched_at} giảm dần ("cùng giá thì mới
 * nhất trước", US-03 #2), rồi {@code variant_id} để thứ tự luôn cố định giữa các trang.
 */
public enum ListingSort {
    /** Mặc định (US-03 #1). */
    NEWEST,
    PRICE_ASC,
    PRICE_DESC,
    /** Độ giống với từ khoá giảm dần (SRS-CAT-12 #4). Chỉ có nghĩa khi có từ khoá; mặc định khi có từ khoá. */
    RELEVANCE
}
