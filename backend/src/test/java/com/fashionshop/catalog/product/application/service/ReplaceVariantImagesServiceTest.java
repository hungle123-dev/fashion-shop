package com.fashionshop.catalog.product.application.service;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.STAFF;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.application.dto.ReplaceVariantImagesCommand;
import com.fashionshop.catalog.product.application.dto.ReplaceVariantImagesCommand.ImageInput;
import com.fashionshop.catalog.product.domain.exception.ProductVersionMismatchException;
import com.fashionshop.catalog.product.domain.exception.VariantNotFoundException;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.VariantImage;
import com.fashionshop.catalog.product.fixtures.InMemoryProducts;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ReplaceVariantImagesServiceTest {

    private final SequenceIds ids = new SequenceIds();
    private final Product product = aDraftProduct(ids);
    private final InMemoryProducts products = new InMemoryProducts().with(product);
    private final ReplaceVariantImagesService service =
            new ReplaceVariantImagesService(products, NO_EVENTS, ids, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void US30_AC3_luu_anh_theo_dung_thu_tu_gui_len() {
        service.execute(command(0, variantId(), image("b.webp"), image("a.webp")));

        assertThat(products.updated).containsExactly(product);
        assertThat(product.variants().getFirst().images())
                .extracting(VariantImage::storageKey)
                .containsExactly("b.webp", "a.webp");
    }

    @Test
    void SRS_GEN_12_version_cu_thi_bao_412_va_khong_luu() {
        assertThatThrownBy(() -> service.execute(command(5, variantId(), image("a.webp"))))
                .isInstanceOf(ProductVersionMismatchException.class);
        assertThat(products.updated).isEmpty();
    }

    @Test
    void bien_the_khong_thuoc_san_pham_thi_bao_404() {
        assertThatThrownBy(() -> service.execute(command(0, uuid(888), image("a.webp"))))
                .isInstanceOf(VariantNotFoundException.class);
        assertThat(products.updated).isEmpty();
    }

    private UUID variantId() {
        return product.variants().getFirst().id().value();
    }

    private ReplaceVariantImagesCommand command(int expectedVersion, UUID variantId, ImageInput... images) {
        return new ReplaceVariantImagesCommand(
                product.id().value(), expectedVersion, variantId, List.of(images), STAFF);
    }

    private static ImageInput image(String storageKey) {
        return new ImageInput(storageKey, "Áo thun đen", 1200, 1600);
    }

    private static final DomainEventPublisher NO_EVENTS = new DomainEventPublisher() {
        @Override
        public void publish(DomainEvent event) {}

        @Override
        public void publishAll(Collection<? extends DomainEvent> events) {}
    };
}
