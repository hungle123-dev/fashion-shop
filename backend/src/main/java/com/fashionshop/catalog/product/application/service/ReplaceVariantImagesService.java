package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.dto.ReplaceVariantImagesCommand;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driving.ReplaceVariantImagesUseCase;
import com.fashionshop.catalog.product.domain.exception.ProductNotFoundException;
import com.fashionshop.catalog.product.domain.exception.ProductVersionMismatchException;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.NewVariantImage;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.VariantId;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import com.fashionshop.common.domain.id.IdGenerator;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Thay ảnh của một màu (02-catalog mục 7, US-30 #3). */
@Service
class ReplaceVariantImagesService implements ReplaceVariantImagesUseCase {

    private final ProductRepositoryPort products;
    private final DomainEventPublisher eventPublisher;
    private final IdGenerator ids;
    private final Clock clock;

    ReplaceVariantImagesService(
            ProductRepositoryPort products, DomainEventPublisher eventPublisher, IdGenerator ids, Clock clock) {
        this.products = products;
        this.eventPublisher = eventPublisher;
        this.ids = ids;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProductView execute(ReplaceVariantImagesCommand command) {
        List<NewVariantImage> images = command.images().stream()
                .map(ReplaceVariantImagesService::toNewImage)
                .toList();
        ProductId id = new ProductId(command.productId());
        Product product = products.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        if (product.version() != command.expectedVersion()) {
            throw new ProductVersionMismatchException(command.expectedVersion(), product.version());
        }

        product.replaceVariantImages(new VariantId(command.variantId()), images, ids, clock.instant());

        int version = products.update(product);
        // Chưa có sự kiện nào (ProductChanged làm cùng audit); giữ đúng khuôn để thêm sự kiện không phải sửa service
        eventPublisher.publishAll(product.pullDomainEvents());
        return ProductViews.from(product, version);
    }

    private static NewVariantImage toNewImage(ReplaceVariantImagesCommand.ImageInput input) {
        return new NewVariantImage(input.storageKey(), input.alt(), input.width(), input.height());
    }
}
