package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;

/** Id của bảng size mà sản phẩm gắn (aggregate SizeChart cùng context, làm ở lát dùng tới). */
public record SizeChartId(UUID value) implements ValueObject {

    public SizeChartId {
        Objects.requireNonNull(value, "value");
    }
}
