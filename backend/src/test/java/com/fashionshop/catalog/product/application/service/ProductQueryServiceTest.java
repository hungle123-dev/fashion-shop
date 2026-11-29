package com.fashionshop.catalog.product.application.service;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.product.application.dto.ProductListingView;
import com.fashionshop.catalog.product.application.dto.VariantListingView;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.fixtures.InMemoryProducts;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import java.util.List;
import org.junit.jupiter.api.Test;

class ProductQueryServiceTest {

    private final SequenceIds ids = new SequenceIds();

    @Test
    void san_pham_cho_listing_co_path_anh_dai_dien_va_size_theo_thu_tu() {
        Product product = aDraftProduct(ids);
        product.replaceVariantImages(
                product.variants().getFirst().id(), List.of(anImage("a.webp"), anImage("b.webp")), ids, NOW);
        product.changeStatus(ProductStatus.ACTIVE, NOW);
        ProductQueryService service = new ProductQueryService(new InMemoryProducts().with(product));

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
        ProductQueryService service = new ProductQueryService(new InMemoryProducts().with(aDraftProduct(ids)));

        ProductListingView view = service.findAllForListing().getFirst();

        assertThat(view.status()).isEqualTo("DRAFT");
        assertThat(view.launchedAt()).isNull();
        assertThat(view.variants().getFirst().coverImage()).isNull();
    }
}
