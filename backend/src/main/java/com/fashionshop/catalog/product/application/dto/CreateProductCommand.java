package com.fashionshop.catalog.product.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import com.fashionshop.common.domain.valueobject.Actor;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Lệnh tạo sản phẩm kèm màu và size (SRS-CAT-15). Chỉ kiểu JDK và {@code common.domain} (ARCH-12): bên gọi không phải
 * biết domain của product. Service đổi sang value object.
 *
 * @param gender {@code MEN}, {@code WOMEN}, {@code KIDS}, {@code UNISEX}
 * @param actor người tạo, để gắn vào {@code SkuCreated}
 */
public record CreateProductCommand(
        String name,
        String description,
        String material,
        String care,
        UUID primaryCategoryId,
        Set<UUID> secondaryCategoryIds,
        String gender,
        @Nullable UUID sizeChartId,
        List<VariantInput> variants,
        Actor actor)
        implements Command {

    public CreateProductCommand {
        Objects.requireNonNull(primaryCategoryId, "primaryCategoryId");
        secondaryCategoryIds = Set.copyOf(secondaryCategoryIds);
        variants = List.copyOf(variants);
        Objects.requireNonNull(actor, "actor");
    }

    /**
     * Một màu: giá tính bằng đồng, {@code sizes} theo thứ tự hiển thị.
     *
     * @param colorFamily một trong 14 nhóm màu SRS-CAT-03, ví dụ {@code BLACK}
     */
    public record VariantInput(
            String colorName,
            String colorFamily,
            String colorHex,
            long price,
            @Nullable Long compareAtPrice,
            List<String> sizes) {

        public VariantInput {
            sizes = List.copyOf(sizes);
        }
    }
}
