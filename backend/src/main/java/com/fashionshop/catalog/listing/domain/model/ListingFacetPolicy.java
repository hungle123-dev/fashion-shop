package com.fashionshop.catalog.listing.domain.model;

import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Ghép số đếm thô thành facet trả khách (SRS-CAT-11, US-02 #4): sắp size theo {@link SizeOrder}, sắp màu theo thứ tự {@link ColorFamily} kèm nhãn, cộng
 * hàng UNISEX vào cả Nam lẫn Nữ, liệt kê mọi danh mục con đang hiển thị theo thứ tự admin đặt. Tìm kiếm không kèm
 * danh mục thì facet danh mục con rỗng.
 */
public class ListingFacetPolicy {

    private final @Nullable CategoryScope scope;

    /** @param scope danh mục đang xem; null khi tìm kiếm trên mọi danh mục */
    public ListingFacetPolicy(@Nullable CategoryScope scope) {
        this.scope = scope;
    }

    public ListingFacets facets(ListingFacetCounts counts) {
        return new ListingFacets(
                SizeOrder.merge(counts.sizeSequences()).stream()
                        .map(size -> new ListingFacets.Value(
                                size, null, counts.sizes().getOrDefault(size, 0L)))
                        .toList(),
                colors(counts.colors()),
                genders(counts.genders()),
                subcategories(counts),
                counts.price());
    }

    private List<ListingFacets.Value> subcategories(ListingFacetCounts counts) {
        if (scope == null) {
            return List.of();
        }
        return scope.children().stream()
                .map(child -> new ListingFacets.Value(
                        child.slug(), child.name(), counts.subcategories().getOrDefault(child.id(), 0L)))
                .toList();
    }

    private static List<ListingFacets.Value> colors(Map<String, Long> counts) {
        List<ListingFacets.Value> values = new ArrayList<>();
        for (ColorFamily family : ColorFamily.values()) {
            Long count = counts.get(family.name());
            if (count != null) {
                values.add(new ListingFacets.Value(family.name(), family.label(), count));
            }
        }
        return values;
    }

    /**
     * Một lựa chọn có mặt khi danh mục có hàng mà nó khớp; số đếm là tổng các giá trị thô nó khớp. Danh mục chỉ có hàng
     * UNISEX vẫn hiện cả Nam và Nữ, cùng số; trẻ em không nhận hàng UNISEX.
     */
    private static List<ListingFacets.Value> genders(Map<String, Long> counts) {
        List<ListingFacets.Value> values = new ArrayList<>();
        for (GenderFilter gender : GenderFilter.values()) {
            boolean present = false;
            long total = 0;
            for (String matched : gender.matchedGenders()) {
                Long count = counts.get(matched);
                if (count != null) {
                    present = true;
                    total += count;
                }
            }
            if (present) {
                values.add(new ListingFacets.Value(gender.name(), null, total));
            }
        }
        return values;
    }
}
