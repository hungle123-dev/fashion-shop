package com.fashionshop.catalog.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Cây danh mục đang hiển thị. Danh mục ẩn bị bỏ cùng toàn bộ con cháu (SRS-CAT-07, US-01 #3). Anh em sắp theo
 * sort_order, rồi theo tên để thứ tự ổn định.
 *
 * @param roots các nút gốc đang hiển thị, mỗi nút kèm cây con
 */
public record CategoryTree(List<Node> roots) {

    /** Một nút của cây. Thứ tự đã thể hiện qua vị trí trong danh sách; mọi nút đều đang hiển thị. */
    public record Node(UUID id, String name, String path, List<Node> children) {}

    private static final Comparator<CategoryOutline> SIBLING_ORDER =
            Comparator.comparingInt(CategoryOutline::sortOrder).thenComparing(CategoryOutline::name);

    /**
     * Dựng cây từ danh sách phẳng.
     *
     * @param outlines danh sách phẳng, thứ tự bất kỳ, có thể gồm cả danh mục ẩn
     */
    public static CategoryTree from(List<CategoryOutline> outlines) {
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
        return new CategoryTree(toNodes(roots, childrenByParent));
    }

    /**
     * Chuỗi nút từ gốc đến danh mục có path này, dùng làm breadcrumb. Rỗng nếu không có, hoặc danh mục hay một tổ
     * tiên đang ẩn (SRS-CAT-07, US-01 #3): nút ẩn không có trong cây nên tự nhiên không tìm thấy.
     */
    public Optional<List<Node>> trailTo(String path) {
        List<Node> trail = new ArrayList<>();
        List<Node> level = roots;
        String prefix = "";
        for (String slug : path.split("/")) {
            String expected = prefix.isEmpty() ? slug : prefix + "/" + slug;
            Optional<Node> match =
                    level.stream().filter(node -> node.path().equals(expected)).findFirst();
            if (match.isEmpty()) {
                return Optional.empty();
            }
            trail.add(match.get());
            level = match.get().children();
            prefix = expected;
        }
        return Optional.of(List.copyOf(trail));
    }

    /** Nút đang hiển thị có id này, ở bất kỳ cấp nào. */
    public Optional<Node> findById(UUID id) {
        return roots.stream()
                .flatMap(CategoryTree::flatten)
                .filter(node -> node.id().equals(id))
                .findFirst();
    }

    /** Nút này và toàn bộ con cháu. */
    private static Stream<Node> flatten(Node node) {
        return Stream.concat(Stream.of(node), node.children().stream().flatMap(CategoryTree::flatten));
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
