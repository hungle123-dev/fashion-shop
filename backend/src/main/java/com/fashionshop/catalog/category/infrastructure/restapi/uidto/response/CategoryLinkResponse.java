package com.fashionshop.catalog.category.infrastructure.restapi.uidto.response;

import com.fashionshop.catalog.category.application.dto.CategoryLinkView;

/** Schema {@code CategoryLink} của {@code api/openapi.yaml}. */
public record CategoryLinkResponse(String name, String path) {

    public static CategoryLinkResponse from(CategoryLinkView view) {
        return new CategoryLinkResponse(view.name(), view.path());
    }
}
