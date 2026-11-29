package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/**
 * Số đếm thô adapter đọc từ bảng đọc, chưa gắn nhãn, chưa áp luật UNISEX. Mỗi nhóm có <b>mọi lựa chọn</b> có trong
 * danh mục (bỏ qua bộ lọc); số đếm tính với mọi bộ lọc <b>trừ</b> nhóm đó (SRS-CAT-11). Lựa chọn không còn dòng nào
 * khớp vẫn có mặt với số 0.
 *
 * @param sizes theo nhãn size; số đếm là số dòng có size đó <b>còn hàng</b>
 * @param sizeSequences các danh sách size khác nhau của các màu, mỗi danh sách theo thứ tự hiển thị của màu đó,
 *     danh sách nhiều màu dùng nhất đứng trước; nguyên liệu cho {@code SizeOrder}
 * @param colors theo {@code color_family}
 * @param genders theo giá trị thô {@code gender} (MEN, WOMEN, KIDS, UNISEX)
 * @param subcategories theo id danh mục con trực tiếp; danh mục con không có dòng nào thì có thể vắng mặt
 * @param price khoảng giá của các dòng khớp mọi bộ lọc trừ giá; null khi không có dòng nào
 */
public record ListingFacetCounts(
        Map<String, Long> sizes,
        List<List<String>> sizeSequences,
        Map<String, Long> colors,
        Map<String, Long> genders,
        Map<CategoryId, Long> subcategories,
        @Nullable PriceRange price)
        implements ValueObject {

    public ListingFacetCounts {
        sizes = Map.copyOf(sizes);
        sizeSequences = sizeSequences.stream().map(List::copyOf).toList();
        colors = Map.copyOf(colors);
        genders = Map.copyOf(genders);
        subcategories = Map.copyOf(subcategories);
    }
}
