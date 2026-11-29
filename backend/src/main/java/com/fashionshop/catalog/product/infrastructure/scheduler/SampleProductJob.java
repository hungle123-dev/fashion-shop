package com.fashionshop.catalog.product.infrastructure.scheduler;

import com.fashionshop.catalog.category.application.port.driving.CategoryQueryUseCase;
import com.fashionshop.catalog.product.application.dto.ChangeProductStatusCommand;
import com.fashionshop.catalog.product.application.dto.CreateProductCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.dto.ReplaceVariantImagesCommand;
import com.fashionshop.catalog.product.application.dto.ReplaceVariantImagesCommand.ImageInput;
import com.fashionshop.catalog.product.application.port.driving.ChangeProductStatusUseCase;
import com.fashionshop.catalog.product.application.port.driving.CreateProductUseCase;
import com.fashionshop.catalog.product.application.port.driving.ProductQueryUseCase;
import com.fashionshop.catalog.product.application.port.driving.ReplaceVariantImagesUseCase;
import com.fashionshop.common.domain.valueobject.Actor;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Nạp sản phẩm mẫu khi khởi động ở profile {@code dev} (FS-13b), thay màn quản trị cho tới FS-40. Đi qua use case như
 * một người quản trị: tạo nháp → gắn ảnh từng màu → đưa về {@code ACTIVE}; nhờ vậy mỗi SKU phát {@code SkuCreated}
 * và inventory (FS-17) có dòng tồn kho cho dữ liệu mẫu.
 *
 * <p>Nằm ở {@code scheduler} vì chạy theo vòng đời ứng dụng, không theo request (SRS 12 mục 2.3). Là adapter phía vào
 * nên chỉ gọi port {@code driving}, kể cả của context {@code category} (luật 4, ARCH-18).
 *
 * <p>Đã có sản phẩm nào thì bỏ qua, để khởi động lại không nạp trùng. Mỗi use case một giao dịch: lỗi giữa chừng để lại
 * một phần dữ liệu, khi đó xoá dữ liệu dev ({@code docker compose down -v}) rồi chạy lại.
 */
