package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;

/** Một trang thẻ cùng tổng số dòng khớp bộ lọc (tính trên mọi trang). */
public record ListingPage(List<ListingCard> cards, long totalItems) implements ValueObject {

    public ListingPage {
        cards = List.copyOf(cards);
    }
}
