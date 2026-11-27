package com.fashionshop.catalog.category.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * Cây danh mục mà khách thấy (US-01 #1, #3). Luật hiển thị nằm ở đây chứ không ở SQL, vì adapter không chứa luật
 * nghiệp vụ (SRS-CODE-17, ngoại lệ "đọc có luật nghiệp vụ").
 *
 * <p>{@code final class} thay vì {@code record} vì giữ chỉ mục nội bộ theo id và path, là ngoại lệ đã ghi ở
 * SRS-CODE-11. Chỉ mục dựng từ các nút đã vào cây, nên mọi truy vấn tự bỏ qua danh mục ẩn và cả nhánh dưới nó.
 */
public final class CategoryTree implements ValueObject {

    private static final Locale VIETNAMESE = Locale.of("vi");

    private final List<CategoryNode> roots;
    private final Map<CategoryId, CategoryNode> nodesById = new HashMap<>();
    private final Map<CategoryPath, CategoryNode> nodesByPath = new HashMap<>();

    private CategoryTree(List<CategoryNode> roots) {
        this.roots = List.copyOf(roots);
        roots.forEach(this::index);
    }

    private void index(CategoryNode node) {
        nodesById.put(node.outline().id(), node);
        nodesByPath.put(node.outline().path(), node);
        node.children().forEach(this::index);
    }

    /**
     * Dựng cây từ mọi dòng danh mục, theo thứ tự bất kỳ. Chỉ giữ danh mục đang hiển thị mà mọi tổ tiên cũng hiển thị
     * (SRS-CAT-07): đi từ gốc xuống và không bước vào nút ẩn, nên cả nhánh dưới nút ẩn tự rơi ra.
     */
    public static CategoryTree from(List<CategoryOutline> outlines) {
        Map<CategoryId, List<CategoryOutline>> childrenByParent = new HashMap<>();
        for (CategoryOutline outline : outlines) {
            if (outline.parentId() != null) {
                childrenByParent
                        .computeIfAbsent(outline.parentId(), parent -> new ArrayList<>())
                        .add(outline);
            }
        }
        Comparator<CategoryOutline> siblingOrder = siblingOrder();
        List<CategoryNode> roots = outlines.stream()
                .filter(CategoryOutline::isRoot)
                .filter(CategoryOutline::visible)
                .sorted(siblingOrder)
                .map(root -> toNode(root, childrenByParent, siblingOrder))
                .toList();
        return new CategoryTree(roots);
    }

    /**
     * Thứ tự anh em (US-01 #1, 02-catalog mục API): {@code sortOrder} admin đặt, rồi tên theo Collator tiếng Việt để
     * "Áo" đứng cạnh "Ao" chứ không xuống cuối, rồi id để thứ tự luôn cố định khi trùng cả hai.
     */
    private static Comparator<CategoryOutline> siblingOrder() {
        // Collator mới mỗi lần dựng cây: getInstance trả bản sao, không chia sẻ trạng thái giữa các luồng
        Collator vietnamese = Collator.getInstance(VIETNAMESE);
        return Comparator.comparingInt(CategoryOutline::sortOrder)
                .thenComparing(CategoryOutline::name, vietnamese)
                // So chuỗi hex thay vì UUID.compareTo: compareTo so số có dấu nên thứ tự lệch với thứ tự sinh UUIDv7
                .thenComparing(outline -> outline.id().value().toString());
    }

    private static CategoryNode toNode(
            CategoryOutline outline,
            Map<CategoryId, List<CategoryOutline>> childrenByParent,
            Comparator<CategoryOutline> siblingOrder) {
        List<CategoryNode> children = childrenByParent.getOrDefault(outline.id(), List.of()).stream()
                .filter(CategoryOutline::visible)
                .sorted(siblingOrder)
                .map(child -> toNode(child, childrenByParent, siblingOrder))
                .toList();
        return new CategoryNode(outline, children);
    }

    public List<CategoryNode> roots() {
        return roots;
    }

    /** Danh mục ở path này, nếu nó và mọi tổ tiên đang hiển thị (SRS-CAT-07, US-01 #3). */
    public Optional<CategoryOutline> findByPath(CategoryPath path) {
        return Optional.ofNullable(nodesByPath.get(path)).map(CategoryNode::outline);
    }

    /** Như {@link #findByPath}, theo id. Dùng để kiểm đích của chuyển hướng còn hiển thị không. */
    public Optional<CategoryOutline> findById(CategoryId id) {
        return Optional.ofNullable(nodesById.get(id)).map(CategoryNode::outline);
    }

    /** Từ gốc tới chính nó (US-01 #6). Rỗng nếu danh mục không có trong cây. */
    public List<CategoryOutline> breadcrumbOf(CategoryId id) {
        List<CategoryOutline> path = new ArrayList<>();
        @Nullable CategoryNode current = nodesById.get(id);
        while (current != null) {
            path.addFirst(current.outline());
            CategoryId parentId = current.outline().parentId();
            current = parentId == null ? null : nodesById.get(parentId);
        }
        return List.copyOf(path);
    }

    /** Danh mục con đang hiển thị, đã sắp theo thứ tự anh em. Rỗng nếu danh mục không có trong cây. */
    public List<CategoryOutline> childrenOf(CategoryId id) {
        @Nullable CategoryNode node = nodesById.get(id);
        return node == null
                ? List.of()
                : node.children().stream().map(CategoryNode::outline).toList();
    }

    @Override
    public boolean equals(@Nullable Object other) {
        return other instanceof CategoryTree tree && roots.equals(tree.roots);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roots);
    }

    @Override
    public String toString() {
        return "CategoryTree" + roots;
    }
}
