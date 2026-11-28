package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.model.Gender;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Thông tin mô tả của sản phẩm, phần màn quản trị sửa cùng một lần (02-catalog mục 2). Tách khỏi {@code Product} để
 * aggregate chỉ giữ phần có luật trạng thái (status, biến thể), còn phần này tự kiểm độ dài của chính nó.
 *
 * <p>{@code description} là HTML; lọc bằng {@code HtmlSanitizer} dùng chung (SRS-GEN-26) là việc của service ở lát
 * quản trị, trước khi dựng value object này.
 */
public record ProductDetails(
        String name,
        String description,
        String material,
        String care,
        CategoryId primaryCategoryId,
        Set<CategoryId> secondaryCategoryIds,
        Gender gender,
        @Nullable SizeChartId sizeChartId)
        implements ValueObject {

    static final int MAX_NAME_LENGTH = 150;
    static final int MAX_DESCRIPTION_LENGTH = 10_000;
    static final int MAX_MATERIAL_LENGTH = 500;
    static final int MAX_CARE_LENGTH = 500;

    public ProductDetails {
        name = TextRules.required(name, "name", MAX_NAME_LENGTH);
        description = TextRules.optional(description, "description", MAX_DESCRIPTION_LENGTH);
        material = TextRules.optional(material, "material", MAX_MATERIAL_LENGTH);
        care = TextRules.optional(care, "care", MAX_CARE_LENGTH);
        Objects.requireNonNull(primaryCategoryId, "primaryCategoryId");
        Objects.requireNonNull(gender, "gender");
        secondaryCategoryIds = Set.copyOf(secondaryCategoryIds);
        // Giả định: danh mục phụ là danh mục "thêm" ngoài danh mục chính (RULE-CAT-01), trùng thì là nhập nhầm
        if (secondaryCategoryIds.contains(primaryCategoryId)) {
            throw new InvalidProductDataException(
                    "secondaryCategoryIds", "Danh mục phụ không được trùng danh mục chính.");
        }
    }
}
