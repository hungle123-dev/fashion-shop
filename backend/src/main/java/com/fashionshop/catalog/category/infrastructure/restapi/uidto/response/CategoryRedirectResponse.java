package com.fashionshop.catalog.category.infrastructure.restapi.uidto.response;

import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;

/** Schema {@code CategoryRedirect}: path cũ, frontend chuyển hướng 308 tới {@code redirectTo} (SRS-FE-04). */
public record CategoryRedirectResponse(String redirectTo) {

    public static CategoryRedirectResponse from(CategoryResolutionView.Redirect view) {
        return new CategoryRedirectResponse(view.redirectTo());
    }
}
