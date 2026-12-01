package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.catalog.listing.domain.model.ProductStatus;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Sản phẩm theo cách trang chi tiết biến thể cần (SRS-CAT-13), chép từ context product qua adapter. Khác
 * {@link ProductSnapshot} (dựng bảng đọc) ở chỗ có mô tả, mọi ảnh, SKU, mã màu và đủ ba trạng thái.
 *
 * @param description HTML đã lọc lúc ghi (SRS-GEN-26)
 * @param gender {@code MEN}, {@code WOMEN}, {@code KIDS}, {@code UNISEX}
 * @param variants theo thứ tự hiển thị
 */
public record ProductDetailSnapshot(
        ProductId id,
        String name,
        ProductStatus status,
        String description,
        String material,
        String care,
        String gender,
        CategoryId primaryCategoryId,
        List<VariantDetailSnapshot> variants)
        implements ValueObject {

    public ProductDetailSnapshot {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(material, "material");
        Objects.requireNonNull(care, "care");
        Objects.requireNonNull(gender, "gender");
        Objects.requireNonNull(primaryCategoryId, "primaryCategoryId");
        variants = List.copyOf(variants);
    }

    /**
     * Biến thể có mã này nếu trang của nó mở được (SRS-CAT-02): sản phẩm {@code ACTIVE} hoặc {@code DISCONTINUED} và
     * biến thể có ảnh. Nháp thì khách không được thấy; chưa có ảnh thì trang chưa sẵn sàng. Không xét danh mục: trang
     * ngừng bán hay danh mục bị ẩn vẫn mở để link đã chia sẻ, đã được Google lưu không gãy.
     */
    public Optional<VariantDetailSnapshot> openableVariant(VariantCode code) {
        if (status == ProductStatus.DRAFT) {
            return Optional.empty();
        }
        return variants.stream()
                .filter(variant -> variant.code().equals(code.value()) && variant.hasImage())
                .findFirst();
    }
}
