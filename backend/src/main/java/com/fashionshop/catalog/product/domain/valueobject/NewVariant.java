package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;

/**
 * Một màu kèm danh sách size khi tạo sản phẩm (SRS-CAT-15). Mã biến thể do service sinh và kiểm trùng trong DB trước
 * (domain không gọi port), rồi truyền vào đây. Thứ tự {@code sizes} là thứ tự hiển thị ({@code sku.size_sort}).
 */
public record NewVariant(VariantCode code, VariantColor color, VariantPrice price, List<SizeLabel> sizes)
        implements ValueObject {

    public NewVariant {
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(color, "color");
        Objects.requireNonNull(price, "price");
        sizes = List.copyOf(sizes);
    }
}
