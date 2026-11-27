package com.fashionshop.catalog.category.fixtures;

import com.fashionshop.catalog.category.domain.valueobject.CategoryId;
import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import com.fashionshop.catalog.category.domain.valueobject.CategoryPath;
import com.fashionshop.catalog.category.domain.valueobject.CategorySeo;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/** Dữ liệu danh mục cho test (SRS-TST-02). Id đánh số để đọc test dễ, vẫn đúng định dạng UUIDv7. */
public final class CategoryFixtures {

    private CategoryFixtures() {}

    public static CategoryId categoryId(int number) {
        return new CategoryId(UUID.fromString("019abcde-0000-7000-8000-%012d".formatted(number)));
    }

    public static CategoryOutline aRoot(int id, String name, String path) {
        return anOutline(id, null, name, path, 0, true);
    }

    public static CategoryOutline aChild(int id, int parentId, String name, String path) {
        return anOutline(id, parentId, name, path, 0, true);
    }

    public static CategoryOutline anOutline(
            int id, @Nullable Integer parentId, String name, String path, int sortOrder, boolean visible) {
        return new CategoryOutline(
                categoryId(id),
                parentId == null ? null : categoryId(parentId),
                name,
                new CategoryPath(path),
                sortOrder,
                visible,
                new CategorySeo(null, null));
    }
}
