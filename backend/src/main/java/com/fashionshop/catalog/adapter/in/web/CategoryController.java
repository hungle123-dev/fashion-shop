package com.fashionshop.catalog.adapter.in.web;

import com.fashionshop.catalog.application.port.in.GetCategoryTreeQuery;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** API danh mục phía khách (SRS 02 mục API). */
@RestController
class CategoryController {

    private final GetCategoryTreeQuery getCategoryTree;

    CategoryController(GetCategoryTreeQuery getCategoryTree) {
        this.getCategoryTree = getCategoryTree;
    }

    /** Cây danh mục đang hiển thị, anh em theo sort_order (US-01 #1). */
    @GetMapping("/api/v1/categories/tree")
    List<CategoryNodeResponse> tree() {
        return getCategoryTree.getCategoryTree().stream()
                .map(CategoryNodeResponse::from)
                .toList();
    }
}
