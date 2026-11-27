package com.fashionshop.catalog.category.infrastructure.restapi;

import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.category.infrastructure.restapi.uidto.response.CategoryNodeResponse;
import com.fashionshop.catalog.category.infrastructure.restapi.uidto.response.CategoryRedirectResponse;
import com.fashionshop.catalog.category.infrastructure.restapi.uidto.response.CategoryResolutionResponse;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    /**
     * SRS-CAT-07. Cả hai nhánh đều 200, khác hình dạng body; không thấy thì use case ném lỗi → 404. Trả
     * {@code ResponseEntity<?>} với record response của từng nhánh thay vì trả sealed interface, để Jackson ghi đúng
     * kiểu thật và đổi tên trường bên trong không làm vỡ API.
     *
     * <p>Không đặt {@code @NotBlank}: thiếu hẳn {@code path} là 400 (Spring tự báo), còn {@code path=} rỗng là 404 như
     * mọi path rác (bảng chuẩn hoá SRS-CAT-07).
     */
    @GetMapping("/resolve")
    ResponseEntity<?> resolve(@RequestParam String path) {
        return switch (categoryQuery.resolve(path)) {
            case CategoryResolutionView.Found found -> ResponseEntity.ok(CategoryResolutionResponse.from(found));
            case CategoryResolutionView.Redirect redirect -> ResponseEntity.ok(CategoryRedirectResponse.from(redirect));
        };
    }
}
