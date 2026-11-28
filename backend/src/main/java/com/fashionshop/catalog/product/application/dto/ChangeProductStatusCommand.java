package com.fashionshop.catalog.product.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import com.fashionshop.common.domain.valueobject.Actor;
import java.util.Objects;
import java.util.UUID;

/**
 * Đổi trạng thái sản phẩm (SRS-CAT-16, {@code PUT /api/admin/v1/products/{id}/status}).
 *
 * @param expectedVersion version người sửa đang thấy ({@code If-Match}, SRS-GEN-12)
 * @param status {@code DRAFT}, {@code ACTIVE}, {@code DISCONTINUED}
 * @param actor người đổi, cho sự kiện audit {@code ProductChanged} khi có (02-catalog mục 8)
 */
public record ChangeProductStatusCommand(UUID productId, int expectedVersion, String status, Actor actor)
        implements Command {

    public ChangeProductStatusCommand {
        Objects.requireNonNull(productId, "productId");
        Objects.requireNonNull(actor, "actor");
    }
}
