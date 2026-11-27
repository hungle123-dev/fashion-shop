package com.fashionshop.catalog.category.application.dto;

import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Kết quả giải một path danh mục (SRS-CAT-07): tìm thấy, hoặc path cũ cần chuyển hướng. {@code sealed} để nơi dùng
 * {@code switch} phải xử lý đủ hai nhánh; không thấy thì use case ném {@code CategoryNotFoundException} chứ không có
 * nhánh thứ ba.
 */
public sealed interface CategoryResolutionView {

    /**
     * @param breadcrumb từ gốc tới chính nó
     * @param children danh mục con đang hiển thị, mỗi con có {@code children} rỗng
     */
    record Found(
            UUID id,
            String name,
            String path,
            @Nullable String seoTitle,
            @Nullable String seoDescription,
            List<CategoryLinkView> breadcrumb,
            List<CategoryNodeView> children)
            implements CategoryResolutionView {

        public Found {
            breadcrumb = List.copyOf(breadcrumb);
            children = List.copyOf(children);
        }
    }

    /** @param redirectTo URL trang đầy đủ, ví dụ {@code /danh-muc/nam/giay}: frontend dùng thẳng để chuyển hướng */
    record Redirect(String redirectTo) implements CategoryResolutionView {}
}
