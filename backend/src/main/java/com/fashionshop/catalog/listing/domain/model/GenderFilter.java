package com.fashionshop.catalog.listing.domain.model;

import java.util.Set;

/**
 * Lựa chọn "đối tượng" khách lọc (US-02 #8). Sản phẩm {@code UNISEX} hợp cả nam lẫn nữ, nên lọc {@code WOMEN} phải ra
 * cả hàng {@code UNISEX}; trẻ em thì không. Luật nằm ở đây, SQL chỉ nhận tập giá trị đã mở rộng
 * ({@code gender IN (...)}), vì adapter không chứa luật nghiệp vụ (SRS-CODE-17).
 */
public enum GenderFilter {
    MEN(Set.of("MEN", "UNISEX")),
    WOMEN(Set.of("WOMEN", "UNISEX")),
    KIDS(Set.of("KIDS"));

    private final Set<String> matchedGenders;

    GenderFilter(Set<String> matchedGenders) {
        this.matchedGenders = matchedGenders;
    }

    /** Giá trị {@code gender} của sản phẩm (MEN, WOMEN, KIDS, UNISEX) mà lựa chọn này khớp. */
    public Set<String> matchedGenders() {
        return matchedGenders;
    }
}
