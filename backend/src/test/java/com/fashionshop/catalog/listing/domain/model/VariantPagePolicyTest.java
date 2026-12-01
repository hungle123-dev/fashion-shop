package com.fashionshop.catalog.listing.domain.model;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aDetailProduct;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aDetailVariant;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.categoryId;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.detailDiscontinued;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.detailWithoutImage;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.visibleCategories;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.listing.domain.valueobject.ProductDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantPage;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategory;
import org.junit.jupiter.api.Test;

class VariantPagePolicyTest {

    private static final VariantDetailSnapshot DEN = aDetailVariant(1, "x2a2b3", "Đen");
    private static final VariantDetailSnapshot TRANG = aDetailVariant(2, "x2a2b4", "Trắng");
    private static final VariantDetailSnapshot NAVY = aDetailVariant(3, "x2a2b5", "Xanh navy");

    private final VariantPagePolicy policy = new VariantPagePolicy(visibleCategories());

    @Test
    void US07_AC1_ba_mau_dang_ban_deu_co_trong_o_chon_mau_theo_thu_tu() {
        VariantPage page = policy.pageOf(aDetailProduct(ProductStatus.ACTIVE, DEN, TRANG, NAVY), TRANG);

        assertThat(page.colors()).containsExactly(DEN, TRANG, NAVY);
        assertThat(page.purchasable()).isTrue();
    }

    @Test
    void US07_AC3_mau_ngung_ban_hay_chua_co_anh_khong_co_trong_o_chon_mau() {
        VariantDetailSnapshot trangNgung = detailDiscontinued(TRANG);
        VariantDetailSnapshot navyChuaAnh = detailWithoutImage(NAVY);

        VariantPage page = policy.pageOf(aDetailProduct(ProductStatus.ACTIVE, DEN, trangNgung, navyChuaAnh), DEN);

        assertThat(page.colors()).containsExactly(DEN);
    }

    @Test
    void mau_dang_xem_da_ngung_van_co_trong_o_chon_mau_nhung_khong_mua_duoc() {
        VariantDetailSnapshot denNgung = detailDiscontinued(DEN);

        VariantPage page = policy.pageOf(aDetailProduct(ProductStatus.ACTIVE, denNgung, TRANG), denNgung);

        assertThat(page.colors()).containsExactly(denNgung, TRANG);
        assertThat(page.purchasable()).isFalse();
    }

    @Test
    void US06_AC3_san_pham_ngung_ban_khong_mua_duoc_o_chon_mau_chi_con_mau_dang_xem() {
        VariantPage page = policy.pageOf(aDetailProduct(ProductStatus.DISCONTINUED, DEN, TRANG), DEN);

        assertThat(page.purchasable()).isFalse();
        assertThat(page.colors()).containsExactly(DEN);
    }

    @Test
    void breadcrumb_tu_goc_toi_danh_muc_chinh() {
        VariantPage page = policy.pageOf(aDetailProduct(ProductStatus.ACTIVE, DEN), DEN);

        assertThat(page.breadcrumb()).extracting(VisibleCategory::path).containsExactly("nam", "nam/ao-thun");
    }

    @Test
    void danh_muc_chinh_bi_an_thi_breadcrumb_rong_va_khong_mua_duoc() {
        ProductDetailSnapshot product = aDetailProduct(ProductStatus.ACTIVE, categoryId(99), DEN, TRANG);

        VariantPage page = policy.pageOf(product, DEN);

        assertThat(page.breadcrumb()).isEmpty();
        assertThat(page.purchasable()).isFalse();
        assertThat(page.colors()).containsExactly(DEN);
    }
}
