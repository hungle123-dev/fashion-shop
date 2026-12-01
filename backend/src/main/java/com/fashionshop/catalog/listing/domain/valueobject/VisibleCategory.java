package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Một danh mục khách đang thấy (nó và mọi tổ tiên đều hiển thị, SRS-CAT-07). Listing không tự xét {@code visible}:
 * luật đó thuộc context category, listing chỉ nhận kết quả.
 *
 * @param parentId null với danh mục gốc
 * @param path path trần ({@code nam/ao-thun}) cho link breadcrumb của trang sản phẩm (SRS-CAT-13)
 */
public record VisibleCategory(CategoryId id, @Nullable CategoryId parentId, String name, String path)
        implements ValueObject {

    public VisibleCategory {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(path, "path");
    }
}
