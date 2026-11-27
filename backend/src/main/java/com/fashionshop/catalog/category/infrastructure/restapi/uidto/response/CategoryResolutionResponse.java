package com.fashionshop.catalog.category.infrastructure.restapi.uidto.response;

import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Schema {@code CategoryFound}: nhánh tìm thấy của {@code categories/resolve}. {@code seoTitle}, {@code
 * seoDescription} null thì Jackson bỏ khỏi body ({@code default-property-inclusion: non_null}, SRS-CODE-19).
 */
public record CategoryResolutionResponse(
        UUID id,
        String name,
        String path,
        @Nullable String seoTitle,
        @Nullable String seoDescription,
        List<CategoryLinkResponse> breadcrumb,
        List<CategoryNodeResponse> children) {

    public static CategoryResolutionResponse from(CategoryResolutionView.Found view) {
        return new CategoryResolutionResponse(
                view.id(),
                view.name(),
                view.path(),
                view.seoTitle(),
                view.seoDescription(),
                view.breadcrumb().stream().map(CategoryLinkResponse::from).toList(),
                view.children().stream().map(CategoryNodeResponse::from).toList());
    }
}
