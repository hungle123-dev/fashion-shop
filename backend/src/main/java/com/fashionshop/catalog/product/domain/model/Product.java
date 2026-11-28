package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.event.SkuCreated;
import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.exception.InvalidProductStatusTransitionException;
import com.fashionshop.catalog.product.domain.exception.ProductMissingImageException;
import com.fashionshop.catalog.product.domain.exception.VariantNotFoundException;
import com.fashionshop.catalog.product.domain.valueobject.NewVariant;
import com.fashionshop.catalog.product.domain.valueobject.NewVariantImage;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.ProductSlug;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantId;
import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.model.AggregateRoot;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.jspecify.annotations.Nullable;

/**
 * Sản phẩm (mẫu): gốc của aggregate gồm biến thể (màu), ảnh, SKU (size) (02-catalog mục 1). Mọi thay đổi biến thể, ảnh,
 * SKU đi qua đây, để luật cần nhìn cả sản phẩm (màu không trùng, điều kiện về {@code ACTIVE}) kiểm được ở một chỗ.
 *
 * <p>Chưa phát {@code ProductChanged}: sự kiện đó phải mang {@code AuditableEvent} và {@code CacheTagsChanged}
 * (02-catalog mục 8), làm cùng lát có audit và làm mới cache.
 */
public final class Product extends AggregateRoot<ProductId> {

    private final ProductId id;
    private final ProductDetails details;
    private final ProductSlug slug;
    private ProductStatus status;
    private boolean everPublished;
    private @Nullable Instant launchedAt;
    private final int version;
    private final Instant createdAt;
    private Instant updatedAt;
    private final List<Variant> variants;

    private Product(
            ProductId id,
            ProductDetails details,
            ProductSlug slug,
            ProductStatus status,
            boolean everPublished,
            @Nullable Instant launchedAt,
            int version,
            Instant createdAt,
            Instant updatedAt,
            List<Variant> variants) {
        this.id = Objects.requireNonNull(id, "id");
        this.details = Objects.requireNonNull(details, "details");
        this.slug = Objects.requireNonNull(slug, "slug");
        this.status = Objects.requireNonNull(status, "status");
        this.everPublished = everPublished;
        this.launchedAt = launchedAt;
        this.version = version;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
        this.variants = List.copyOf(variants);
    }

    /**
     * Tạo sản phẩm {@code DRAFT} kèm màu và size trong một lần (SRS-CAT-15). Mỗi SKU phát một {@code SkuCreated}
     * (US-30 #1). Chưa đòi có màu hay size: sản phẩm nháp được thiếu, luật đủ màu, đủ ảnh, đủ size kiểm khi về
     * {@code ACTIVE} (SRS-CAT-16).
     *
     * @param ids sinh id cho biến thể, SKU, sự kiện
     */
    public static Product create(
            ProductId id,
            ProductDetails details,
            List<NewVariant> newVariants,
            IdGenerator ids,
            Instant now,
            Actor actor) {
        ensureNoDuplicateColorOrCode(newVariants);
        List<Variant> variants = new ArrayList<>();
        for (NewVariant spec : newVariants) {
            variants.add(Variant.create(new VariantId(ids.next()), spec, variants.size(), ids, now));
        }
        Product product = new Product(
                id,
                details,
                ProductSlug.fromName(details.name()),
                ProductStatus.DRAFT,
                false,
                null,
                0,
                now,
                now,
                variants);
        for (Variant variant : variants) {
            for (Sku sku : variant.skus()) {
                product.registerEvent(new SkuCreated(
                        ids.next(), now, actor, sku.id().value(), sku.code().value()));
            }
        }
        return product;
    }

    /** Dựng lại từ lưu trữ, chỉ mapper gọi (SRS-CODE-10, ARCH-10). {@code variants} đã theo {@code sortOrder}. */
    public static Product restore(
            ProductId id,
            ProductDetails details,
            ProductSlug slug,
            ProductStatus status,
            boolean everPublished,
            @Nullable Instant launchedAt,
            int version,
            Instant createdAt,
            Instant updatedAt,
            List<Variant> variants) {
        return new Product(
                id, details, slug, status, everPublished, launchedAt, version, createdAt, updatedAt, variants);
    }

