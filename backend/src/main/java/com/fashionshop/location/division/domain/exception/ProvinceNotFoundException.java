package com.fashionshop.location.division.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Không có tỉnh với mã này (API danh sách phường, 02-catalog mục 9). Nhận mã thô vì mã sai định dạng cũng ra đúng lỗi
 * này: với khách, "không có" và "viết sai" là một.
 */
public class ProvinceNotFoundException extends DomainException {

    /** Mã thô từ URL, có thể rất dài: chỉ giữ 20 ký tự đầu trong {@code detail}. */
    private static final int MAX_CODE_IN_DETAIL = 20;

    public ProvinceNotFoundException(String rawCode) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy tỉnh, thành phố " + abbreviate(rawCode));
    }

    private static String abbreviate(String rawCode) {
        return rawCode.length() <= MAX_CODE_IN_DETAIL ? rawCode : rawCode.substring(0, MAX_CODE_IN_DETAIL) + "…";
    }
}
