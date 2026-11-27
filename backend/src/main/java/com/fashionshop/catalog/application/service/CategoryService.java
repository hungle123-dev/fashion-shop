package com.fashionshop.catalog.application.service;

import com.fashionshop.catalog.application.port.in.CategoryNodeView;
import com.fashionshop.catalog.application.port.in.GetCategoryTreeQuery;
import com.fashionshop.catalog.application.port.out.CategoryReadModel;
import com.fashionshop.catalog.domain.CategoryTree;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Use case đọc danh mục phía khách. */
@Service
class CategoryService implements GetCategoryTreeQuery {

    private final CategoryReadModel categories;

    CategoryService(CategoryReadModel categories) {
        this.categories = categories;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryNodeView> getCategoryTree() {
        return CategoryTree.from(categories.findAllOutlines()).roots().stream()
                .map(CategoryNodeView::from)
                .toList();
    }
}
