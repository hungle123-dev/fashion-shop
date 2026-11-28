package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.valueobject.NewVariant;
import com.fashionshop.catalog.product.domain.valueobject.NewVariantImage;
import com.fashionshop.catalog.product.domain.valueobject.SizeLabel;
import com.fashionshop.catalog.product.domain.valueobject.SkuCode;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantColor;
import com.fashionshop.catalog.product.domain.valueobject.VariantId;
import com.fashionshop.catalog.product.domain.valueobject.VariantImageId;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.model.Entity;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Một màu của sản phẩm: có giá, ảnh, mã và trang riêng (02-catalog mục 1). Entity bên trong aggregate {@link Product}:
 * mọi thay đổi đi qua {@code Product}, nên các phương thức đổi trạng thái ở đây là package-private.
 */
public final class Variant extends Entity<VariantId> {

    private final VariantId id;
    private final VariantCode code;
    private final VariantColor color;
    private final VariantPrice price;
    private final VariantStatus status;
    private final int sortOrder;
    private List<VariantImage> images;
    private final List<Sku> skus;

    private Variant(
            VariantId id,
            VariantCode code,
            VariantColor color,
            VariantPrice price,
            VariantStatus status,
            int sortOrder,
            List<VariantImage> images,
            List<Sku> skus) {
        this.id = Objects.requireNonNull(id, "id");
        this.code = Objects.requireNonNull(code, "code");
        this.color = Objects.requireNonNull(color, "color");
        this.price = Objects.requireNonNull(price, "price");
        this.status = Objects.requireNonNull(status, "status");
        this.sortOrder = sortOrder;
        this.images = List.copyOf(images);
        this.skus = List.copyOf(skus);
    }

    /**
     * Màu mới luôn {@code ACTIVE}, chưa có ảnh (ảnh gắn sau qua kho ảnh, SRS-CAT-17). Mỗi size thành một SKU mã
     * {@code <MÃ>-<SIZE>} (SRS-CAT-04). Hai size ra cùng mã SKU thì từ chối, vì {@code sku.code} là {@code UNIQUE}.
     */
    static Variant create(VariantId id, NewVariant spec, int sortOrder, IdGenerator ids, Instant now) {
        List<Sku> skus = new ArrayList<>();
        Set<SkuCode> seenCodes = new HashSet<>();
        for (SizeLabel size : spec.sizes()) {
            SkuCode skuCode = SkuCode.of(spec.code(), size);
            if (!seenCodes.add(skuCode)) {
                throw new InvalidProductDataException(
                        "sizes",
                        "Size \"" + size.value() + "\" trùng với size khác của màu "
                                + spec.color().name());
            }
            skus.add(Sku.create(new SkuId(ids.next()), skuCode, size, skus.size(), now));
        }
        return new Variant(
                id, spec.code(), spec.color(), spec.price(), VariantStatus.ACTIVE, sortOrder, List.of(), skus);
    }

    /** Dựng lại từ lưu trữ, chỉ mapper gọi (SRS-CODE-10, ARCH-10). {@code images} đã theo thứ tự hiển thị. */
    public static Variant restore(
            VariantId id,
            VariantCode code,
            VariantColor color,
            VariantPrice price,
            VariantStatus status,
            int sortOrder,
            List<VariantImage> images,
            List<Sku> skus) {
        return new Variant(id, code, color, price, status, sortOrder, images, skus);
    }

    /** Thay toàn bộ danh sách ảnh theo thứ tự mới (kéo thả ở màn quản trị, 02-catalog mục 7). */
    void replaceImages(List<VariantImage> newImages) {
        this.images = List.copyOf(newImages);
    }

    /** Điều kiện của biến thể {@code ACTIVE} khi đưa sản phẩm về {@code ACTIVE} (SRS-CAT-16). */
    boolean isReadyToSell() {
        return !images.isEmpty() && !skus.isEmpty();
    }

    boolean isActive() {
        return status == VariantStatus.ACTIVE;
    }

    /** Sinh id cho từng ảnh mới. Tách ra để {@link Product} kiểm xong mọi thứ rồi mới đổi trạng thái. */
    static List<VariantImage> createImages(List<NewVariantImage> specs, IdGenerator ids) {
        return specs.stream()
                .map(spec -> VariantImage.create(new VariantImageId(ids.next()), spec))
                .toList();
    }

    @Override
    public VariantId id() {
        return id;
    }

    public VariantCode code() {
        return code;
    }

    public VariantColor color() {
        return color;
    }

    public VariantPrice price() {
        return price;
    }

    public VariantStatus status() {
        return status;
    }

    public int sortOrder() {
        return sortOrder;
    }

    /** Theo thứ tự hiển thị; ảnh đầu là ảnh đại diện. */
    public List<VariantImage> images() {
        return images;
    }

    /** Theo {@link Sku#sizeSort()}. */
    public List<Sku> skus() {
        return skus;
    }
}
