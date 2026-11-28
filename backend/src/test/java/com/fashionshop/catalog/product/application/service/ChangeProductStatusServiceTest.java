package com.fashionshop.catalog.product.application.service;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.STAFF;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.application.dto.ChangeProductStatusCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.exception.ProductNotFoundException;
import com.fashionshop.catalog.product.domain.exception.ProductVersionMismatchException;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.fixtures.InMemoryProducts;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChangeProductStatusServiceTest {

    private static final Clock CLOCK = Clock.fixed(NOW.plusSeconds(3_600), ZoneOffset.UTC);

    private final SequenceIds ids = new SequenceIds();
    private final Product product = aProductWithImage();
    private final InMemoryProducts products = new InMemoryProducts().with(product);
    private final ChangeProductStatusService service = new ChangeProductStatusService(products, NO_EVENTS, CLOCK);

    @Test
    void US31_dua_ve_active_luu_lai_va_tra_version_moi() {
        ProductView view = service.execute(command(0, "active"));

        assertThat(view.status()).isEqualTo("ACTIVE");
        assertThat(view.version()).isEqualTo(1);
        assertThat(products.updated).containsExactly(product);
        assertThat(product.launchedAt()).isEqualTo(CLOCK.instant());
    }

    @Test
    void SRS_GEN_12_version_cu_thi_bao_412_va_khong_luu() {
        assertThatThrownBy(() -> service.execute(command(3, "ACTIVE")))
                .isInstanceOf(ProductVersionMismatchException.class);
        assertThat(products.updated).isEmpty();
        assertThat(product.status()).isEqualTo(ProductStatus.DRAFT);
    }

    @Test
    void khong_co_san_pham_thi_bao_404() {
        ChangeProductStatusCommand command = new ChangeProductStatusCommand(uuid(777), 0, "ACTIVE", STAFF);

        assertThatThrownBy(() -> service.execute(command)).isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void trang_thai_la_bao_loi_truong_status() {
        assertThatThrownBy(() -> service.execute(command(0, "ARCHIVED")))
                .isInstanceOfSatisfying(
                        InvalidProductDataException.class,
                        e -> assertThat(e.fieldErrors().getFirst().field()).isEqualTo("status"));
    }

    private ChangeProductStatusCommand command(int expectedVersion, String status) {
        return new ChangeProductStatusCommand(product.id().value(), expectedVersion, status, STAFF);
    }

    private Product aProductWithImage() {
        Product draft = aDraftProduct(ids);
        draft.replaceVariantImages(draft.variants().getFirst().id(), List.of(anImage("a.webp")), ids, NOW);
        return draft;
    }

    private static final DomainEventPublisher NO_EVENTS = new DomainEventPublisher() {
        @Override
        public void publish(DomainEvent event) {}

        @Override
        public void publishAll(Collection<? extends DomainEvent> events) {}
    };
}
