package com.fashionshop.catalog.product.application.service;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.product.application.dto.ProductDetailView;
import com.fashionshop.catalog.product.application.dto.ProductListingView;
import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.application.dto.VariantListingView;
import com.fashionshop.catalog.product.application.port.driven.SizeChartReadPort;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.fixtures.InMemoryProducts;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ProductQueryServiceTest {

    private static final SizeChartId AO_NAM = new SizeChartId(uuid(900));
    private static final SizeChartView AO_NAM_CHART = new SizeChartView(
            "Áo nam", List.of("Size", "Ngực (cm)"), List.of(List.of("S", "86 - 91"), List.of("M", "91 - 96")));

    private final SequenceIds ids = new SequenceIds();
    private final List<SizeChartId> chartLookups = new ArrayList<>();

    /** Chỉ có bảng "Áo nam"; ghi lại mỗi lần được hỏi để kiểm "không gắn thì không hỏi". */
    private final SizeChartReadPort sizeCharts = id -> {
        chartLookups.add(id);
        return id.equals(AO_NAM) ? Optional.of(AO_NAM_CHART) : Optional.empty();
    };

    @Test
    void san_pham_cho_listing_co_path_anh_dai_dien_va_size_theo_thu_tu() {
        Product product = aDraftProduct(ids);
        product.replaceVariantImages(
                product.variants().getFirst().id(), List.of(anImage("a.webp"), anImage("b.webp")), ids, NOW);
        product.changeStatus(ProductStatus.ACTIVE, NOW);
        ProductQueryService service = new ProductQueryService(new InMemoryProducts().with(product), sizeCharts);

        List<ProductListingView> views = service.findAllForListing();

        assertThat(views).hasSize(1);
        ProductListingView view = views.getFirst();
        assertThat(view.id()).isEqualTo(uuid(1));
        assertThat(view.status()).isEqualTo("ACTIVE");
        assertThat(view.gender()).isEqualTo("MEN");
        assertThat(view.launchedAt()).isEqualTo(NOW);
        assertThat(view.primaryCategoryId()).isEqualTo(uuid(1));
        VariantListingView variant = view.variants().getFirst();
        assertThat(variant.path()).isEqualTo("ao-thun-chay-bo-den-x7km2p");
        assertThat(variant.colorFamily()).isEqualTo("BLACK");
        assertThat(variant.coverImage()).isEqualTo(new VariantListingView.ImageView("a.webp", "Áo thun đen mặt trước"));
        assertThat(variant.sizes()).containsExactly("S", "M");
        assertThat(variant.discountPercent()).isZero();
    }

    @Test
    void san_pham_nhap_chua_co_anh_van_tra_ve_de_listing_tu_loc() {
        ProductQueryService service =
                new ProductQueryService(new InMemoryProducts().with(aDraftProduct(ids)), sizeCharts);

        ProductListingView view = service.findAllForListing().getFirst();

        assertThat(view.status()).isEqualTo("DRAFT");
        assertThat(view.launchedAt()).isNull();
        assertThat(view.variants().getFirst().coverImage()).isNull();
    }

    @Test
    void SRS_CAT_13_chi_tiet_theo_ma_bien_the_du_mo_ta_mau_anh_size() {
        Product product = aDraftProduct(ids);
        product.replaceVariantImages(
                product.variants().getFirst().id(), List.of(anImage("a.webp"), anImage("b.webp")), ids, NOW);
        ProductQueryService service = new ProductQueryService(new InMemoryProducts().with(product), sizeCharts);

        ProductDetailView view = service.findByVariantCode("x7km2p").orElseThrow();

        assertThat(view.status()).isEqualTo("DRAFT");
        assertThat(view.description()).isEqualTo("<p>Vải mát</p>");
        assertThat(view.material()).isEqualTo("100% cotton");
        assertThat(view.care()).isEqualTo("Giặt máy");
        ProductDetailView.VariantDetail variant = view.variants().getFirst();
        assertThat(variant.path()).isEqualTo("ao-thun-chay-bo-den-x7km2p");
        assertThat(variant.colorHex()).isEqualTo("#111111");
        assertThat(variant.images())
                .containsExactly(
                        new ProductDetailView.ImageDetail("a.webp", "Áo thun đen mặt trước", 1600, 2000),
                        new ProductDetailView.ImageDetail("b.webp", "Áo thun đen mặt trước", 1600, 2000));
        assertThat(variant.skus()).extracting(ProductDetailView.SkuDetail::size).containsExactly("S", "M");
    }

    @Test
    void ma_khong_co_hoac_sai_dinh_dang_thi_rong() {
        ProductQueryService service =
                new ProductQueryService(new InMemoryProducts().with(aDraftProduct(ids)), sizeCharts);

        assertThat(service.findByVariantCode("aaaaaa")).isEmpty();
        assertThat(service.findByVariantCode("X7KM2P")).isEmpty();
        assertThat(service.findByVariantCode("")).isEmpty();
    }

    @Test
    void US09_AC1_kem_bang_size_dang_gan() {
        ProductQueryService service =
                new ProductQueryService(new InMemoryProducts().with(aDraftProduct(ids, AO_NAM)), sizeCharts);

        assertThat(service.findByVariantCode("x7km2p").orElseThrow().sizeChart())
                .isEqualTo(AO_NAM_CHART);
    }

    @Test
    void US09_AC2_chua_gan_bang_size_thi_null_va_khong_hoi_db() {
        ProductQueryService service =
                new ProductQueryService(new InMemoryProducts().with(aDraftProduct(ids)), sizeCharts);

        assertThat(service.findByVariantCode("x7km2p").orElseThrow().sizeChart())
                .isNull();
        assertThat(chartLookups).isEmpty();
    }

    @Test
    void bang_size_khong_con_thi_coi_nhu_chua_gan_trang_van_mo() {
        ProductQueryService service = new ProductQueryService(
                new InMemoryProducts().with(aDraftProduct(ids, new SizeChartId(uuid(901)))), sizeCharts);

        assertThat(service.findByVariantCode("x7km2p"))
                .hasValueSatisfying(view -> assertThat(view.sizeChart()).isNull());
    }
}
