package com.fashionshop.catalog.application.port.in;

import com.fashionshop.catalog.domain.CategoryTree;
import java.util.List;
import java.util.UUID;

/** Một nút của cây danh mục hiển thị, kết quả của {@link GetCategoryTreeQuery}. */
public record CategoryNodeView(UUID id, String name, String path, List<CategoryNodeView> children) {

    public static CategoryNodeView from(CategoryTree.Node node) {
        return new CategoryNodeView(
                node.id(),
                node.name(),
                node.path(),
                node.children().stream().map(CategoryNodeView::from).toList());
    }
}
