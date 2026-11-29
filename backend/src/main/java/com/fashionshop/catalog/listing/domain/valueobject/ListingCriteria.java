package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.GenderFilter;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * Bộ lọc đã sẵn để adapter dịch thẳng sang SQL: mọi luật nghiệp vụ đã áp ở đây (SRS-CODE-17). Tập rỗng hay giá null
 * nghĩa là không lọc nhóm đó.
 *
 * @param categoryId danh mục đang xem; dòng khớp khi {@code category_ids} chứa id này (US-01 #2)
 * @param genders giá trị {@code gender} của sản phẩm, đã mở rộng UNISEX ({@link GenderFilter})
 * @param subcategoryIds danh mục con đã chọn mà còn là con trực tiếp đang hiển thị
 * @param childIds mọi danh mục con trực tiếp đang hiển thị: các lựa chọn của facet danh mục con
 */
public record ListingCriteria(
        CategoryId categoryId,
        Set<String> sizes,
        Set<ColorFamily> colors,
        @Nullable Long priceMin,
        @Nullable Long priceMax,
        Set<String> genders,
        Set<CategoryId> subcategoryIds,
        Set<CategoryId> childIds)
        implements ValueObject {

    public ListingCriteria {
        Objects.requireNonNull(categoryId, "categoryId");
        sizes = Set.copyOf(sizes);
        colors = Set.copyOf(colors);
        genders = Set.copyOf(genders);
        subcategoryIds = Set.copyOf(subcategoryIds);
        childIds = Set.copyOf(childIds);
    }

    /** Gắn lựa chọn của khách vào danh mục đang xem: giải slug danh mục con ra id, mở rộng đối tượng UNISEX. */
    public static ListingCriteria of(CategoryScope scope, ListingFilter filter) {
        return new ListingCriteria(
                scope.id(),
                filter.sizes(),
                filter.colors(),
                filter.priceMin(),
                filter.priceMax(),
                filter.genders().stream()
                        .flatMap(gender -> gender.matchedGenders().stream())
                        .collect(Collectors.toSet()),
                scope.childIdsOf(filter.subcategorySlugs()),
                scope.children().stream().map(CategoryScope.Subcategory::id).collect(Collectors.toSet()));
    }
}
