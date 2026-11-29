package com.fashionshop.catalog.listing.infrastructure.restapi;

import com.fashionshop.catalog.listing.application.port.driving.ListingQueryUseCase;
import com.fashionshop.catalog.listing.infrastructure.restapi.uidto.ListingRequest;
import com.fashionshop.catalog.listing.infrastructure.restapi.uidto.response.ListingPageResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Trang danh sách sản phẩm cho khách (SRS-CAT-11). Khách chưa đăng nhập gọi được ({@code GET /api/v1/**}). */
@RestController
@RequestMapping("/api/v1/listings")
class ListingController {

    private final ListingQueryUseCase listingQuery;

    ListingController(ListingQueryUseCase listingQuery) {
        this.listingQuery = listingQuery;
    }

    /** Tham số query gom vào một record ({@code @ModelAttribute}) vì có tới 10 tham số, nhiều cái lặp. */
    @GetMapping
    ListingPageResponse listings(@Valid @ModelAttribute ListingRequest request) {
        return ListingPageResponse.from(listingQuery.listings(request.toQuery()));
    }
}
