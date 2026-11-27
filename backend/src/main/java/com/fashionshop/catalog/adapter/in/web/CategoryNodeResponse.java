package com.fashionshop.catalog.adapter.in.web;

import com.fashionshop.catalog.application.port.in.CategoryNodeView;
import java.util.List;
import java.util.UUID;

/** JSON một nút cây danh mục (SRS 02 mục API). Tách khỏi View để đổi domain không làm vỡ API (SRS-CODE-19). */
record CategoryNodeResponse(UUID id, String name, String path, List<CategoryNodeResponse> children) {

    static CategoryNodeResponse from(CategoryNodeView view) {
        return new CategoryNodeResponse(
                view.id(),
                view.name(),
                view.path(),
                view.children().stream().map(CategoryNodeResponse::from).toList());
    }
}
