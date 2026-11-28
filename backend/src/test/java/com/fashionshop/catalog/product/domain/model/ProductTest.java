package com.fashionshop.catalog.product.domain.model;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.STAFF;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.details;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.newVariant;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.fashionshop.catalog.product.domain.event.SkuCreated;
import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.catalog.product.domain.exception.InvalidProductStatusTransitionException;
import com.fashionshop.catalog.product.domain.exception.ProductMissingImageException;
import com.fashionshop.catalog.product.domain.exception.VariantNotFoundException;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.ProductSlug;
import com.fashionshop.catalog.product.domain.valueobject.SkuCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantId;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProductTest {

    private static final Instant LATER = NOW.plusSeconds(3_600);

    private final SequenceIds ids = new SequenceIds();

    // ---------------------------------------------------------------- tạo (SRS-CAT-15)

    @Test
    void tao_san_pham_nhap_slug_sinh_tu_ten() {
        Product product = aDraftProduct(ids);

        assertThat(product.status()).isEqualTo(ProductStatus.DRAFT);
        assertThat(product.slug()).isEqualTo(new ProductSlug("ao-thun-chay-bo"));
        assertThat(product.everPublished()).isFalse();
        assertThat(product.launchedAt()).isNull();
        assertThat(product.version()).isZero();
        assertThat(product.createdAt()).isEqualTo(NOW);
    }

    @Test
    void US30_AC1_moi_size_sinh_mot_sku_theo_ma_bien_the() {
        Product product = aDraftProduct(ids);

        Variant variant = product.variants().getFirst();
        assertThat(variant.status()).isEqualTo(VariantStatus.ACTIVE);
        assertThat(variant.images()).isEmpty();
        assertThat(variant.skus())
                .extracting(Sku::code, Sku::sizeSort)
                .containsExactly(tuple(new SkuCode("X7KM2P-S"), 0), tuple(new SkuCode("X7KM2P-M"), 1));
    }

    @Test
    void US30_AC1_moi_sku_phat_mot_sku_created() {
        Product product = aDraftProduct(ids);
        List<Sku> skus = product.variants().getFirst().skus();

        assertThat(product.pullDomainEvents())
                .map(SkuCreated.class::cast)
                .extracting(SkuCreated::skuId, SkuCreated::skuCode, SkuCreated::actor, SkuCreated::occurredAt)
                .containsExactly(
                        tuple(skus.get(0).id().value(), "X7KM2P-S", STAFF, NOW),
                        tuple(skus.get(1).id().value(), "X7KM2P-M", STAFF, NOW));
    }

    @Test
    void thu_tu_mau_theo_thu_tu_trong_lenh() {
        Product product = Product.create(
                new ProductId(uuid(1)),
                details("Áo"),
                List.of(newVariant("aaaaaa", "Đen", 100_000, "S"), newVariant("bbbbbb", "Trắng", 100_000, "S")),
                ids,
                NOW,
                STAFF);

        assertThat(product.variants()).extracting(Variant::sortOrder).containsExactly(0, 1);
    }

    @Test
    void tao_duoc_san_pham_nhap_chua_co_mau() {
        Product product = Product.create(new ProductId(uuid(1)), details("Áo"), List.of(), ids, NOW, STAFF);

        assertThat(product.variants()).isEmpty();
        assertThat(product.pullDomainEvents()).isEmpty();
    }

    @Test
    void tu_choi_hai_mau_trung_ten() {
        assertThatThrownBy(() -> Product.create(
                        new ProductId(uuid(1)),
                        details("Áo"),
                        List.of(newVariant("aaaaaa", "Đen", 100_000), newVariant("bbbbbb", "Đen", 120_000)),
                        ids,
                        NOW,
                        STAFF))
                .isInstanceOf(InvalidProductDataException.class);
    }

    @Test
    void tu_choi_hai_size_ra_cung_ma_sku() {
        // "42.5" và "42,5" là hai nhãn khác nhau nhưng cùng ra X7KM2P-42-5
        assertThatThrownBy(() -> Product.create(
                        new ProductId(uuid(1)),
                        details("Giày"),
                        List.of(newVariant("x7km2p", "Đen", 900_000, "42.5", "42,5")),
                        ids,
                        NOW,
                        STAFF))
                .isInstanceOf(InvalidProductDataException.class);
    }

    @Test
    void ma_bien_the_trung_trong_lenh_la_loi_lap_trinh() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> Product.create(
                        new ProductId(uuid(1)),
                        details("Áo"),
                        List.of(newVariant("aaaaaa", "Đen", 100_000), newVariant("aaaaaa", "Trắng", 100_000)),
                        ids,
                        NOW,
                        STAFF));
    }

    // ---------------------------------------------------------------- ảnh

    @Test
    void thay_anh_theo_thu_tu_moi_va_sinh_id_moi() {
        Product product = aDraftProduct(ids);
        VariantId variantId = product.variants().getFirst().id();

        product.replaceVariantImages(variantId, List.of(anImage("a.webp"), anImage("b.webp")), ids, LATER);
        product.replaceVariantImages(variantId, List.of(anImage("b.webp")), ids, LATER);

        List<VariantImage> images = product.variants().getFirst().images();
        assertThat(images).extracting(VariantImage::storageKey).containsExactly("b.webp");
        assertThat(product.updatedAt()).isEqualTo(LATER);
    }

    @Test
    void thay_anh_cua_bien_the_khong_co_thi_bao_khong_tim_thay() {
        Product product = aDraftProduct(ids);

        assertThatThrownBy(() -> product.replaceVariantImages(new VariantId(uuid(7)), List.of(), ids, LATER))
                .isInstanceOf(VariantNotFoundException.class);
    }

    // ---------------------------------------------------------------- trạng thái (SRS-CAT-16)

    @Test
    void lan_dau_active_dat_launched_at_va_ever_published() {
        Product product = aReadyDraft();

        product.changeStatus(ProductStatus.ACTIVE, LATER);

        assertThat(product.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(product.everPublished()).isTrue();
        assertThat(product.launchedAt()).isEqualTo(LATER);
        assertThat(product.updatedAt()).isEqualTo(LATER);
    }

    @Test
    void active_lai_tu_discontinued_giu_launched_at_lan_dau() {
        Product product = aReadyDraft();
        product.changeStatus(ProductStatus.ACTIVE, NOW);
        product.changeStatus(ProductStatus.DISCONTINUED, LATER);

        product.changeStatus(ProductStatus.ACTIVE, LATER.plusSeconds(60));

        assertThat(product.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(product.launchedAt()).isEqualTo(NOW);
    }

    @Test
    void US31_AC2_bien_the_active_chua_co_anh_thi_khong_active_duoc() {
        Product product = aDraftProduct(ids);

        assertThatThrownBy(() -> product.changeStatus(ProductStatus.ACTIVE, LATER))
                .isInstanceOf(ProductMissingImageException.class);
        assertThat(product.status()).isEqualTo(ProductStatus.DRAFT);
        assertThat(product.everPublished()).isFalse();
    }

    @Test
    void US31_AC2_khong_co_mau_nao_thi_khong_active_duoc() {
        Product product = Product.create(new ProductId(uuid(1)), details("Áo"), List.of(), ids, NOW, STAFF);

        assertThatThrownBy(() -> product.changeStatus(ProductStatus.ACTIVE, LATER))
                .isInstanceOf(ProductMissingImageException.class);
    }

    @Test
    void US31_AC2_bien_the_co_anh_nhung_khong_co_size_thi_khong_active_duoc() {
        Product product = Product.create(
                new ProductId(uuid(1)), details("Áo"), List.of(newVariant("aaaaaa", "Đen", 100_000)), ids, NOW, STAFF);
        product.replaceVariantImages(product.variants().getFirst().id(), List.of(anImage("a.webp")), ids, NOW);

        assertThatThrownBy(() -> product.changeStatus(ProductStatus.ACTIVE, LATER))
                .isInstanceOf(ProductMissingImageException.class);
    }

    @Test
    void da_tung_ban_thi_khong_ve_draft_duoc() {
        Product product = aReadyDraft();
        product.changeStatus(ProductStatus.ACTIVE, NOW);

        assertThatThrownBy(() -> product.changeStatus(ProductStatus.DRAFT, LATER))
                .isInstanceOf(InvalidProductStatusTransitionException.class);
        assertThat(product.status()).isEqualTo(ProductStatus.ACTIVE);
    }

    @Test
    void draft_khong_chuyen_thang_sang_discontinued() {
        Product product = aDraftProduct(ids);

        assertThatThrownBy(() -> product.changeStatus(ProductStatus.DISCONTINUED, LATER))
                .isInstanceOf(InvalidProductStatusTransitionException.class);
    }

    @Test
    void doi_sang_trang_thai_dang_co_thi_khong_lam_gi() {
        Product product = aDraftProduct(ids);

        product.changeStatus(ProductStatus.DRAFT, LATER);

        assertThat(product.updatedAt()).isEqualTo(NOW);
    }

    /** Nháp một màu có ảnh và hai size: đủ điều kiện về {@code ACTIVE}. */
    private Product aReadyDraft() {
        Product product = aDraftProduct(ids);
        product.replaceVariantImages(product.variants().getFirst().id(), List.of(anImage("a.webp")), ids, NOW);
        return product;
    }
}
