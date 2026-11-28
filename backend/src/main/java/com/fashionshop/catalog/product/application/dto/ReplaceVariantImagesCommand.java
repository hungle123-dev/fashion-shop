package com.fashionshop.catalog.product.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import com.fashionshop.common.domain.valueobject.Actor;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Thay toàn bộ ảnh của một màu theo thứ tự mới ({@code PUT …/variants/{variantId}/images}, 02-catalog mục 7).
 *
 * <p>Ảnh ở đây đã có khoá lưu trữ và kích thước. Request quản trị gửi {@code uploadId} hoặc {@code imageId}; lát quản
 * trị, khi có {@code common.media} (SRS-CAT-17), đổi chúng sang {@link ImageInput} trước khi gọi use case này.
 *
 * @param expectedVersion version người sửa đang thấy ({@code If-Match}, SRS-GEN-12)
 * @param images theo thứ tự hiển thị, ảnh đầu là ảnh đại diện
 * @param actor người sửa, cho sự kiện audit {@code ProductChanged} khi có
 */
public record ReplaceVariantImagesCommand(
        UUID productId, int expectedVersion, UUID variantId, List<ImageInput> images, Actor actor) implements Command {

    public ReplaceVariantImagesCommand {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(variantId, "variantId");
        images = List.copyOf(images);
        Objects.requireNonNull(actor, "actor");
    }

    /**
     * @param storageKey khoá trong kho ảnh, ví dụ {@code products/<uuid>.webp}
     * @param width chiều rộng gốc (px), để trình duyệt giữ chỗ trước khi ảnh tải xong
     */
    public record ImageInput(String storageKey, String alt, int width, int height) {}
}
