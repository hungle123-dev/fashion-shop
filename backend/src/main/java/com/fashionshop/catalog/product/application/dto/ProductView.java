package com.fashionshop.catalog.product.application.dto;

import java.util.List;
import java.util.UUID;

/**
 * Sản phẩm vừa tạo hoặc vừa sửa, cho màn quản trị. {@code version} làm {@code ETag} cho lần sửa sau (SRS-GEN-12).
 * Trường cho trang khách (ảnh, giá theo listing) có View riêng ở lát FS-14, FS-18.
 */
public record ProductView(UUID id, String name, String slug, String status, int version, List<VariantView> variants) {

    public ProductView {
        variants = List.copyOf(variants);
    }
}
