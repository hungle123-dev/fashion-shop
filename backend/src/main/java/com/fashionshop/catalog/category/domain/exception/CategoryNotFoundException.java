package com.fashionshop.catalog.category.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Không có danh mục hiển thị ở path này (SRS-CAT-07). Nhận path thô chứ không nhận {@code CategoryPath}, vì path rác
 * (không parse được) cũng ra đúng lỗi này.
 */
public class CategoryNotFoundException extends DomainException {

    /** Path thô do khách gửi, có thể rất dài: chỉ giữ 100 ký tự đầu trong {@code detail}. */
    private static final int MAX_PATH_IN_DETAIL = 100;

    public CategoryNotFoundException(String rawPath) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy danh mục " + abbreviate(rawPath));
    }

    private static String abbreviate(String rawPath) {
        return rawPath.length() <= MAX_PATH_IN_DETAIL ? rawPath : rawPath.substring(0, MAX_PATH_IN_DETAIL) + "…";
    }
}
