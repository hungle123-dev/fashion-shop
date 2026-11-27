package com.fashionshop.catalog.category.infrastructure.restapi;

import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.category.infrastructure.restapi.uidto.response.CategoryNodeResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** API danh mục cho khách (02-catalog mục API). Khách chưa đăng nhập gọi được ({@code GET /api/v1/**}). */
@RestController
@RequestMapping("/api/v1/categories")
class CategoryController {

    private final CategoryQueryUseCase categoryQuery;

    CategoryController(CategoryQueryUseCase categoryQuery) {
        this.categoryQuery = categoryQuery;
    }

    /** US-01 #1: body là mảng các nút gốc. */
    @GetMapping("/tree")
    List<CategoryNodeResponse> tree() {
        return categoryQuery.tree().stream().map(CategoryNodeResponse::from).toList();
    }
}
