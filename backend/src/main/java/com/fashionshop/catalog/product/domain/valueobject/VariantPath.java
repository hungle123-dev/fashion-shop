package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;

/**
 * Path trần của trang một màu: {@code {productSlug}-{colorSlug}-{variantCode}}, ví dụ
 * {@code ao-thun-co-tron-cotton-den-x1a2b3} (02-catalog mục 3). Frontend ghép {@code /san-pham/}. Tính lại mỗi lần từ
 * tên hiện tại, không lưu: trang được giải theo 6 ký tự mã ở cuối (SRS-CAT-06), nên đổi tên không làm hỏng link cũ.
 *
 * <p>Đặt ở product chứ không ở listing vì nhiều nơi cần cùng một URL chuẩn: bảng đọc (FS-14), chi tiết biến thể
 * (SRS-CAT-13), {@code productUrl} của {@code SkuQueryUseCase} (02-catalog mục 6).
 */
public record VariantPath(String value) implements ValueObject {

    /** Tên màu không có chữ cái, chữ số nào (ví dụ {@code "/"}) thì bỏ đoạn màu, chỉ còn slug sản phẩm và mã. */
    public static VariantPath of(ProductSlug productSlug, VariantColor color, VariantCode code) {
        String colorSlug = ProductSlug.slugify(color.name());
        String middle = colorSlug.isEmpty() ? "" : colorSlug + "-";
        return new VariantPath(productSlug.value() + "-" + middle + code.value());
    }
}
