package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.ChangeProductStatusCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driving.ChangeProductStatusUseCase;
import com.fashionshop.catalog.product.domain.exception.ProductNotFoundException;
import com.fashionshop.catalog.product.domain.exception.ProductVersionMismatchException;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import java.time.Clock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Đổi trạng thái sản phẩm (SRS-CAT-16, US-31). */
@Service
class ChangeProductStatusService implements ChangeProductStatusUseCase {

    private final ProductRepositoryPort products;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    ChangeProductStatusService(ProductRepositoryPort products, DomainEventPublisher eventPublisher, Clock clock) {
        this.products = products;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProductView execute(ChangeProductStatusCommand command) {
        ProductStatus target = ProductStatus.parse(command.status());
        ProductId id = new ProductId(command.productId());
        Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        if (product.version() != command.expectedVersion()) {
            throw new ProductVersionMismatchException(command.expectedVersion(), product.version());
        }

        product.changeStatus(target, clock.instant());

        int version = products.update(product);
        // Chưa có sự kiện nào (ProductChanged làm cùng audit); giữ đúng khuôn để thêm sự kiện không phải sửa service
        eventPublisher.publishAll(product.pullDomainEvents());
        return ProductViews.from(product, version);
    }
}
