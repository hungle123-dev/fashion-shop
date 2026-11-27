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
import org.jspecify.annotations.Nullable;

/**
 * Cây danh mục mà khách thấy (US-01 #1, #3). Luật hiển thị nằm ở đây chứ không ở SQL, vì adapter không chứa luật
 * nghiệp vụ (SRS-CODE-17, ngoại lệ "đọc có luật nghiệp vụ").
 *
 * <p>{@code final class} thay vì {@code record} vì sẽ giữ chỉ mục nội bộ (tìm theo path, id ở lát C2), là ngoại lệ đã
 * ghi ở SRS-CODE-11.
 */
public final class CategoryTree implements ValueObject {

    private static final Locale VIETNAMESE = Locale.of("vi");

    private final List<CategoryNode> roots;

    private CategoryTree(List<CategoryNode> roots) {
        this.roots = List.copyOf(roots);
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
