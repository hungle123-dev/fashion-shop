package com.fashionshop.catalog.listing.domain.exception;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;

/**
 * Không có trang biến thể mở được với mã này (SRS-CAT-02, 06): sai định dạng, không có, sản phẩm nháp, hoặc chưa có
 * ảnh. Cùng một lỗi cho mọi trường hợp: khách không cần biết vì sao, và không lộ sản phẩm nháp.
 */
public class ListingVariantNotFoundException extends DomainException {

    /** Mã thô do khách gửi, có thể rất dài: chỉ giữ 20 ký tự đầu trong {@code detail}. */
    private static final int MAX_CODE_IN_DETAIL = 20;

    public ListingVariantNotFoundException(String rawCode) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy sản phẩm " + abbreviate(rawCode));
    }

    private static String abbreviate(String rawCode) {
        return rawCode.length() <= MAX_CODE_IN_DETAIL ? rawCode : rawCode.substring(0, MAX_CODE_IN_DETAIL) + "…";
    }
}
