package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * Size của một dòng bảng đọc: mọi size theo thứ tự hiển thị và các size đang còn hàng.
 *
 * @param variantCode để dựng tag cache {@code variant:<code>} (02-catalog mục 8)
 */
public record ListingSizes(String variantCode, List<String> sizes, List<String> inStockSizes) implements ValueObject {

    public ListingSizes {
        Objects.requireNonNull(variantCode, "variantCode");
        sizes = List.copyOf(sizes);
        inStockSizes = List.copyOf(inStockSizes);
    }

    /**
     * Size còn hàng theo trạng thái mới, giữ thứ tự hiển thị của biến thể. Size có trong trạng thái mà biến thể không còn
     * bán (đã bỏ) thì không tính, như lúc dựng lại (SRS-CAT-10).
     */
    public List<String> inStockFrom(Collection<String> inStockLabels) {
        return sizes.stream().filter(inStockLabels::contains).toList();
    }
}
