package com.fashionshop.catalog.domain;

import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Phần khung của một danh mục: vị trí trong cây (cha, path, thứ tự), tên và trạng thái hiển thị. Không gồm SEO,
 * version. Dùng cho các màn đọc như menu, breadcrumb; thay đổi danh mục đi qua aggregate {@code Category}.
 */
public record CategoryOutline(
        UUID id, @Nullable UUID parentId, String name, String path, int sortOrder, boolean visible) {}
