package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Một danh mục khách đang thấy (nó và mọi tổ tiên đều hiển thị, SRS-CAT-07). Listing không tự xét {@code visible}:
 * luật đó thuộc context category, listing chỉ nhận kết quả.
 *
 * @param parentId null với danh mục gốc
 */
public record VisibleCategory(CategoryId id, @Nullable CategoryId parentId, String name) implements ValueObject {

    public VisibleCategory {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
    }
}
