package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;

/** Nhãn size hiển thị cho khách: {@code S}, {@code XL}, {@code 42.5} (cột {@code sku.size_label}, 1 – 20 ký tự). */
public record SizeLabel(String value) implements ValueObject {

    static final int MAX_LENGTH = 20;

    public SizeLabel {
        value = TextRules.required(value, "sizes", MAX_LENGTH);
    }
}
