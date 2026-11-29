package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Một dòng của bảng đọc {@code catalog.listing_variant}: một thẻ trên trang danh sách, mỗi màu một thẻ (SRS-CAT-09,
 * US-01 #4). Mọi thứ thẻ cần và mọi cột để lọc đã tính sẵn, để trang danh sách chỉ đọc một bảng.
 *
 * <p>Là value object chứ không phải aggregate: bảng đọc không có luật thay đổi riêng, mỗi dòng luôn tính lại từ dữ
 * liệu gốc bằng {@code ListingPolicy}.
 *
 * @param urlPath path trần của trang màu; nơi trả API ghép {@code /san-pham/}
 * @param imageKey khoá ảnh đại diện; nơi trả API ghép URL (SRS-CAT-17, tiền tố {@code sample/})
 * @param categoryIds danh mục chính, phụ và mọi tổ tiên của chúng, chỉ những danh mục đang hiển thị
 * @param colorCount số màu hiển thị của sản phẩm, cho nhãn "3 màu"
 * @param discountPercent % giảm (SRS-CAT-05), tính sẵn bởi product
 * @param sizes mọi size của màu theo thứ tự hiển thị, cho facet size (cả size hết hàng, thứ tự theo vị trí)
 * @param inStockSizes size còn hàng (SRS-DEC-05), theo thứ tự hiển thị
 */
public record ListingVariant(
        VariantId variantId,
        ProductId productId,
        String variantCode,
        String urlPath,
        String productName,
        String colorName,
        String colorFamily,
        String imageKey,
        String imageAlt,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        String gender,
        List<CategoryId> categoryIds,
        Instant launchedAt,
        int colorCount,
        List<String> sizes,
        List<String> inStockSizes,
        SearchText searchText)
        implements ValueObject {

    public ListingVariant {
        Objects.requireNonNull(variantId, "variantId");
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(variantCode, "variantCode");
        Objects.requireNonNull(urlPath, "urlPath");
        Objects.requireNonNull(productName, "productName");
        Objects.requireNonNull(colorName, "colorName");
        Objects.requireNonNull(colorFamily, "colorFamily");
        Objects.requireNonNull(imageKey, "imageKey");
        Objects.requireNonNull(imageAlt, "imageAlt");
        Objects.requireNonNull(gender, "gender");
        categoryIds = List.copyOf(categoryIds);
        Objects.requireNonNull(launchedAt, "launchedAt");
        sizes = List.copyOf(sizes);
        inStockSizes = List.copyOf(inStockSizes);
        Objects.requireNonNull(searchText, "searchText");
    }
}
