package com.fashionshop.catalog.listing.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Không có danh mục khách đang thấy ở {@code category_path} của API danh sách (SRS-CAT-11): sai định dạng, không có,
 * hoặc đang ẩn. Cùng mã 404 với {@code categories/resolve} (SRS-CAT-07). Listing có exception riêng vì không được dùng
 * exception của context category (ARCH-18).
 */
public class ListingCategoryNotFoundException extends DomainException {

    /** Path thô do khách gửi, có thể rất dài: chỉ giữ 100 ký tự đầu trong {@code detail}. */
    private static final int MAX_PATH_IN_DETAIL = 100;

    public ListingCategoryNotFoundException(String rawPath) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy danh mục " + abbreviate(rawPath));
    }

    private static String abbreviate(String rawPath) {
        return rawPath.length() <= MAX_PATH_IN_DETAIL ? rawPath : rawPath.substring(0, MAX_PATH_IN_DETAIL) + "…";
    }
}
