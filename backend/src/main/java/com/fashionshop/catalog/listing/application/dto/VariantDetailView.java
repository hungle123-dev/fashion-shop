package com.fashionshop.catalog.listing.application.dto;

import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Trang chi tiết một biến thể (SRS-CAT-13). Không có tình trạng còn hàng của từng size: trang gọi
 * {@code GET /api/v1/stock} trên trình duyệt (03-inventory SRS-INV-05), để HTML được cache mà size vẫn đúng lúc xem.
 *
 * @param canonicalPath URL trang đầy đủ ({@code /san-pham/…}); trang khác URL này thì chuyển hướng 308 (SRS-CAT-06)
 * @param status {@code ACTIVE}, {@code DISCONTINUED}
 * @param sizeChart {@code null} khi sản phẩm chưa gắn bảng size: trang không hiện nút xem (US-09 #2)
 * @param anySizeInStock theo bảng đọc, cho dữ liệu có cấu trúc (US-47 #1); không dùng cho ô chọn size
 */
public record VariantDetailView(
        String variantCode,
        String canonicalPath,
        String status,
        boolean purchasable,
        ProductView product,
        String colorName,
        String colorHex,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        List<ImageView> images,
        List<ColorView> colors,
        List<SkuView> skus,
        @Nullable SizeChartView sizeChart,
        List<BreadcrumbView> breadcrumb,
        boolean anySizeInStock) {

    public VariantDetailView {
        images = List.copyOf(images);
        colors = List.copyOf(colors);
        skus = List.copyOf(skus);
        breadcrumb = List.copyOf(breadcrumb);
    }

    /** @param description HTML đã lọc lúc ghi (SRS-GEN-26) */
    public record ProductView(UUID id, String name, String description, String material, String care, String gender) {}

    /** @param key khoá ảnh; tầng web ghép URL */
    public record ImageView(String key, String alt, int width, int height) {}

    /** @param path URL trang màu đầy đủ ({@code /san-pham/…}) */
    public record ColorView(String variantCode, String colorName, String colorHex, String path, boolean current) {}

    public record SkuView(UUID skuId, String size) {}

    /** @param columns tiêu đề cột, cột đầu là size; {@code rows} cùng số ô */
    public record SizeChartView(String name, List<String> columns, List<List<String>> rows) {}

    /** @param path path trần ({@code nam/ao-thun}), frontend ghép {@code /danh-muc/} */
    public record BreadcrumbView(String name, String path) {}
}
