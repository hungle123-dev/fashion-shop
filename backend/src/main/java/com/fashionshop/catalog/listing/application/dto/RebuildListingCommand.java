package com.fashionshop.catalog.listing.application.dto;

import com.fashionshop.common.domain.usecase.Command;
import com.fashionshop.common.domain.valueobject.Actor;
import java.util.Objects;

/**
 * Dựng lại toàn bộ bảng đọc (SRS-CAT-10, {@code POST /api/admin/v1/catalog/listing-rebuild} khi có FS-40).
 *
 * @param actor người chạy lệnh, cho sự kiện audit {@code ListingRebuilt} khi có (02-catalog mục 8)
 */
public record RebuildListingCommand(Actor actor) implements Command {

    public RebuildListingCommand {
        Objects.requireNonNull(actor, "actor");
    }
}
