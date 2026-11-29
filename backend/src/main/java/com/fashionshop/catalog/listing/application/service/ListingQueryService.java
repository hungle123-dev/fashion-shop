package com.fashionshop.catalog.listing.application.service;

import com.fashionshop.catalog.listing.application.dto.ListingPageView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.FacetValueView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.FacetsView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.ItemView;
import com.fashionshop.catalog.listing.application.dto.ListingPageView.PriceRangeView;
import com.fashionshop.catalog.listing.application.dto.ListingQuery;
import com.fashionshop.catalog.listing.application.port.driven.CategoryScopePort;
import com.fashionshop.catalog.listing.application.port.driven.ListingReadPort;
import com.fashionshop.catalog.listing.application.port.driving.ListingQueryUseCase;
import com.fashionshop.catalog.listing.domain.exception.ListingCategoryNotFoundException;
import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.GenderFilter;
import com.fashionshop.catalog.listing.domain.model.ListingFacetPolicy;
import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryScope;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCard;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCriteria;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacets;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFilter;
import com.fashionshop.catalog.listing.domain.valueobject.ListingPage;
import com.fashionshop.catalog.listing.domain.valueobject.SearchTerms;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Trang danh sách và tìm kiếm: giải danh mục (nếu có), tách từ khoá (nếu có), dựng bộ lọc, đọc một trang và số đếm
 * facet.
 *
 * <p>Một lần tải trang chạy khoảng 8 câu SQL. Ở mức mặc định {@code READ COMMITTED} của PostgreSQL, <b>mỗi câu</b> chụp
 * dữ liệu riêng: một lần dựng lại bảng đọc commit chen giữa thì {@code totalItems} đếm bản cũ còn trang lấy bản mới.
 * {@code REPEATABLE_READ} chụp <b>một lần cho cả giao dịch</b>, nên mọi câu thấy cùng một bản. Giao dịch chỉ đọc ở mức
 * này không bao giờ bị PostgreSQL huỷ vì xung đột (chỉ giao dịch có ghi mới gặp), nên không cần thử lại.
 */
@Service
class ListingQueryService implements ListingQueryUseCase {

    /** Route trang màu của Storefront; {@code items[].url} là URL trang đầy đủ (02-catalog quy ước path). */
    private static final String PRODUCT_PAGE_PREFIX = "/san-pham/";

    private final CategoryScopePort categories;
    private final ListingReadPort listing;

    ListingQueryService(CategoryScopePort categories, ListingReadPort listing) {
        this.categories = categories;
        this.listing = listing;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ListingPageView listings(ListingQuery query) {
        String path = query.categoryPath();
        @Nullable
        CategoryScope scope = path == null
                ? null
                : categories.findVisible(path).orElseThrow(() -> new ListingCategoryNotFoundException(path));
        String q = query.q();
        @Nullable SearchTerms terms = q == null ? null : SearchTerms.parse(q);
        ListingSort sort = ListingSort.valueOf(query.sort());
        if (sort == ListingSort.RELEVANCE && terms == null) {
            throw new IllegalArgumentException("RELEVANCE cần từ khoá"); // tầng web đã chặn (400)
        }
        ListingCriteria criteria = ListingCriteria.of(scope, terms, toFilter(query));

        long offset = (long) (query.page() - 1) * query.perPage();
        ListingPage page = listing.findPage(criteria, sort, offset, query.perPage());
        ListingFacets facets = new ListingFacetPolicy(scope).facets(listing.countFacets(criteria));

        return new ListingPageView(
                page.cards().stream().map(ListingQueryService::toItem).toList(),
                query.page(),
                query.perPage(),
                page.totalItems(),
                (int) ((page.totalItems() + query.perPage() - 1) / query.perPage()),
                toFacets(facets));
    }

    /** Tên hằng đã được tầng web kiểm; tên lạ ở đây là lỗi lập trình ({@code valueOf} ném). */
    private static ListingFilter toFilter(ListingQuery query) {
        return new ListingFilter(
                new HashSet<>(query.sizes()),
                query.colors().stream().map(ColorFamily::valueOf).collect(Collectors.toSet()),
                query.priceMin(),
                query.priceMax(),
                query.genders().stream().map(GenderFilter::valueOf).collect(Collectors.toSet()),
                new HashSet<>(query.subcategories()));
    }

    private static ItemView toItem(ListingCard card) {
        return new ItemView(
                card.variantCode(),
                PRODUCT_PAGE_PREFIX + card.urlPath(),
                card.productName(),
                card.colorName(),
                card.imageKey(),
                card.imageAlt(),
                card.price(),
                card.compareAtPrice(),
                card.discountPercent(),
                card.colorCount());
    }

    private static FacetsView toFacets(ListingFacets facets) {
        return new FacetsView(
                toValues(facets.size()),
                toValues(facets.color()),
                toValues(facets.gender()),
                toValues(facets.subcategory()),
                facets.price() == null
                        ? null
                        : new PriceRangeView(
                                facets.price().min(), facets.price().max()));
    }

    private static List<FacetValueView> toValues(List<ListingFacets.Value> values) {
        return values.stream()
                .map(value -> new FacetValueView(value.value(), value.label(), value.count()))
                .toList();
    }
}
