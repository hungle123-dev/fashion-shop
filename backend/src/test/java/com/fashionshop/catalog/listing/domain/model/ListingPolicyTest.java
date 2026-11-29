package com.fashionshop.catalog.listing.domain.model;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.LAUNCHED_AT;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_GIAY;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NU;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NU_AO;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aProduct;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aVariant;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.categoryId;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.discontinued;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.visibleCategories;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.withoutImage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.ProductId;
import com.fashionshop.catalog.listing.domain.valueobject.ProductSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.SearchText;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.listing.domain.valueobject.VariantSnapshot;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ListingPolicyTest {

    private static final Map<VariantId, List<String>> NO_STOCK = Map.of();

    private final ListingPolicy policy = new ListingPolicy(visibleCategories());

    private final VariantSnapshot black = aVariant(1, "x2a2b3", "Đen");
    private final VariantSnapshot white = aVariant(2, "x2a2b4", "Trắng");
    private final VariantSnapshot navy = aVariant(3, "x2a2b5", "Xanh navy");

    @Test
    void US01_AC4_moi_mau_hien_thi_mot_dong_chep_du_cot_cua_the() {
        List<ListingVariant> rows = policy.rowsFor(aProduct(black, white), NO_STOCK);

        assertThat(rows).extracting(ListingVariant::variantId).containsExactly(variantId(1), variantId(2));
        ListingVariant row = rows.getFirst();
        assertThat(row.productId()).isEqualTo(new ProductId(uuid(100)));
        assertThat(row.variantCode()).isEqualTo("x2a2b3");
        assertThat(row.urlPath()).isEqualTo("ao-thun-co-tron-x2a2b3");
        assertThat(row.productName()).isEqualTo("Áo thun cổ tròn");
        assertThat(row.colorName()).isEqualTo("Đen");
        assertThat(row.colorFamily()).isEqualTo("BLACK");
        assertThat(row.imageKey()).isEqualTo("sample/x2a2b3-1.webp");
        assertThat(row.imageAlt()).isEqualTo("Áo thun màu Đen");
        assertThat(row.price()).isEqualTo(199_000);
        assertThat(row.compareAtPrice()).isEqualTo(249_000L);
        assertThat(row.discountPercent()).isEqualTo(20);
        assertThat(row.sizes()).containsExactly("S", "M", "L");
        assertThat(row.gender()).isEqualTo("UNISEX");
        assertThat(row.launchedAt()).isEqualTo(LAUNCHED_AT);
    }

    @Test
    void SRS_CAT_01_san_pham_khong_active_thi_khong_co_dong() {
        ProductSnapshot draft = aProduct(false, NAM_AO_THUN, Set.of(), black);

        assertThat(policy.rowsFor(draft, NO_STOCK)).isEmpty();
    }

    @Test
    void SRS_CAT_01_bien_the_ngung_ban_hoac_chua_co_anh_thi_khong_co_dong() {
        List<ListingVariant> rows = policy.rowsFor(aProduct(black, discontinued(white), withoutImage(navy)), NO_STOCK);

        assertThat(rows).extracting(ListingVariant::variantId).containsExactly(variantId(1));
    }

    @Test
    void SRS_CAT_01_US01_AC3_danh_muc_chinh_dang_an_thi_khong_co_dong() {
        ProductSnapshot inHiddenCategory = aProduct(true, categoryId(99), Set.of(NU_AO), black);

        assertThat(policy.rowsFor(inHiddenCategory, NO_STOCK)).isEmpty();
    }

    @Test
    void color_count_chi_dem_mau_hien_thi() {
        List<ListingVariant> rows = policy.rowsFor(aProduct(black, white, withoutImage(navy)), NO_STOCK);

        assertThat(rows).extracting(ListingVariant::colorCount).containsOnly(2);
    }

    @Test
    void US01_AC2_category_ids_gom_danh_muc_chinh_phu_va_moi_to_tien() {
        ListingVariant row = policy.rowsFor(aProduct(black), NO_STOCK).getFirst();

        assertThat(row.categoryIds()).containsExactly(NAM, NAM_AO_THUN, NU, NU_AO);
    }

    @Test
    void to_tien_chung_chi_ghi_mot_lan_va_danh_muc_phu_dang_an_bi_bo() {
        ProductSnapshot product = aProduct(true, NAM_AO_THUN, Set.of(NAM_GIAY, categoryId(99)), black);

        ListingVariant row = policy.rowsFor(product, NO_STOCK).getFirst();

        assertThat(row.categoryIds()).containsExactly(NAM, NAM_AO_THUN, NAM_GIAY);
    }

    @Test
    void search_text_gom_ten_mau_va_ten_danh_muc_da_bo_dau() {
        ListingVariant row = policy.rowsFor(aProduct(black), NO_STOCK).getFirst();

        assertThat(row.searchText()).isEqualTo(new SearchText("ao thun co tron den nam ao thun nu ao"));
    }

    @Test
    void SRS_CAT_10_giu_size_con_hang_dang_luu_theo_thu_tu_size_cua_bien_the() {
        Map<VariantId, List<String>> stored = Map.of(variantId(1), List.of("L", "S", "XXL"));

        List<ListingVariant> rows = policy.rowsFor(aProduct(black, white), stored);

        // XXL không còn là size của màu Đen nên bỏ; màu Trắng chưa có dòng nên rỗng (tồn kho 0)
        assertThat(rows.get(0).inStockSizes()).containsExactly("S", "L");
        assertThat(rows.get(1).inStockSizes()).isEmpty();
    }

    @Test
    void san_pham_active_thieu_launched_at_la_du_lieu_hong() {
        ProductSnapshot broken = new ProductSnapshot(
                new ProductId(uuid(100)), "Áo", true, "MEN", null, NAM_AO_THUN, Set.of(), List.of(black));

        assertThatIllegalStateException().isThrownBy(() -> policy.rowsFor(broken, NO_STOCK));
    }
}
