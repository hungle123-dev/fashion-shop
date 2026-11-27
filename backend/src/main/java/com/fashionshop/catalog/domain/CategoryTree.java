package com.fashionshop.catalog.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Dựng cây danh mục hiển thị từ danh sách phẳng. Danh mục ẩn bị bỏ cùng toàn bộ con cháu (SRS-CAT-07, US-01 #3).
 * Anh em sắp theo sort_order, rồi theo tên để thứ tự ổn định.
 */
public final class CategoryTree {

    /** Một nút của cây kết quả. Thứ tự đã thể hiện qua vị trí trong danh sách; mọi nút đều đang hiển thị. */
    public record Node(UUID id, String name, String path, List<Node> children) {}

    private static final Comparator<CategoryOutline> SIBLING_ORDER =
            Comparator.comparingInt(CategoryOutline::sortOrder).thenComparing(CategoryOutline::name);

    private CategoryTree() {}

    /**
     * Xây dựng cây danh mục từ danh sách phẳng.
     *
     * @param outlines danh sách phẳng, thứ tự bất kỳ, có thể gồm cả danh mục ẩn
     * @return các nút gốc đang hiển thị, mỗi nút kèm cây con
     */
    public static List<Node> build(List<CategoryOutline> outlines) {
        List<CategoryOutline> roots = new ArrayList<>();
        Map<UUID, List<CategoryOutline>> childrenByParent = new HashMap<>();
        for (CategoryOutline outline : outlines) {
            UUID parentId = outline.parentId();
            if (parentId == null) {
                roots.add(outline);
            } else {
                childrenByParent
                        .computeIfAbsent(parentId, k -> new ArrayList<>())
                        .add(outline);
            }
        }
        return toNodes(roots, childrenByParent);
    }

    private static List<Node> toNodes(
            List<CategoryOutline> siblings, Map<UUID, List<CategoryOutline>> childrenByParent) {
        return siblings.stream()
                .filter(CategoryOutline::visible)
                .sorted(SIBLING_ORDER)
                .map(outline -> new Node(
                        outline.id(),
                        outline.name(),
                        outline.path(),
                        toNodes(childrenByParent.getOrDefault(outline.id(), List.of()), childrenByParent)))
                .toList();
    }
}
