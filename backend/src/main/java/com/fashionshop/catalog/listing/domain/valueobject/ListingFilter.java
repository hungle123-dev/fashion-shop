package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.GenderFilter;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Các lựa chọn khách bấm trên trang danh sách (SRS-CAT-11), chưa gắn vào danh mục nào. Tập rỗng hay giá null nghĩa là
 * không lọc theo nhóm đó. Dữ liệu sai định dạng đã bị chặn ở tầng web (400), nên ở đây vi phạm là lỗi lập trình.
 */
public record ListingFilter(
        Set<String> sizes,
        Set<ColorFamily> colors,
        @Nullable Long priceMin,
        @Nullable Long priceMax,
        Set<GenderFilter> genders,
        Set<String> subcategorySlugs)
        implements ValueObject {

    public static final ListingFilter NONE = new ListingFilter(Set.of(), Set.of(), null, null, Set.of(), Set.of());

    public ListingFilter {
        sizes = Set.copyOf(sizes);
        colors = Set.copyOf(colors);
        genders = Set.copyOf(genders);
        subcategorySlugs = Set.copyOf(subcategorySlugs);
        if (priceMin != null && priceMax != null && priceMin > priceMax) {
            throw new IllegalArgumentException("priceMin > priceMax");
        }
    }
}
