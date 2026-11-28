package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;

/** Kiểm văn bản tự do (01-quy-uoc-chung mục 8: bỏ khoảng trắng đầu cuối, giới hạn ghi ở từng trường). */
final class TextRules {

    private TextRules() {}

    /** Bắt buộc có chữ: trả chuỗi đã {@code strip}; rỗng hoặc dài quá thì ném lỗi gắn {@code field}. */
    static String required(String value, String field, int maxLength) {
        String stripped = value.strip();
        if (stripped.isEmpty()) {
            throw new InvalidProductDataException(field, "Trường " + field + " không được để trống.");
        }
        return limited(stripped, field, maxLength);
    }

    /** Được để trống: trả chuỗi đã {@code strip}; dài quá thì ném lỗi. */
    static String optional(String value, String field, int maxLength) {
        return limited(value.strip(), field, maxLength);
    }

    private static String limited(String value, String field, int maxLength) {
        if (value.length() > maxLength) {
            throw new InvalidProductDataException(field, "Trường " + field + " dài quá " + maxLength + " ký tự.");
        }
        return value;
    }
}
