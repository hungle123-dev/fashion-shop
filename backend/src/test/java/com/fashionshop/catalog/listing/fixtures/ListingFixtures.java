package com.fashionshop.catalog.listing.fixtures;

import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ProductId;
import com.fashionshop.catalog.listing.domain.valueobject.ProductSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.listing.domain.valueobject.VariantSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantSnapshot.CoverImage;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategories;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategory;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Dữ liệu cho test listing (SRS-TST-02), theo cây mẫu dev: Nam (1) → Áo thun (2), Nam → Giày (3), Nữ (4) → Áo (5).
 * Id đánh số để đọc test dễ, vẫn đúng định dạng UUIDv7.
 */
public final class ListingFixtures {

    public static final Instant LAUNCHED_AT = Instant.parse("2026-11-28T03:00:00Z");

    public static final CategoryId NAM = categoryId(1);
    public static final CategoryId NAM_AO_THUN = categoryId(2);
    public static final CategoryId NAM_GIAY = categoryId(3);
    public static final CategoryId NU = categoryId(4);
    public static final CategoryId NU_AO = categoryId(5);

    private ListingFixtures() {}

    public static UUID uuid(long number) {
        return UUID.fromString("019abcde-0000-7000-8000-%012d".formatted(number));
    }

    public static CategoryId categoryId(int number) {
        return new CategoryId(uuid(number));
    }

    public static VariantId variantId(int number) {
        return new VariantId(uuid(200 + number));
    }

    public static List<VisibleCategory> visibleCategoryList() {
        return List.of(
                new VisibleCategory(NAM, null, "Nam"),
                new VisibleCategory(NAM_AO_THUN, NAM, "Áo thun"),
                new VisibleCategory(NAM_GIAY, NAM, "Giày"),
                new VisibleCategory(NU, null, "Nữ"),
                new VisibleCategory(NU_AO, NU, "Áo"));
    }

    public static VisibleCategories visibleCategories() {
        return VisibleCategories.from(visibleCategoryList());
    }

    /** Màu đang bán, có ảnh, ba size S, M, L. */
    public static VariantSnapshot aVariant(int number, String code, String colorName) {
        return new VariantSnapshot(
                variantId(number),
                code,
                "ao-thun-co-tron-" + code,
                colorName,
                "BLACK",
                true,
                199_000,
                249_000L,
                20,
                new CoverImage("sample/" + code + "-1.webp", "Áo thun màu " + colorName),
                List.of("S", "M", "L"));
    }

    public static VariantSnapshot withoutImage(VariantSnapshot variant) {
        return new VariantSnapshot(
                variant.id(),
                variant.code(),
                variant.path(),
                variant.colorName(),
                variant.colorFamily(),
                variant.active(),
                variant.price(),
                variant.compareAtPrice(),
                variant.discountPercent(),
                null,
                variant.sizes());
    }

    public static VariantSnapshot discontinued(VariantSnapshot variant) {
        return new VariantSnapshot(
                variant.id(),
                variant.code(),
                variant.path(),
                variant.colorName(),
                variant.colorFamily(),
                false,
                variant.price(),
                variant.compareAtPrice(),
                variant.discountPercent(),
                variant.coverImage(),
                variant.sizes());
    }

    /** Sản phẩm đang bán, danh mục chính Nam/Áo thun, danh mục phụ Nữ/Áo. */
    public static ProductSnapshot aProduct(VariantSnapshot... variants) {
        return aProduct(true, NAM_AO_THUN, Set.of(NU_AO), variants);
    }

    public static ProductSnapshot aProduct(
            boolean active, CategoryId primary, Set<CategoryId> secondaries, VariantSnapshot... variants) {
        return new ProductSnapshot(
                new ProductId(uuid(100)),
                "Áo thun cổ tròn",
                active,
                "UNISEX",
                LAUNCHED_AT,
                primary,
                secondaries,
                List.of(variants));
    }
}
