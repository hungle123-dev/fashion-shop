package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.listing.application.port.driven.CategorySnapshotPort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategory;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/**
 * Dùng lại {@code tree()} của category, cây đã bỏ danh mục ẩn cùng nhánh dưới nó (SRS-CAT-07), rồi trải phẳng kèm id
 * cha. Không cần truy vấn mới bên category, và luật hiển thị vẫn chỉ nằm ở một chỗ ({@code CategoryTree}).
 */
@Component
class CategorySnapshotAdapter implements CategorySnapshotPort {

    private final CategoryQueryUseCase categoryQuery;

    CategorySnapshotAdapter(CategoryQueryUseCase categoryQuery) {
        this.categoryQuery = categoryQuery;
    }

    @Override
    public List<VisibleCategory> findVisible() {
        List<VisibleCategory> flat = new ArrayList<>();
        categoryQuery.tree().forEach(root -> flatten(root, null, flat));
        return List.copyOf(flat);
    }

    private static void flatten(CategoryNodeView node, @Nullable CategoryId parentId, List<VisibleCategory> into) {
        CategoryId id = new CategoryId(node.id());
        into.add(new VisibleCategory(id, parentId, node.name(), node.path()));
        node.children().forEach(child -> flatten(child, id, into));
    }
}
