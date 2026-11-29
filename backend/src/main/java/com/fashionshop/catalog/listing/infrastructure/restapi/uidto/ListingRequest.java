package com.fashionshop.catalog.listing.infrastructure.restapi.uidto;

import com.fashionshop.catalog.listing.application.dto.ListingQuery;
import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.GenderFilter;
import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.valueobject.SearchTerms;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.BindParam;

/**
 * Tham số query của {@code GET /api/v1/listings} (SRS-CAT-11, 12). {@code @BindParam} nối tên {@code snake_case} của URL
 * (SRS-GEN mục 2) với tên trường Java. Sai định dạng thì 400 {@code VALIDATION_FAILED}, kể cả nhóm màu, đối tượng,
 * cách sắp lạ (Spring không đổi được sang enum): URL do frontend dựng, giá trị lạ là lỗi phía gọi, frontend tự bỏ giá
 * trị lạ khi đọc URL của khách.
 *
 * <p>Giới hạn số giá trị lặp và độ dài để một URL bịa không dựng được câu SQL khổng lồ.
 *
 * @param categoryPath có mà sai định dạng, không có hoặc đang ẩn thì 404 (như {@code categories/resolve})
 * @param q từ khoá (SRS-CAT-12). Không giới hạn độ dài ở đây: domain chỉ dùng 100 ký tự đầu (US-04 #5), URL quá dài
 *     đã bị máy chủ web chặn
 */
public record ListingRequest(
        @BindParam("category_path") @Nullable String categoryPath,
        @BindParam("q") @Nullable String q,
        @BindParam("size") @Size(max = 20) @Nullable List<@NotBlank @Size(max = 20) String> sizes,
        @BindParam("color") @Size(max = 14) @Nullable List<@NotNull ColorFamily> colors,
        @BindParam("price_min") @PositiveOrZero @Nullable Long priceMin,
        @BindParam("price_max") @PositiveOrZero @Nullable Long priceMax,
        @BindParam("gender") @Size(max = 3) @Nullable List<@NotNull GenderFilter> genders,
        @BindParam("subcategory") @Size(max = 20) @Nullable List<@NotBlank @Size(max = 100) String> subcategories,
        @BindParam("sort") @Nullable ListingSort sort,
        @BindParam("page") @Min(1) @Max(10_000) @Nullable Integer page,
        @BindParam("per_page") @Min(1) @Max(48) @Nullable Integer perPage) {

    /** SRS-GEN mục 2: trang công khai mặc định 24 thẻ một trang. */
    public static final int DEFAULT_PER_PAGE = 24;

    /** US-02 #7: khoảng giá ngược là lỗi phía gọi. Tên {@code is…} để Bean Validation coi là thuộc tính. */
    @AssertTrue(message = "price_min không được lớn hơn price_max")
    public boolean isPriceRangeValid() {
        return priceMin == null || priceMax == null || priceMin <= priceMax;
    }

    /** Cần ít nhất một trong {@code category_path}, {@code q} (SRS-CAT-11). */
    @AssertTrue(message = "cần category_path hoặc q")
    public boolean isScopePresent() {
        return categoryPath != null || q != null;
    }

    /**
     * SRS-CAT-12 #1: rỗng tính <b>sau</b> khi chuẩn hoá. {@code @NotBlank} không đủ: chuỗi chỉ có dấu kết hợp không
     * "blank" nhưng chuẩn hoá xong không còn từ nào, để lọt sẽ trả cả catalog.
     */
    @AssertTrue(message = "q phải có ít nhất một chữ")
    public boolean isKeywordValid() {
        return q == null || SearchTerms.hasWords(q);
    }

    /** Sắp theo độ giống cần từ khoá để so. */
    @AssertTrue(message = "sort=RELEVANCE cần q")
    public boolean isSortValid() {
        return sort != ListingSort.RELEVANCE || q != null;
    }

    /** Không chọn cách sắp: có từ khoá thì theo độ giống (SRS-CAT-12 #4), không thì mới nhất (US-03 #1). */
    public ListingQuery toQuery() {
        ListingSort defaultSort = q == null ? ListingSort.NEWEST : ListingSort.RELEVANCE;
        return new ListingQuery(
                categoryPath,
                q,
                orEmpty(sizes),
                orEmpty(colors).stream().map(Enum::name).toList(),
                priceMin,
                priceMax,
                orEmpty(genders).stream().map(Enum::name).toList(),
                orEmpty(subcategories),
                (sort == null ? defaultSort : sort).name(),
                page == null ? 1 : page,
                perPage == null ? DEFAULT_PER_PAGE : perPage);
    }

    private static <T> List<T> orEmpty(@Nullable List<T> values) {
        return values == null ? List.of() : values;
    }
}
