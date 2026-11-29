package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id danh mục theo cách listing tham chiếu, không import id của context khác (SRS 12 mục 3.1, "Id của context khác"). */
public record CategoryId(UUID value) implements ValueObject {

    public CategoryId {
        Objects.requireNonNull(value, "value");
    }
}