@Component
@Profile("dev")
// Chạy trước các job dựng dữ liệu phái sinh từ sản phẩm (bảng đọc listing, @Order lớn hơn)
@Order(1)
class SampleProductJob implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SampleProductJob.class);

    /** Mô tả sản phẩm mẫu; {@code scripts/gen-sample-images.py} đọc cùng file để vẽ ảnh. */
    static final String SAMPLE_FILE = "sample/catalog-products.json";

    /** Ảnh mẫu là file tĩnh của storefront ({@code public/sample/}), khoá có tiền tố {@code sample/} (02-catalog). */
    static final String IMAGE_KEY_PREFIX = "sample/";

    static final int IMAGES_PER_VARIANT = 2;
    static final int IMAGE_WIDTH = 1200;
    static final int IMAGE_HEIGHT = 1600;

    private final ProductQueryUseCase productQuery;
    private final CreateProductUseCase createProduct;
    private final ReplaceVariantImagesUseCase replaceImages;
    private final ChangeProductStatusUseCase changeStatus;
    private final CategoryQueryUseCase categoryQuery;
    private final JsonMapper jsonMapper;

    SampleProductJob(
            ProductQueryUseCase productQuery,
            CreateProductUseCase createProduct,
            ReplaceVariantImagesUseCase replaceImages,
            ChangeProductStatusUseCase changeStatus,
            CategoryQueryUseCase categoryQuery,
            JsonMapper jsonMapper) {
        this.productQuery = productQuery;
        this.createProduct = createProduct;
        this.replaceImages = replaceImages;
        this.changeStatus = changeStatus;
        this.categoryQuery = categoryQuery;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (productQuery.hasAnyProduct()) {
            log.info("Đã có sản phẩm, bỏ qua dữ liệu mẫu");
            return;
        }
        List<SampleProduct> samples = readSamples();
        // Tìm đủ danh mục trước khi ghi gì: thiếu một cái thì dừng khi DB còn sạch, không để lại một nửa dữ liệu
        Map<String, UUID> categoryIds = categoryIds(samples);
        for (SampleProduct sample : samples) {
            load(sample, categoryIds);
        }
        log.info("Đã nạp {} sản phẩm mẫu", samples.size());
    }

    private List<SampleProduct> readSamples() throws IOException {
        try (InputStream in = new ClassPathResource(SAMPLE_FILE).getInputStream()) {
            return jsonMapper.readValue(in, new TypeReference<List<SampleProduct>>() {});
        }
    }

    private void load(SampleProduct sample, Map<String, UUID> categoryIds) {
        Actor system = Actor.system();
        ProductView product = createProduct.execute(new CreateProductCommand(
                sample.name(),
                sample.description(),
                sample.material(),
                sample.care(),
                categoryIds.get(sample.primaryCategory()),
                sample.secondaryCategories().stream().map(categoryIds::get).collect(Collectors.toSet()),
                sample.gender(),
                sample.sizeChartId(),
                sample.variants().stream().map(SampleProductJob::toInput).toList(),
                system));

        int version = product.version();
        // Use case trả màu theo đúng thứ tự gửi lên, nên ghép theo vị trí
        for (int i = 0; i < sample.variants().size(); i++) {
            SampleVariant variant = sample.variants().get(i);
            UUID variantId = product.variants().get(i).id();
            version = replaceImages
                    .execute(new ReplaceVariantImagesCommand(
                            product.id(), version, variantId, images(sample, variant), system))
                    .version();
        }
        changeStatus.execute(new ChangeProductStatusCommand(product.id(), version, "ACTIVE", system));
    }

    /**
     * Danh mục tìm theo path, vì có thể đã được tạo tay trước với id khác id trong SQL mẫu. Tính cả danh mục ẩn: gắn
     * sản phẩm vào danh mục ẩn là hợp lệ.
     */
    private Map<String, UUID> categoryIds(List<SampleProduct> samples) {
        Map<String, UUID> ids = new HashMap<>();
        for (SampleProduct sample : samples) {
            Stream.concat(Stream.of(sample.primaryCategory()), sample.secondaryCategories().stream())
                    .forEach(path -> ids.computeIfAbsent(path, this::categoryId));
        }
        return ids;
    }

    private UUID categoryId(String path) {
        return categoryQuery
                .findIdByPath(path)
                .orElseThrow(() -> new IllegalStateException("Không có danh mục mẫu " + path + " (db/sample)"));
    }

    private static CreateProductCommand.VariantInput toInput(SampleVariant variant) {
        return new CreateProductCommand.VariantInput(
                variant.colorName(),
                variant.colorFamily(),
                variant.colorHex(),
                variant.price(),
                variant.compareAtPrice(),
                variant.sizes());
    }

    /** {@code sample/<image>-1.webp}, {@code sample/<image>-2.webp}: đúng tên script vẽ ra. */
    private static List<ImageInput> images(SampleProduct sample, SampleVariant variant) {
        return IntStream.rangeClosed(1, IMAGES_PER_VARIANT)
                .mapToObj(n -> new ImageInput(
                        IMAGE_KEY_PREFIX + variant.image() + "-" + n + ".webp",
                        sample.name() + " màu " + variant.colorName() + ", ảnh " + n,
                        IMAGE_WIDTH,
                        IMAGE_HEIGHT))
                .toList();
    }

    /** Một dòng trong {@code catalog-products.json}. {@code shape} chỉ script vẽ ảnh dùng. */
    record SampleProduct(
            String name,
            String description,
            String material,
            String care,
            String primaryCategory,
            Set<String> secondaryCategories,
            String gender,
            @Nullable UUID sizeChartId,
            String shape,
            List<SampleVariant> variants) {}

    /** @param image tên gốc của ảnh, không đuôi, không số thứ tự */
    record SampleVariant(
            String colorName,
            String colorFamily,
            String colorHex,
            long price,
            @Nullable Long compareAtPrice,
            List<String> sizes,
            String image) {}
}
