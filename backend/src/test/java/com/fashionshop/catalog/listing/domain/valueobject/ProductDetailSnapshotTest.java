package com.fashionshop.catalog.listing.domain.valueobject;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aDetailProduct;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aDetailVariant;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.detailDiscontinued;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.detailWithoutImage;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.listing.domain.model.ProductStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ProductDetailSnapshotTest {

    private static final VariantCode DEN = new VariantCode("x2a2b3");
    private static final VariantDetailSnapshot DEN_VARIANT = aDetailVariant(1, "x2a2b3", "Đen");

    @ParameterizedTest
    @EnumSource(
            value = ProductStatus.class,
            names = {"ACTIVE", "DISCONTINUED"})
    void SRS_CAT_02_dang_ban_hoac_ngung_ban_co_anh_thi_mo_duoc(ProductStatus status) {
        assertThat(aDetailProduct(status, DEN_VARIANT).openableVariant(DEN)).contains(DEN_VARIANT);
    }

    @Test
    void SRS_CAT_02_san_pham_nhap_thi_khong_mo_duoc() {
        assertThat(aDetailProduct(ProductStatus.DRAFT, DEN_VARIANT).openableVariant(DEN))
                .isEmpty();
    }

    @Test
    void SRS_CAT_02_bien_the_chua_co_anh_thi_khong_mo_duoc() {
        assertThat(aDetailProduct(ProductStatus.ACTIVE, detailWithoutImage(DEN_VARIANT))
                        .openableVariant(DEN))
                .isEmpty();
    }

    @Test
    void US07_AC3_mau_da_ngung_van_mo_duoc_trang_cua_no() {
        VariantDetailSnapshot hidden = detailDiscontinued(DEN_VARIANT);

        assertThat(aDetailProduct(ProductStatus.ACTIVE, hidden).openableVariant(DEN))
                .contains(hidden);
    }

    @Test
    void chon_dung_bien_the_theo_ma() {
        VariantDetailSnapshot trang = aDetailVariant(2, "x2a2b4", "Trắng");

        assertThat(aDetailProduct(ProductStatus.ACTIVE, DEN_VARIANT, trang).openableVariant(new VariantCode("x2a2b4")))
                .contains(trang);
    }
}
