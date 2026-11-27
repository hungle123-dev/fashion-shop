package com.fashionshop.catalog.category.application.dto;

import java.util.List;
import java.util.UUID;

/**
 * Một nút cây danh mục trả ra khỏi use case. Chỉ kiểu JDK, không lộ kiểu domain (ARCH-12).
 *
 * @param path path trần, ví dụ {@code nam/giay}; frontend tự ghép {@code /danh-muc/}
 */
public record CategoryNodeView(UUID id, String name, String path, List<CategoryNodeView> children) {

    public CategoryNodeView {
        children = List.copyOf(children);
    }
}
