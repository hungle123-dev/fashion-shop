package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.model.ValueObject;

/**
 * Một ảnh gắn vào biến thể: khoá trong kho ảnh, chữ thay thế, kích thước gốc (để trình duyệt giữ chỗ, không nhảy
 * layout). {@code alt} bắt buộc vì trình đọc màn hình và SEO cần (US-30 #3, US-06 #5).
 */
public record NewVariantImage(String storageKey, String alt, int width, int height) implements ValueObject {

    static final int MAX_STORAGE_KEY_LENGTH = 300;
    static final int MAX_ALT_LENGTH = 200;

    public NewVariantImage {
        storageKey = TextRules.required(storageKey, "storageKey", MAX_STORAGE_KEY_LENGTH);
        alt = TextRules.required(alt, "alt", MAX_ALT_LENGTH);
        if (width <= 0 || height <= 0) {
            throw new InvalidProductDataException("images", "Kích thước ảnh phải dương.");
        }
    }
}
