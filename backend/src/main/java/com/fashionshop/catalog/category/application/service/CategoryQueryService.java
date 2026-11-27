package com.fashionshop.catalog.category.application.service;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.port.driven.CategoryReadPort;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.category.domain.valueobject.CategoryNode;
import com.fashionshop.catalog.category.domain.valueobject.CategoryTree;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CategoryQueryService implements CategoryQueryUseCase {

    private final CategoryReadPort categories;

    CategoryQueryService(CategoryReadPort categories) {
        this.categories = categories;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryNodeView> tree() {
        return CategoryTree.from(categories.findAllOutlines()).roots().stream()
                .map(CategoryQueryService::toView)
                .toList();
    }

    private static CategoryNodeView toView(CategoryNode node) {
        return new CategoryNodeView(
                node.outline().id().value(),
                node.outline().name(),
                node.outline().path().value(),
                node.children().stream().map(CategoryQueryService::toView).toList());
    }
}
