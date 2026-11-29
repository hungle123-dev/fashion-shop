package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.GenderFilter;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.Set;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;

/**
 * Bộ lọc đã sẵn để adapter dịch thẳng sang SQL: mọi luật nghiệp vụ đã áp ở đây (SRS-CODE-17). Tập rỗng hay giá null
 * nghĩa là không lọc nhóm đó.
 *
 * <p><b>Phạm vi</b> là danh mục và/hoặc từ khoá, có ít nhất một. Từ khoá thu hẹp phạm vi chứ không phải một nhóm lọc:
 * lựa chọn và số đếm của mọi nhóm facet tính trong các dòng khớp từ khoá (SRS-CAT-12 #5).
 *
 * @param categoryId danh mục đang xem; dòng khớp khi {@code category_ids} chứa id này (US-01 #2). Null: mọi danh mục
 * @param terms từ khoá; dòng khớp khi {@code search_text} chứa mọi từ (SRS-CAT-12). Null: không tìm theo từ khoá
 * @param genders giá trị {@code gender} của sản phẩm, đã mở rộng UNISEX ({@link GenderFilter})
 * @param subcategoryIds danh mục con đã chọn mà còn là con trực tiếp đang hiển thị
 * @param childIds mọi danh mục con trực tiếp đang hiển thị: các lựa chọn của facet danh mục con. Rỗng khi không có
 *     danh mục
 */
public record ListingCriteria(
        @Nullable CategoryId categoryId,
        @Nullable SearchTerms terms,
        Set<String> sizes,
        Set<ColorFamily> colors,
        @Nullable Long priceMin,
        @Nullable Long priceMax,
        Set<String> genders,
        Set<CategoryId> subcategoryIds,
        Set<CategoryId> childIds)
        implements ValueObject {

    public ListingCriteria {
        if (categoryId == null && terms == null) {
            throw new IllegalArgumentException("Cần danh mục hoặc từ khoá");
        }
        if (categoryId == null && !(subcategoryIds.isEmpty() && childIds.isEmpty())) {
            throw new IllegalArgumentException("Danh mục con khi không có danh mục");
        }
        sizes = Set.copyOf(sizes);
        colors = Set.copyOf(colors);
        genders = Set.copyOf(genders);
        subcategoryIds = Set.copyOf(subcategoryIds);
        childIds = Set.copyOf(childIds);
    }

    /**
     * Gắn lựa chọn của khách vào phạm vi: giải slug danh mục con ra id, mở rộng đối tượng UNISEX. Không có danh mục thì
     * bỏ qua slug danh mục con (SRS-CAT-11): không có cha thì không có "con trực tiếp".
     */
    public static ListingCriteria of(@Nullable CategoryScope scope, @Nullable SearchTerms terms, ListingFilter filter) {
        return new ListingCriteria(
                scope == null ? null : scope.id(),
                terms,
                filter.sizes(),
                filter.colors(),
                filter.priceMin(),
                filter.priceMax(),
                filter.genders().stream()
                        .flatMap(gender -> gender.matchedGenders().stream())
                        .collect(Collectors.toSet()),
                scope == null ? Set.of() : scope.childIdsOf(filter.subcategorySlugs()),
                scope == null
                        ? Set.of()
                        : scope.children().stream()
                                .map(CategoryScope.Subcategory::id)
                                .collect(Collectors.toSet()));
    }
}
