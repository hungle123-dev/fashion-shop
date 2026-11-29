package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Danh mục khách đang xem trên trang danh sách, kèm các danh mục con trực tiếp đang hiển thị theo thứ tự admin đặt.
 * Đủ cho bộ lọc "danh mục con" (US-02 #8) và facet của nó (SRS-CAT-11).
 */
public record CategoryScope(CategoryId id, List<Subcategory> children) implements ValueObject {

    /** @param slug đoạn cuối của path danh mục con, là giá trị tham số {@code subcategory} */
    public record Subcategory(CategoryId id, String slug, String name) implements ValueObject {

        public Subcategory {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(slug, "slug");
            Objects.requireNonNull(name, "name");
        }
    }

    public CategoryScope {
        Objects.requireNonNull(id, "id");
        children = List.copyOf(children);
    }

    /**
     * Id của các danh mục con có slug đã chọn. Slug không phải con trực tiếp thì <b>bỏ qua</b> (quyết định A ở
     * SRS-CAT-11): URL cũ còn slug của danh mục đã đổi tên hay đã ẩn vẫn ra kết quả thay vì báo lỗi.
     */
    public Set<CategoryId> childIdsOf(Collection<String> slugs) {
        Set<CategoryId> ids = new LinkedHashSet<>();
        for (Subcategory child : children) {
            if (slugs.contains(child.slug())) {
                ids.add(child.id());
            }
        }
        return ids;
    }
}
