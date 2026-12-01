package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.ProductDetailView;
import com.fashionshop.catalog.product.application.dto.ProductListingView;
import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driven.SizeChartReadPort;
import com.fashionshop.catalog.product.application.port.driving.ProductQueryUseCase;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ProductQueryService implements ProductQueryUseCase {

    private final ProductRepositoryPort products;
    private final SizeChartReadPort sizeCharts;

    ProductQueryService(ProductRepositoryPort products, SizeChartReadPort sizeCharts) {
        this.products = products;
        this.sizeCharts = sizeCharts;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasAnyProduct() {
        return products.existsAny();
    }

    /**
     * Nạp aggregate thay vì viết {@code …ReadPort} riêng (SRS-CODE-17): đây là lệnh dựng lại hiếm khi chạy, không phải
     * truy vấn của khách, và dùng lại được mapper cùng {@code VariantPath} của domain.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProductListingView> findAllForListing() {
        return products.findAll().stream().map(ProductViews::forListing).toList();
    }

    /**
     * Kèm bảng size đang gắn (US-09). Sản phẩm chưa gắn thì không hỏi DB. Id có mà không tìm thấy bảng (khoá ngoại
     * {@code size_chart_id} không cho xảy ra) cũng coi như chưa gắn, trang vẫn mở.
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<ProductDetailView> findByVariantCode(String variantCode) {
        return VariantCode.parse(variantCode)
                .flatMap(products::findByVariantCode)
                .map(product -> ProductViews.detail(product, sizeChartOf(product)));
    }

    private @Nullable SizeChartView sizeChartOf(Product product) {
        SizeChartId id = product.details().sizeChartId();
        return id == null ? null : sizeCharts.findById(id).orElse(null);
    }
}
