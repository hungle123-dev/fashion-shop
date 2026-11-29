package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;

/** Giá thấp nhất và cao nhất của các dòng, cho thanh trượt giá (facet {@code price}). */
public record PriceRange(long min, long max) implements ValueObject {

    public PriceRange {
        if (min > max) {
            throw new IllegalArgumentException("min > max");
        }
    }
}
