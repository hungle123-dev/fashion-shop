package com.fashionshop.catalog.product.application.dto;

import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Một sản phẩm đủ để context {@code listing} dựng trang chi tiết biến thể (SRS-CAT-13). Mọi trạng thái: luật "trang mở
 * được" (SRS-CAT-02) và "màu hiển thị" (SRS-CAT-01) cần cả danh mục nên do listing áp, không lọc ở đây.
 *
 * @param status {@code DRAFT}, {@code ACTIVE}, {@code DISCONTINUED}
 * @param description HTML đã lọc lúc ghi (SRS-GEN-26)
 * @param gender {@code MEN}, {@code WOMEN}, {@code KIDS}, {@code UNISEX}
 * @param sizeChart bảng size đang gắn, {@code null} khi chưa gắn (US-09 #2)
 * @param variants theo thứ tự hiển thị
 */
public record ProductDetailView(
        UUID id,
        String name,
        String status,
        String description,
        String material,
        String care,
        String gender,
        UUID primaryCategoryId,
        @Nullable SizeChartView sizeChart,
        List<VariantDetail> variants) {

    public ProductDetailView {
        variants = List.copyOf(variants);
    }

    /**
     * @param path path trần của trang màu ({@code ao-thun-co-tron-cotton-den-x1a2b3}), frontend ghép {@code /san-pham/}
     * @param colorHex {@code #rrggbb} chữ thường
     * @param status {@code ACTIVE}, {@code DISCONTINUED}
     * @param discountPercent % giảm theo SRS-CAT-05, 0 khi không có giá so sánh
     * @param images theo thứ tự hiển thị, ảnh đầu là ảnh đại diện
     * @param skus theo {@code size_sort}
     */
    public record VariantDetail(
            UUID id,
            String code,
            String path,
            String colorName,
            String colorHex,
            String status,
            long price,
            @Nullable Long compareAtPrice,
            int discountPercent,
            List<ImageDetail> images,
            List<SkuDetail> skus) {

        public VariantDetail {
            images = List.copyOf(images);
            skus = List.copyOf(skus);
        }
    }

    /** @param storageKey khoá trong kho ảnh; URL đầy đủ do nơi trả API ghép (SRS-CAT-17) */
    public record ImageDetail(String storageKey, String alt, int width, int height) {}

    public record SkuDetail(UUID id, String size) {}
}
