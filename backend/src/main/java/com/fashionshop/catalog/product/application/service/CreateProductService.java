package com.fashionshop.catalog.product.application.service;

import com.fashionshop.catalog.product.application.dto.CreateProductCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.port.driven.ProductRepositoryPort;
import com.fashionshop.catalog.product.application.port.driving.CreateProductUseCase;
import com.fashionshop.catalog.product.domain.model.ColorFamily;
import com.fashionshop.catalog.product.domain.model.Gender;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.CategoryId;
import com.fashionshop.catalog.product.domain.valueobject.NewVariant;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.domain.valueobject.SizeLabel;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantColor;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import com.fashionshop.common.domain.id.IdGenerator;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Tạo sản phẩm kèm màu và size (SRS-CAT-15, US-30). */
@Service
class CreateProductService implements CreateProductUseCase {

    /** Số lần sinh lại mã biến thể khi trùng. Xác suất trùng 5 lần liền với 887 triệu mã gần như bằng 0. */
    static final int MAX_CODE_ATTEMPTS = 5;

    private final ProductRepositoryPort products;
    private final DomainEventPublisher eventPublisher;
    private final IdGenerator ids;
    private final Clock clock;

    /**
     * Mã biến thể nằm trên URL công khai, không phải bí mật, nhưng {@code SecureRandom} tránh việc đoán được mã kế
     * tiếp từ vài mã đã thấy. Tạo ở đây chứ không inject: test không cần điều khiển giá trị ngẫu nhiên, chỉ cần port
     * giả trả "đã trùng" để thử nhánh sinh lại.
     */
    private final RandomGenerator random = new SecureRandom();

    CreateProductService(
            ProductRepositoryPort products, DomainEventPublisher eventPublisher, IdGenerator ids, Clock clock) {
        this.products = products;
        this.eventPublisher = eventPublisher;
        this.ids = ids;
        this.clock = clock;
    }

    @Override
    @Transactional
    public ProductView execute(CreateProductCommand command) {
        ProductDetails details = toDetails(command);
        List<NewVariant> variants = newVariants(command.variants());

        Product product =
                Product.create(new ProductId(ids.next()), details, variants, ids, clock.instant(), command.actor());
        int version = products.add(product);
        eventPublisher.publishAll(product.pullDomainEvents());
        return ProductViews.from(product, version);
    }

    private static ProductDetails toDetails(CreateProductCommand command) {
        @Nullable UUID sizeChartId = command.sizeChartId();
        return new ProductDetails(
                command.name(),
                command.description(),
                command.material(),
                command.care(),
                new CategoryId(command.primaryCategoryId()),
                command.secondaryCategoryIds().stream().map(CategoryId::new).collect(Collectors.toSet()),
                Gender.parse(command.gender()),
                sizeChartId == null ? null : new SizeChartId(sizeChartId));
    }

    private static NewVariant toNewVariant(CreateProductCommand.VariantInput input, VariantCode code) {
        return new NewVariant(
                code,
                new VariantColor(input.colorName(), ColorFamily.parse(input.colorFamily()), input.colorHex()),
                VariantPrice.of(input.price(), input.compareAtPrice()),
                input.sizes().stream().map(SizeLabel::new).toList());
    }

    private List<NewVariant> newVariants(List<CreateProductCommand.VariantInput> inputs) {
        Set<VariantCode> reserved = new HashSet<>();
        List<NewVariant> result = new ArrayList<>();
        for (CreateProductCommand.VariantInput input : inputs) {
            result.add(toNewVariant(input, nextFreeCode(reserved)));
        }
        return result;
    }

    /**
     * Sinh mã chưa có trong DB và chưa dùng cho màu khác của cùng request (SRS-CAT-04). Hai request tạo cùng lúc vẫn
     * có thể ra cùng mã giữa lúc kiểm và lúc chèn; khi đó {@code UNIQUE} của {@code variant.code} chặn và cả giao dịch
     * rollback. Xác suất quá nhỏ để đáng thêm khoá.
     */
    private VariantCode nextFreeCode(Set<VariantCode> reserved) {
        for (int attempt = 0; attempt < MAX_CODE_ATTEMPTS; attempt++) {
            VariantCode code = VariantCode.random(random);
            if (!reserved.contains(code) && !products.isVariantCodeTaken(code)) {
                reserved.add(code);
                return code;
            }
        }
        throw new IllegalStateException("Không sinh được mã biến thể chưa dùng sau " + MAX_CODE_ATTEMPTS + " lần");
    }
}
