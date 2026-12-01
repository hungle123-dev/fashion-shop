package com.fashionshop.catalog.product.application.port.driven;

import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import java.util.Optional;

/**
 * Đọc bảng size cho khách xem (SRS-CODE-17: truy vấn đọc trả thẳng {@code …View}, không nạp aggregate). Phía ghi
 * ({@code SizeChartRepositoryPort} và aggregate) làm ở FS-48.
 */
public interface SizeChartReadPort {

    Optional<SizeChartView> findById(SizeChartId id);
}
