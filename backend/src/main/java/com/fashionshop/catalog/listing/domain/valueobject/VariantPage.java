package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;

/**
 * Phần trang chi tiết biến thể phụ thuộc luật hiển thị (SRS-CAT-01, 13), do {@code VariantPagePolicy} tính.
 *
 * @param purchasable biến thể đang xem hiển thị được (US-06 #3: ngừng bán thì không)
 * @param colors các màu cho ô chọn màu, theo thứ tự hiển thị
 * @param breadcrumb danh mục chính và tổ tiên, từ gốc xuống; rỗng khi danh mục chính đang ẩn
 */
public record VariantPage(boolean purchasable, List<VariantDetailSnapshot> colors, List<VisibleCategory> breadcrumb)
        implements ValueObject {

    public VariantPage {
        colors = List.copyOf(colors);
        breadcrumb = List.copyOf(breadcrumb);
    }
}
