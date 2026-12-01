package com.fashionshop.catalog.listing.domain.valueobject;

import com.fashionshop.catalog.listing.domain.model.ProductStatus;
import com.fashionshop.common.domain.model.ValueObject;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * Sản phẩm theo cách trang chi tiết biến thể cần (SRS-CAT-13), chép từ context product qua adapter. Khác
 * {@link ProductSnapshot} (dựng bảng đọc) ở chỗ có mô tả, mọi ảnh, SKU, mã màu và đủ ba trạng thái.
 *
 * @param description HTML đã lọc lúc ghi (SRS-GEN-26)
 * @param gender {@code MEN}, {@code WOMEN}, {@code KIDS}, {@code UNISEX}
 * @param sizeChart bảng size đang gắn, {@code null} khi chưa gắn (US-09 #2)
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
        @Nullable SizeChart sizeChart,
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

    /**
     * Bảng size chỉ để hiển thị, listing không áp luật gì lên nó (luật lúc ghi ở product, SRS-CAT-18).
     *
     * @param columns tiêu đề cột, cột đầu là size
     * @param rows mỗi dòng một size
     */
    public record SizeChart(String name, List<String> columns, List<List<String>> rows) implements ValueObject {

        public SizeChart {
            Objects.requireNonNull(name, "name");
            columns = List.copyOf(columns);
            rows = rows.stream().<List<String>>map(List::copyOf).toList();
        }
    }
}
