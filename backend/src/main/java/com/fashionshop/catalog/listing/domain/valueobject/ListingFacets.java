package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/** Facet đã sẵn để trả khách (SRS-CAT-11 {@code facets}): đúng thứ tự hiển thị, có nhãn, đã áp luật UNISEX. */
public record ListingFacets(
        List<Value> size,
        List<Value> color,
        List<Value> gender,
        List<Value> subcategory,
        @Nullable PriceRange price) implements ValueObject {

    /** @param label nhãn hiển thị; null khi chính {@code value} là nhãn (size) hoặc frontend tự dịch (gender) */
    public record Value(String value, @Nullable String label, long count) implements ValueObject {

        public Value {
            Objects.requireNonNull(value, "value");
        }
    }

    public ListingFacets {
        size = List.copyOf(size);
        color = List.copyOf(color);
        gender = List.copyOf(gender);
        subcategory = List.copyOf(subcategory);
    }
}
