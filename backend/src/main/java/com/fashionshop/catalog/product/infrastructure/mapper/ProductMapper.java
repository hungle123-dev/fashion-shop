package com.fashionshop.catalog.product.infrastructure.mapper;

import com.fashionshop.catalog.product.domain.model.ColorFamily;
import com.fashionshop.catalog.product.domain.model.Gender;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.model.Sku;
import com.fashionshop.catalog.product.domain.model.Variant;
import com.fashionshop.catalog.product.domain.model.VariantImage;
import com.fashionshop.catalog.product.domain.model.VariantStatus;
import com.fashionshop.catalog.product.domain.valueobject.CategoryId;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.ProductSlug;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.domain.valueobject.SizeLabel;
import com.fashionshop.catalog.product.domain.valueobject.SkuCode;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantColor;
import com.fashionshop.catalog.product.domain.valueobject.VariantId;
import com.fashionshop.catalog.product.domain.valueobject.VariantImageId;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.catalog.product.infrastructure.persistence.entity.ProductCategoryJdbcEntity;
import com.fashionshop.catalog.product.infrastructure.persistence.entity.ProductJdbcEntity;
import com.fashionshop.catalog.product.infrastructure.persistence.entity.SkuJdbcEntity;
import com.fashionshop.catalog.product.infrastructure.persistence.entity.VariantImageJdbcEntity;
import com.fashionshop.catalog.product.infrastructure.persistence.entity.VariantJdbcEntity;
import com.fashionshop.common.domain.valueobject.Money;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Đổi qua lại giữa {@link Product} và cây bản ghi {@link ProductJdbcEntity} (SRS-CODE-27). Thứ tự ảnh, màu, size nằm
 * trong cột ({@code sort_order}, {@code size_sort}); bảng con đọc ra là {@code Set} không thứ tự, nên {@code toDomain}
 * sắp lại theo các cột đó.
 */
public final class ProductMapper {

    private ProductMapper() {}

    public static ProductJdbcEntity toEntity(Product product) {
        ProductDetails details = product.details();
        return new ProductJdbcEntity(
                product.id().value(),
                details.name(),
                product.slug().value(),
                details.description(),
                details.material(),
                details.care(),
                details.primaryCategoryId().value(),
                details.gender().name(),
                details.sizeChartId() == null ? null : details.sizeChartId().value(),
                product.status().name(),
                product.everPublished(),
                product.launchedAt(),
                product.version(),
                product.createdAt(),
                product.updatedAt(),
                details.secondaryCategoryIds().stream()
                        .map(categoryId -> new ProductCategoryJdbcEntity(categoryId.value()))
                        .collect(Collectors.toSet()),
                product.variants().stream().map(ProductMapper::toEntity).collect(Collectors.toSet()));
    }

    public static Product toDomain(ProductJdbcEntity entity) {
        ProductDetails details = new ProductDetails(
                entity.name(),
                entity.description(),
                entity.material(),
                entity.care(),
                new CategoryId(entity.primaryCategoryId()),
                entity.secondaryCategories().stream()
                        .map(row -> new CategoryId(row.categoryId()))
                        .collect(Collectors.toSet()),
                Gender.valueOf(entity.gender()),
                entity.sizeChartId() == null ? null : new SizeChartId(entity.sizeChartId()));
        return Product.restore(
                new ProductId(entity.id()),
                details,
                new ProductSlug(entity.slug()),
                ProductStatus.valueOf(entity.status()),
                entity.everPublished(),
                entity.launchedAt(),
                entity.version(),
                entity.createdAt(),
                entity.updatedAt(),
                entity.variants().stream()
                        .sorted(Comparator.comparingInt(VariantJdbcEntity::sortOrder))
                        .map(ProductMapper::toDomain)
                        .toList());
    }

    private static VariantJdbcEntity toEntity(Variant variant) {
        VariantPrice price = variant.price();
        Money compareAtPrice = price.compareAtPrice();
        List<VariantImage> images = variant.images();
        Set<VariantImageJdbcEntity> imageRows = IntStream.range(0, images.size())
                .mapToObj(position -> toEntity(images.get(position), position))
                .collect(Collectors.toSet());
        return new VariantJdbcEntity(
                variant.id().value(),
                variant.code().value(),
                variant.color().name(),
                variant.color().family().name(),
                variant.color().hex(),
                price.price().amount(),
                compareAtPrice == null ? null : compareAtPrice.amount(),
                variant.status().name(),
                variant.sortOrder(),
                imageRows,
                variant.skus().stream().map(ProductMapper::toEntity).collect(Collectors.toSet()));
    }

    private static Variant toDomain(VariantJdbcEntity entity) {
        return Variant.restore(
                new VariantId(entity.id()),
                new VariantCode(entity.code()),
                new VariantColor(entity.colorName(), ColorFamily.valueOf(entity.colorFamily()), entity.colorHex()),
                new VariantPrice(
                        Money.of(entity.price()),
                        entity.compareAtPrice() == null ? null : Money.of(entity.compareAtPrice())),
                VariantStatus.valueOf(entity.status()),
                entity.sortOrder(),
                entity.images().stream()
                        .sorted(Comparator.comparingInt(VariantImageJdbcEntity::sortOrder))
                        .map(row -> VariantImage.restore(
                                new VariantImageId(row.id()), row.storageKey(), row.alt(), row.width(), row.height()))
                        .toList(),
                entity.skus().stream()
                        .sorted(Comparator.comparingInt(SkuJdbcEntity::sizeSort))
                        .map(row -> Sku.restore(
                                new SkuId(row.id()),
                                new SkuCode(row.code()),
                                new SizeLabel(row.sizeLabel()),
                                row.sizeSort(),
                                row.createdAt()))
                        .toList());
    }

    private static VariantImageJdbcEntity toEntity(VariantImage image, int position) {
        return new VariantImageJdbcEntity(
                image.id().value(), image.storageKey(), image.alt(), image.width(), image.height(), position);
    }

    private static SkuJdbcEntity toEntity(Sku sku) {
        return new SkuJdbcEntity(
                sku.id().value(), sku.code().value(), sku.size().value(), sku.sizeSort(), sku.createdAt());
    }
}
