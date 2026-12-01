package com.fashionshop.catalog.product.application.service;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.STAFF;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.application.dto.CreateProductCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.dto.VariantView;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.domain.event.SkuCreated;
import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import java.time.Clock;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class CreateProductServiceTest {

    private final FakeProductRepository products = new FakeProductRepository();
    private final RecordingPublisher publisher = new RecordingPublisher();
    private final CreateProductService service =
            new CreateProductService(products, publisher, new SequenceIds(), Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void US30_AC1_tao_san_pham_luu_mot_lan_va_phat_sku_created_sau_khi_luu() {
        ProductView view = service.execute(command(variant("Đen", 199_000L, 250_000L, "S", "M")));

        assertThat(products.added).hasSize(1);
        assertThat(view.status()).isEqualTo("DRAFT");
        assertThat(view.slug()).isEqualTo("ao-thun-chay-bo");
        assertThat(view.version()).isZero();
        VariantView variant = view.variants().getFirst();
        assertThat(variant.code()).matches("[23456789abcdefghjkmnpqrstuvwxyz]{6}");
        assertThat(variant.discountPercent()).isEqualTo(20);
        assertThat(variant.skus())
                .extracting(sku -> sku.code())
                .containsExactly(
                        variant.code().toUpperCase() + "-S", variant.code().toUpperCase() + "-M");
        assertThat(publisher.published).hasSize(2).allMatch(SkuCreated.class::isInstance);
        assertThat(publisher.publishedAfterAddCount).isEqualTo(1);
    }

    @Test
    void ma_bien_the_da_co_trong_database_thi_sinh_lai() {
        products.takenAnswers = 2; // hai mã đầu "đã có", mã thứ ba dùng được

        service.execute(command(variant("Đen", 199_000L, null, "S")));

        assertThat(products.checkedCodes).hasSize(3);
        assertThat(products.added.getFirst().variants().getFirst().code()).isEqualTo(products.checkedCodes.getLast());
    }

    @Test
    void sinh_trung_qua_so_lan_cho_phep_thi_dung() {
        products.takenAnswers = CreateProductService.MAX_CODE_ATTEMPTS;

        assertThatIllegalStateException().isThrownBy(() -> service.execute(command(variant("Đen", 199_000L, null))));
        assertThat(products.added).isEmpty();
        assertThat(publisher.published).isEmpty();
    }

    @Test
    void US30_AC2_gia_so_sanh_khong_lon_hon_gia_ban_thi_khong_luu() {
        assertThatThrownBy(() -> service.execute(command(variant("Đen", 199_000L, 199_000L, "S"))))
                .isInstanceOf(InvalidProductDataException.class);
        assertThat(products.added).isEmpty();
        assertThat(publisher.published).isEmpty();
    }

    private static CreateProductCommand command(CreateProductCommand.VariantInput... variants) {
        return new CreateProductCommand(
                "Áo thun chạy bộ",
                "",
                "100% cotton",
                "",
                uuid(1),
                Set.of(uuid(2)),
                "men",
                null,
                List.of(variants),
                STAFF);
    }

    private static CreateProductCommand.VariantInput variant(
            String colorName, long price, @Nullable Long compareAtPrice, String... sizes) {
        return new CreateProductCommand.VariantInput(
                colorName, "BLACK", "#111111", price, compareAtPrice, List.of(sizes));
    }

    /** Port giả viết tay (SRS-CODE-33): ghi lại sản phẩm đã thêm và các mã đã hỏi. */
    private final class FakeProductRepository implements ProductRepositoryPort {

        final List<Product> added = new ArrayList<>();
        final List<VariantCode> checkedCodes = new ArrayList<>();
        int takenAnswers;

        @Override
        public int add(Product product) {
            added.add(product);
            return 0;
        }

        @Override
        public int update(Product product) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Product> findById(ProductId id) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Product> findAll() {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<Product> findBySkuIds(Set<SkuId> skuIds) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<SkuId> findAllSkuIds() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<Product> findByVariantCode(VariantCode code) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean existsAny() {
            return !added.isEmpty();
        }

        @Override
        public boolean isVariantCodeTaken(VariantCode code) {
            checkedCodes.add(code);
            return takenAnswers-- > 0;
        }
    }

    /** Ghi lại sự kiện, và số sản phẩm đã lưu lúc phát: phải phát sau khi lưu (SRS-CODE-30). */
    private final class RecordingPublisher implements DomainEventPublisher {

        final List<DomainEvent> published = new ArrayList<>();
        int publishedAfterAddCount = -1;

        @Override
        public void publish(DomainEvent event) {
            publishAll(List.of(event));
        }

        @Override
        public void publishAll(Collection<? extends DomainEvent> events) {
            publishedAfterAddCount = products.added.size();
            published.addAll(events);
        }
    }
}
