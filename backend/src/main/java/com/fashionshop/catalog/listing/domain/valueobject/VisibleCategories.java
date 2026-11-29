package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Tập danh mục đang hiển thị, tra theo id. {@code final class} thay vì {@code record} vì giữ chỉ mục nội bộ (ngoại lệ
 * SRS-CODE-11, như {@code CategoryTree}).
 *
 * <p>Dùng để tính {@code category_ids} của bảng đọc: một sản phẩm thuộc {@code nam/ao-thun} cũng phải hiện ở trang
 * {@code nam}, nên mỗi dòng lưu sẵn cả tổ tiên ({@link #lineageOf}). Nhờ vậy lọc theo danh mục chỉ cần {@code @>} trên
 * chỉ mục GIN, không phải đi ngược cây lúc truy vấn (SRS-CAT-09).
 */
public final class VisibleCategories implements ValueObject {

    private final Map<CategoryId, VisibleCategory> byId = new HashMap<>();

    private VisibleCategories(Collection<VisibleCategory> categories) {
        categories.forEach(category -> byId.put(category.id(), category));
    }

    /** Đầu vào phải gồm cả tổ tiên của mỗi danh mục: danh mục hiển thị thì mọi tổ tiên cũng hiển thị. */
    public static VisibleCategories from(Collection<VisibleCategory> categories) {
        return new VisibleCategories(categories);
    }

    public boolean contains(CategoryId id) {
        return byId.containsKey(id);
    }

    /**
     * Từ gốc tới chính nó, ví dụ {@code [Nam, Áo thun]} cho {@code nam/ao-thun}. Rỗng nếu danh mục không hiển thị.
     * Dừng khi gặp id đã đi qua, để dữ liệu hỏng (vòng cha con) không làm treo lệnh dựng lại.
     */
    public List<VisibleCategory> lineageOf(CategoryId id) {
        List<VisibleCategory> lineage = new ArrayList<>();
        Set<CategoryId> seen = new HashSet<>();
        @Nullable VisibleCategory current = byId.get(id);
        while (current != null && seen.add(current.id())) {
            lineage.addFirst(current);
            CategoryId parentId = current.parentId();
            current = parentId == null ? null : byId.get(parentId);
        }
        return List.copyOf(lineage);
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof VisibleCategories categories && byId.equals(categories.byId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(byId);
    }

    @Override
    public String toString() {
        return "VisibleCategories" + byId.values();
    }
}
