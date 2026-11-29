package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Một màu trong {@link ProductSnapshot}.
 *
 * @param path path trần của trang màu, do product tính ({@code ao-thun-co-tron-cotton-den-x1a2b3})
 * @param active biến thể {@code ACTIVE}
 * @param discountPercent % giảm do product tính (SRS-CAT-05), 0 khi không có giá so sánh
 * @param coverImage ảnh đại diện; null khi chưa có ảnh (biến thể chưa có ảnh không lên danh sách, SRS-CAT-01)
 * @param sizes nhãn size theo thứ tự hiển thị
 */
public record VariantSnapshot(
        VariantId id,
        String code,
        String path,
        String colorName,
        String colorFamily,
        boolean active,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        @Nullable CoverImage coverImage,
        List<String> sizes)
        implements ValueObject {

    public VariantSnapshot {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(colorName, "colorName");
        Objects.requireNonNull(colorFamily, "colorFamily");
        sizes = List.copyOf(sizes);
    }

    /** @param key khoá trong kho ảnh ({@code products/<uuid>.webp} hoặc {@code sample/…}), chưa phải URL */
    public record CoverImage(String key, String alt) implements ValueObject {

        public CoverImage {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(alt, "alt");
        }
    }
}
