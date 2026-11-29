package com.fashionshop.catalog.listing.application.port.driving;

import com.fashionshop.catalog.listing.application.dto.ListingRebuildView;
import com.fashionshop.catalog.listing.application.dto.RebuildListingCommand;
import com.fashionshop.common.domain.usecase.UseCase;

/**
 * Dựng lại toàn bộ {@code catalog.listing_variant} từ dữ liệu catalog; {@code in_stock_sizes} tính từ
 * {@code catalog.sku_stock_state} (SRS-CAT-10). Lát FS-14 gọi từ dữ liệu mẫu dev; controller quản trị dùng lại khi có đăng nhập quản trị (FS-40).
 */
public interface RebuildListingUseCase extends UseCase<RebuildListingCommand, ListingRebuildView> {}
