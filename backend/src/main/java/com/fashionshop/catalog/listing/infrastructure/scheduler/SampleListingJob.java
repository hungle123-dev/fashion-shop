package com.fashionshop.catalog.listing.infrastructure.scheduler;

import com.fashionshop.catalog.listing.application.dto.RebuildListingCommand;
import com.fashionshop.catalog.listing.application.port.driving.RebuildListingUseCase;
import com.fashionshop.common.domain.valueobject.Actor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Dựng lại bảng đọc mỗi lần khởi động ở profile {@code dev} (FS-14), thay lệnh quản trị cho tới FS-40.
 *
 * <p>Chạy <b>mọi lần</b>, không chỉ khi vừa nạp sản phẩm mẫu: DB dev đã có sản phẩm từ trước FS-14 thì
 * {@code SampleProductJob} bỏ qua, nếu gắn vào đó thì bảng đọc không bao giờ được dựng. Dựng lại tính
 * {@code in_stock_sizes} từ {@code sku_stock_state} nên chạy lặp không mất gì.
 *
 * <p>{@code @Order} lớn hơn {@code SampleProductJob} để chạy sau khi sản phẩm mẫu đã nạp. Không gọi từ
 * {@code SampleProductJob}: product gọi listing sẽ thành vòng phụ thuộc với chiều {@code listing → product} (ARCH-20).
 */
@Component
@Profile("dev")
@Order(SampleListingJob.ORDER)
class SampleListingJob implements ApplicationRunner {

    /** Sau {@code SampleProductJob} ({@code @Order(1)}). */
    static final int ORDER = 2;

    private static final Logger log = LoggerFactory.getLogger(SampleListingJob.class);

    private final RebuildListingUseCase rebuildListing;

    SampleListingJob(RebuildListingUseCase rebuildListing) {
        this.rebuildListing = rebuildListing;
    }

    @Override
    public void run(ApplicationArguments args) {
        int count = rebuildListing
                .execute(new RebuildListingCommand(Actor.system()))
                .variantCount();
        log.info("Đã dựng lại bảng đọc listing_variant: {} biến thể", count);
    }
}