    /**
     * Đổi trạng thái theo bảng SRS-CAT-16 (US-31). Đổi sang đúng trạng thái đang có thì không làm gì, để bấm lại nút
     * không báo lỗi.
     *
     * <ul>
     *   <li>Về {@code ACTIVE} (từ {@code DRAFT} hoặc {@code DISCONTINUED}): cần ít nhất một biến thể {@code ACTIVE}, mỗi
     *       biến thể {@code ACTIVE} có ảnh và có SKU. Lần đầu thì đặt {@code launchedAt}, {@code everPublished}.
     *   <li>Về {@code DISCONTINUED}: chỉ từ {@code ACTIVE}; bảng SRS không có {@code DRAFT → DISCONTINUED}.
     *   <li>Về {@code DRAFT}: bị chặn khi đã từng {@code ACTIVE}, vì link đã công khai.
     * </ul>
     */
    public void changeStatus(ProductStatus target, Instant now) {
        if (target == status) {
            return;
        }
        switch (target) {
            case ACTIVE -> ensureReadyToSell();
            case DISCONTINUED -> {
                if (status == ProductStatus.DRAFT) {
                    throw new InvalidProductStatusTransitionException(status, target);
                }
            }
            case DRAFT -> {
                if (everPublished) {
                    throw new InvalidProductStatusTransitionException(status, target);
                }
            }
        }
        if (target == ProductStatus.ACTIVE && !everPublished) {
            everPublished = true;
            launchedAt = now;
        }
        status = target;
        updatedAt = now;
    }

    /**
     * Thay toàn bộ ảnh của một biến thể theo thứ tự mới (02-catalog mục 7, {@code PUT …/images}). Mỗi ảnh nhận id
     * mới; giữ id ảnh cũ ({@code imageId} trong request) làm ở lát quản trị, khi có kho ảnh ({@code common.media}).
     */
    public void replaceVariantImages(VariantId variantId, List<NewVariantImage> images, IdGenerator ids, Instant now) {
        Variant variant = variants.stream()
                .filter(candidate -> candidate.id().equals(variantId))
                .findFirst()
                .orElseThrow(() -> new VariantNotFoundException(variantId));
        variant.replaceImages(Variant.createImages(images, ids));
        updatedAt = now;
    }

    private void ensureReadyToSell() {
        List<Variant> activeVariants =
                variants.stream().filter(Variant::isActive).toList();
        if (activeVariants.isEmpty()) {
            throw new ProductMissingImageException("Sản phẩm cần ít nhất một màu đang bán.");
        }
        for (Variant variant : activeVariants) {
            if (!variant.isReadyToSell()) {
                throw new ProductMissingImageException(
                        "Màu " + variant.color().name() + " cần ít nhất một ảnh và một size.");
            }
        }
    }

    /** Tên màu trùng thì khách không phân biệt được hai ô màu; cột có {@code UNIQUE (product_id, color_name)}. */
    private static void ensureNoDuplicateColorOrCode(List<NewVariant> newVariants) {
        Set<String> colorNames = new HashSet<>();
        Set<VariantCode> codes = new HashSet<>();
        for (NewVariant spec : newVariants) {
            if (!colorNames.add(spec.color().name())) {
                throw new InvalidProductDataException(
                        "colorName", "Màu " + spec.color().name() + " bị trùng.");
            }
            // Mã do service sinh; trùng ở đây là lỗi lập trình, không phải lỗi nhập liệu
            if (!codes.add(spec.code())) {
                throw new IllegalArgumentException(
                        "Mã biến thể trùng: " + spec.code().value());
            }
        }
    }

    @Override
    public ProductId id() {
        return id;
    }

    public ProductDetails details() {
        return details;
    }

    public ProductSlug slug() {
        return slug;
    }

    public ProductStatus status() {
        return status;
    }

    /** Đã từng {@code ACTIVE}: không về {@code DRAFT}, không xoá được nữa (SRS-CAT-15, 16). */
    public boolean everPublished() {
        return everPublished;
    }

    /** Lần đầu {@code ACTIVE}, dùng sắp xếp "Mới nhất"; null khi chưa bán bao giờ. */
    public @Nullable Instant launchedAt() {
        return launchedAt;
    }

    /** Version lúc nạp (SRS-CODE-24); version sau khi lưu là giá trị port trả về. */
    public int version() {
        return version;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public Instant updatedAt() {
        return updatedAt;
    }

    /** Theo thứ tự hiển thị. */
    public List<Variant> variants() {
        return variants;
    }
}
