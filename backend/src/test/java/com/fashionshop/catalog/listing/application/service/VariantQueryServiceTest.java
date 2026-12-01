package com.fashionshop.catalog.listing.application.service;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aDetailProduct;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.aDetailVariant;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.visibleCategoryList;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.withoutSizeChart;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.listing.application.dto.VariantDetailView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.BreadcrumbView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ColorView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.ImageView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.SizeChartView;
import com.fashionshop.catalog.listing.application.dto.VariantDetailView.SkuView;
import com.fashionshop.catalog.listing.application.port.driven.ListingReadPort;
import com.fashionshop.catalog.listing.domain.exception.ListingVariantNotFoundException;
import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.model.ProductStatus;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCriteria;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingPage;
import com.fashionshop.catalog.listing.domain.valueobject.ProductDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantCode;
import com.fashionshop.catalog.listing.domain.valueobject.VariantDetailSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class VariantQueryServiceTest {

    private static final VariantDetailSnapshot DEN = aDetailVariant(1, "x2a2b3", "Đen");
    private static final VariantDetailSnapshot TRANG = aDetailVariant(2, "x2a2b4", "Trắng");

    private final List<VariantCode> lookedUp = new ArrayList<>();
    private final FakeListing listing = new FakeListing();

    @Nullable
    private ProductDetailSnapshot stored = aDetailProduct(ProductStatus.ACTIVE, DEN, TRANG);

    private final VariantQueryService service = new VariantQueryService(
            code -> {
                lookedUp.add(code);
                return Optional.ofNullable(stored);
            },
            () -> visibleCategoryList(),
            listing);

    @Test
    void SRS_CAT_13_du_thong_tin_trang_mau_dang_xem() {
        listing.inStock = Set.of(DEN.id());

        VariantDetailView view = service.detail("x2a2b3");

        assertThat(view.variantCode()).isEqualTo("x2a2b3");
        assertThat(view.canonicalPath()).isEqualTo("/san-pham/ao-thun-co-tron-x2a2b3");
        assertThat(view.status()).isEqualTo("ACTIVE");
        assertThat(view.purchasable()).isTrue();
        assertThat(view.product().name()).isEqualTo("Áo thun cổ tròn");
        assertThat(view.product().description()).isEqualTo("<p>Vải mát</p>");
        assertThat(view.colorHex()).isEqualTo("#111111");
        assertThat(view.price()).isEqualTo(750_000);
        assertThat(view.compareAtPrice()).isEqualTo(1_000_000L);
        assertThat(view.discountPercent()).isEqualTo(25);
        assertThat(view.images())
                .extracting(ImageView::key)
                .containsExactly("sample/x2a2b3-1.webp", "sample/x2a2b3-2.webp");
        assertThat(view.colors())
                .containsExactly(
                        new ColorView("x2a2b3", "Đen", "#111111", "/san-pham/ao-thun-co-tron-x2a2b3", true),
                        new ColorView("x2a2b4", "Trắng", "#111111", "/san-pham/ao-thun-co-tron-x2a2b4", false));
        assertThat(view.skus())
                .containsExactly(new SkuView(uuid(310), "S"), new SkuView(uuid(311), "M"), new SkuView(uuid(312), "L"));
        assertThat(view.breadcrumb())
                .containsExactly(new BreadcrumbView("Nam", "nam"), new BreadcrumbView("Áo thun", "nam/ao-thun"));
        assertThat(view.anySizeInStock()).isTrue();
        assertThat(view.sizeChart())
                .isEqualTo(new SizeChartView(
                        "Áo nam",
                        List.of("Size", "Ngực (cm)"),
                        List.of(List.of("S", "86 - 91"), List.of("M", "91 - 96"))));
    }

    @Test
    void US09_AC2_chua_gan_bang_size_thi_khong_co() {
        stored = withoutSizeChart(aDetailProduct(ProductStatus.ACTIVE, DEN, TRANG));

        assertThat(service.detail("x2a2b3").sizeChart()).isNull();
    }

    @Test
    void SRS_CAT_06_ma_viet_hoa_tim_theo_chu_thuong() {
        assertThat(service.detail("X2A2B3").canonicalPath()).isEqualTo("/san-pham/ao-thun-co-tron-x2a2b3");
        assertThat(lookedUp).containsExactly(new VariantCode("x2a2b3"));
    }

    @Test
    void ma_sai_dinh_dang_thi_404_khong_hoi_product() {
        assertThatThrownBy(() -> service.detail("abc")).isInstanceOf(ListingVariantNotFoundException.class);
        assertThat(lookedUp).isEmpty();
    }

    @Test
    void khong_co_san_pham_thi_404() {
        stored = null;

        assertThatThrownBy(() -> service.detail("x2a2b3")).isInstanceOf(ListingVariantNotFoundException.class);
    }

    @Test
    void SRS_CAT_02_san_pham_nhap_thi_404() {
        stored = aDetailProduct(ProductStatus.DRAFT, DEN);

        assertThatThrownBy(() -> service.detail("x2a2b3")).isInstanceOf(ListingVariantNotFoundException.class);
    }

    @Test
    void US06_AC3_ngung_ban_van_tra_trang_nhung_khong_mua_duoc() {
        stored = aDetailProduct(ProductStatus.DISCONTINUED, DEN, TRANG);
        listing.inStock = Set.of(DEN.id());

        VariantDetailView view = service.detail("x2a2b3");

        assertThat(view.status()).isEqualTo("DISCONTINUED");
        assertThat(view.purchasable()).isFalse();
        assertThat(view.anySizeInStock()).isFalse();
    }

    @Test
    void khong_size_nao_con_hang_thi_any_size_in_stock_false() {
        assertThat(service.detail("x2a2b3").anySizeInStock()).isFalse();
    }

    /** Bảng đọc giả: chỉ trả lời biến thể nào có size còn hàng. */
    private static final class FakeListing implements ListingReadPort {

        Set<VariantId> inStock = Set.of();

        @Override
        public boolean hasInStockSize(VariantId variantId) {
            return inStock.contains(variantId);
        }

        @Override
        public ListingPage findPage(ListingCriteria criteria, ListingSort sort, long offset, int limit) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ListingFacetCounts countFacets(ListingCriteria criteria) {
            throw new UnsupportedOperationException();
        }
    }
}
