package com.fashionshop.catalog.listing.application.port.driven;

import com.fashionshop.catalog.listing.domain.valueobject.ProductDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantCode;
import java.util.Optional;

/** Chi tiết sản phẩm cho trang biến thể, lấy từ context product (SRS-CODE-37). */
public interface ProductDetailPort {

    /** Sản phẩm chứa biến thể có mã này, mọi trạng thái; luật trang mở được do domain listing áp. */
    Optional<ProductDetailSnapshot> findByVariantCode(VariantCode code);
}
