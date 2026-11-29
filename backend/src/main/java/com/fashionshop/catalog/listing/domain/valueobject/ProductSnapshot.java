package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Sản phẩm theo cách listing cần để dựng bảng đọc, chép từ context product qua adapter. Kiểu riêng của listing: domain
 * không dùng dto của context khác (luật 3).
 *
 * @param active sản phẩm {@code ACTIVE} (nháp, ngừng bán thì không lên danh sách, SRS-CAT-01)
 * @param gender {@code MEN}, {@code WOMEN}, {@code KIDS}, {@code UNISEX}
 * @param launchedAt lần đầu {@code ACTIVE}; null khi chưa bán bao giờ
 * @param variants theo thứ tự hiển thị
 */
public record ProductSnapshot(
        ProductId id,
        String name,
        boolean active,
        String gender,
        @Nullable Instant launchedAt,
        CategoryId primaryCategoryId,
        Set<CategoryId> secondaryCategoryIds,
        List<VariantSnapshot> variants)
        implements ValueObject {

    public ProductSnapshot {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(gender, "gender");
        Objects.requireNonNull(primaryCategoryId, "primaryCategoryId");
        secondaryCategoryIds = Set.copyOf(secondaryCategoryIds);
        variants = List.copyOf(variants);
    }
}
