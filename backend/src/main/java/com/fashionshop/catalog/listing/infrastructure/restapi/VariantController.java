package com.fashionshop.catalog.listing.infrastructure.restapi;

import com.fashionshop.catalog.listing.application.port.driving.VariantQueryUseCase;
import com.fashionshop.catalog.listing.infrastructure.restapi.uidto.response.VariantDetailResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Trang chi tiết biến thể cho khách (SRS-CAT-13). Khách chưa đăng nhập gọi được ({@code GET /api/v1/**}). Storefront
 * gọi lúc render trên máy chủ rồi cache theo tag {@code variant:<code>} (10-frontend), nên API không đặt
 * {@code Cache-Control} riêng.
 */
@RestController
@RequestMapping("/api/v1/variants")
class VariantController {

    private final VariantQueryUseCase variantQuery;

    VariantController(VariantQueryUseCase variantQuery) {
        this.variantQuery = variantQuery;
    }

    /** Không kiểm định dạng {@code code} ở đây: mã sai là 404 (không có trang), không phải 400 (SRS-CAT-06). */
    @GetMapping("/{code}")
    VariantDetailResponse detail(@PathVariable String code) {
        return VariantDetailResponse.from(variantQuery.detail(code));
    }
}
