package com.fashionshop.catalog.category.infrastructure.restapi.uidto.response;

import com.fashionshop.catalog.category.application.dto.CategoryNodeView;
import java.util.List;
import java.util.UUID;

/** Schema {@code CategoryNode} của {@code api/openapi.yaml}. {@code children} luôn có, nút lá là mảng rỗng. */
public record CategoryNodeResponse(UUID id, String name, String path, List<CategoryNodeResponse> children) {

    public static CategoryNodeResponse from(CategoryNodeView view) {
        return new CategoryNodeResponse(
                view.id(),
                view.name(),
                view.path(),
                view.children().stream().map(CategoryNodeResponse::from).toList());
    }
}
