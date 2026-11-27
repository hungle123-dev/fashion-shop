package com.fashionshop.catalog.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Dựng cây danh mục hiển thị từ danh sách phẳng. Danh mục ẩn bị bỏ cùng toàn bộ con cháu (SRS-CAT-07, US-01 #3).
 * Anh em sắp theo sort_order, rồi theo tên để thứ tự ổn định.
 */
public final class CategoryTree {
    /** Một danh mục ở dạng phẳng, như đọc từ kho lưu trữ. */
    public record Entry(UUID id, @Nullable UUID parentId, String name, String path, int sortOrder, boolean visible) {}

    /** Một nút của cây kết quả. Thứ tự đã thể hiện qua vị trí trong danh sách; mọi nút đều đang hiển thị. */
    public record Node(UUID id, String name, String path, List<Node> children) {}

    private static final Comparator<Entry> SIBLING_COMPARATOR =
            Comparator.comparingInt(Entry::sortOrder).thenComparing(Entry::name);

    private CategoryTree() {}

    /**
     * Xây dựng cây danh mục từ danh sách phẳng.
     *
     * @param entries danh sách phẳng, có thể không sắp xếp
     * @return danh sách các nút gốc (không có cha)
     */
    public static List<Node> build(List<Entry> entries) {
        List<Entry> roots = new ArrayList<>();
        Map<UUID, List<Entry>> childrenByParent = new HashMap<>();

        for (Entry entry : entries) {
            UUID parentId = entry.parentId();
            if (parentId == null) {
                roots.add(entry);
            } else {
                childrenByParent
                        .computeIfAbsent(parentId, k -> new ArrayList<>())
                        .add(entry);
            }
        }
        return toNodes(roots, childrenByParent);
    }

    private static List<Node> toNodes(List<Entry> siblings, Map<UUID, List<Entry>> childrenByParent) {
        return siblings.stream()
                .filter(Entry::visible)
                .sorted(SIBLING_COMPARATOR)
                .map(entry -> new Node(
                        entry.id(),
                        entry.name(),
                        entry.path(),
                        toNodes(childrenByParent.getOrDefault(entry.id(), List.of()), childrenByParent)))
                .toList();
    }
}
