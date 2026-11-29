package com.fashionshop.catalog.category.application.service;

import com.fashionshop.catalog.category.application.dto.CategoryLinkView;
import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import com.fashionshop.catalog.category.application.port.driven.CategoryReadPort;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.category.domain.exception.CategoryNotFoundException;
import com.fashionshop.catalog.category.domain.valueobject.CategoryNode;
import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import com.fashionshop.catalog.category.domain.valueobject.CategoryPath;
import com.fashionshop.catalog.category.domain.valueobject.CategoryTree;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class CategoryQueryService implements CategoryQueryUseCase {

    /** Route trang danh mục của Storefront. {@code redirectTo} là URL trang đầy đủ (quy ước path, 02-catalog mục 5). */
    private static final String CATEGORY_PAGE_PREFIX = "/danh-muc/";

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

    /** SRS-CAT-07: tìm path hiện tại trước, không thấy mới tìm bảng chuyển hướng. */
    @Override
    @Transactional(readOnly = true)
    public CategoryResolutionView resolve(String path) {
        CategoryPath categoryPath = CategoryPath.parse(path).orElseThrow(() -> new CategoryNotFoundException(path));
        CategoryTree tree = CategoryTree.from(categories.findAllOutlines());

        return tree.findByPath(categoryPath)
                .<CategoryResolutionView>map(category -> toFound(category, tree))
                .or(() -> categories
                        .findRedirect(categoryPath)
                        // Đích đang ẩn thì coi như không có: chuyển hướng tới trang 404 không có ích
                        .flatMap(tree::findById)
                        .map(target -> new CategoryResolutionView.Redirect(
                                CATEGORY_PAGE_PREFIX + target.path().value())))
                .orElseThrow(() -> new CategoryNotFoundException(path));
    }

    /** Đọc thẳng danh sách dòng, không qua {@code CategoryTree}: cây bỏ danh mục ẩn và nhánh của nó. */
    @Override
    @Transactional(readOnly = true)
    public Optional<UUID> findIdByPath(String path) {
        return CategoryPath.parse(path)
                .flatMap(categoryPath -> categories.findAllOutlines().stream()
                        .filter(outline -> outline.path().equals(categoryPath))
                        .map(outline -> outline.id().value())
                        .findFirst());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoryNodeView> findVisibleByPath(String path) {
        Optional<CategoryPath> categoryPath = CategoryPath.parse(path);
        if (categoryPath.isEmpty()) {
            return Optional.empty();
        }
        CategoryTree tree = CategoryTree.from(categories.findAllOutlines());
        return tree.findByPath(categoryPath.get())
                .map(category -> new CategoryNodeView(
                        category.id().value(),
                        category.name(),
                        category.path().value(),
                        tree.childrenOf(category.id()).stream()
                                .map(child -> new CategoryNodeView(
                                        child.id().value(),
                                        child.name(),
                                        child.path().value(),
                                        List.of()))
                                .toList()));
    }

    private static CategoryResolutionView.Found toFound(CategoryOutline category, CategoryTree tree) {
        return new CategoryResolutionView.Found(
                category.id().value(),
                category.name(),
                category.path().value(),
                category.seo().title(),
                category.seo().description(),
                tree.breadcrumbOf(category.id()).stream()
                        .map(ancestor -> new CategoryLinkView(
                                ancestor.name(), ancestor.path().value()))
                        .toList(),
                // Trang danh mục chỉ cần một tầng con: children của từng con để rỗng (02-catalog, hình dạng resolve)
                tree.childrenOf(category.id()).stream()
                        .map(child -> new CategoryNodeView(
                                child.id().value(), child.name(), child.path().value(), List.of()))
                        .toList());
    }

    private static CategoryNodeView toView(CategoryNode node) {
        return new CategoryNodeView(
                node.outline().id().value(),
                node.outline().name(),
                node.outline().path().value(),
                node.children().stream().map(CategoryQueryService::toView).toList());
    }
}
