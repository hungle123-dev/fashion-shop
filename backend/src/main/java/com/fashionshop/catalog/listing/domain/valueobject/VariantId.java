package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id biến thể (màu) theo cách listing tham chiếu, không import id của context khác (SRS 12 mục 3.1, "Id của context khác"). */
public record VariantId(UUID value) implements ValueObject {

    public VariantId {
        Objects.requireNonNull(value, "value");
    }
}
