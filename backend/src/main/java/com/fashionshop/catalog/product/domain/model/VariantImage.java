package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.valueobject.NewVariantImage;
import com.fashionshop.catalog.product.domain.valueobject.VariantImageId;
import com.fashionshop.common.domain.model.Entity;
import java.util.Objects;

/** Một ảnh của biến thể. Thứ tự hiển thị là vị trí trong danh sách ảnh của {@link Variant}, không lưu trong object. */
public final class VariantImage extends Entity<VariantImageId> {

    private final VariantImageId id;
    private final String storageKey;
    private final String alt;
    private final int width;
    private final int height;

    private VariantImage(VariantImageId id, String storageKey, String alt, int width, int height) {
        this.id = Objects.requireNonNull(id, "id");
        this.storageKey = Objects.requireNonNull(storageKey, "storageKey");
        this.alt = Objects.requireNonNull(alt, "alt");
        this.width = width;
        this.height = height;
    }

    static VariantImage create(VariantImageId id, NewVariantImage image) {
        return new VariantImage(id, image.storageKey(), image.alt(), image.width(), image.height());
    }

    /** Dựng lại từ lưu trữ, chỉ mapper gọi (SRS-CODE-10, ARCH-10). */
    public static VariantImage restore(VariantImageId id, String storageKey, String alt, int width, int height) {
        return new VariantImage(id, storageKey, alt, width, height);
    }

    @Override
    public VariantImageId id() {
        return id;
    }

    /** Khoá trong kho ảnh ({@code products/<uuid>.webp}, SRS-CAT-17); URL đầy đủ do tầng ngoài ghép. */
    public String storageKey() {
        return storageKey;
    }

    public String alt() {
        return alt;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }
}
