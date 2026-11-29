package com.fashionshop.catalog.listing.application.service;

import com.fashionshop.catalog.listing.application.dto.ListingRebuildView;
import com.fashionshop.catalog.listing.application.dto.RebuildListingCommand;
import com.fashionshop.catalog.listing.application.port.driven.CategorySnapshotPort;
import com.fashionshop.catalog.listing.application.port.driven.ListingVariantPort;
import com.fashionshop.catalog.listing.application.port.driven.ProductSnapshotPort;
import com.fashionshop.catalog.listing.application.port.driving.RebuildListingUseCase;
import com.fashionshop.catalog.listing.domain.model.ListingPolicy;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategories;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Dựng lại toàn bộ bảng đọc trong một giao dịch: khách hoặc thấy bảng cũ, hoặc thấy bảng mới, không thấy bảng trống
 * giữa chừng.
 *
 * <p>Chưa phát {@code ListingRebuilt}: sự kiện đó mang {@code AuditableEvent} và {@code CacheTagsChanged} (02-catalog
 * mục 8), làm cùng lát có audit và controller quản trị (FS-40), như {@code ProductChanged} của product.
 */
@Service
class RebuildListingService implements RebuildListingUseCase {

    private final ProductSnapshotPort products;
    private final CategorySnapshotPort categories;
    private final ListingVariantPort listing;

    RebuildListingService(ProductSnapshotPort products, CategorySnapshotPort categories, ListingVariantPort listing) {
        this.products = products;
        this.categories = categories;
        this.listing = listing;
    }

    @Override
    @Transactional
    public ListingRebuildView execute(RebuildListingCommand command) {
        // Khoá trước khi đọc dữ liệu nguồn, để bản đọc được là bản mới nhất khi đã giữ khoá
        Map<VariantId, List<String>> inStockSizes = listing.lockAndFindInStockSizes();
        ListingPolicy policy = new ListingPolicy(VisibleCategories.from(categories.findVisible()));
        List<ListingVariant> rows = products.findAll().stream()
                .flatMap(product -> policy.rowsFor(product, inStockSizes).stream())
                .toList();
        listing.replaceAll(rows);
        return new ListingRebuildView(rows.size());
    }
}
