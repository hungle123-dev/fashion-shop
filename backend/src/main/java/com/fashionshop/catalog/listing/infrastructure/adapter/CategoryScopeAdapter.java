package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.listing.application.port.driven.CategoryScopePort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import java.util.Optional;
import org.springframework.stereotype.Component;

/** Lấy danh mục đang xem qua use case của context category (SRS-CODE-37), đổi sang kiểu của listing. */
@Component
class CategoryScopeAdapter implements CategoryScopePort {

    private final CategoryQueryUseCase categoryQuery;

    CategoryScopeAdapter(CategoryQueryUseCase categoryQuery) {
        this.categoryQuery = categoryQuery;
    }

    @Override
    public Optional<CategoryScope> findVisible(String path) {
        return categoryQuery.findVisibleByPath(path).map(CategoryScopeAdapter::toScope);
    }

    private static CategoryScope toScope(CategoryNodeView node) {
        return new CategoryScope(
                new CategoryId(node.id()),
                node.children().stream()
                        .map(child -> new CategoryScope.Subcategory(
                                new CategoryId(child.id()), slugOf(child.path()), child.name()))
                        .toList());
    }

    /** Slug là đoạn cuối của path: {@code nam/giay/chay-bo} → {@code chay-bo}. */
    private static String slugOf(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }
}
