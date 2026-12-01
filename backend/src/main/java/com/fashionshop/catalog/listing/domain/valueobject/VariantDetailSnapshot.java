package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Một màu trong {@link ProductDetailSnapshot}, đủ cho trang chi tiết (SRS-CAT-13).
 *
 * @param path path trần của trang màu, do product tính ({@code ao-thun-co-tron-cotton-den-x1a2b3})
 * @param active biến thể {@code ACTIVE}
 * @param discountPercent % giảm do product tính (SRS-CAT-05)
 * @param images theo thứ tự hiển thị; rỗng khi chưa có ảnh
 * @param skus theo thứ tự size
 */
public record VariantDetailSnapshot(
        VariantId id,
        String code,
        String path,
        String colorName,
        String colorHex,
        boolean active,
        long price,
        @Nullable Long compareAtPrice,
        int discountPercent,
        List<Image> images,
        List<Sku> skus)
        implements ValueObject {

    public VariantDetailSnapshot {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(colorName, "colorName");
        Objects.requireNonNull(colorHex, "colorHex");
        images = List.copyOf(images);
        skus = List.copyOf(skus);
    }

    public boolean hasImage() {
        return !images.isEmpty();
    }

    /** @param key khoá trong kho ảnh, chưa phải URL */
    public record Image(String key, String alt, int width, int height) implements ValueObject {

        public Image {
            Objects.requireNonNull(key, "key");
            Objects.requireNonNull(alt, "alt");
        }
    }

    public record Sku(UUID id, String size) implements ValueObject {

        public Sku {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(size, "size");
        }
    }
}
