package com.fashionshop.catalog.product.application.service;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.product.application.dto.SkuView;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.model.Sku;
import com.fashionshop.catalog.product.domain.model.Variant;
import com.fashionshop.catalog.product.fixtures.InMemoryProducts;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SkuQueryServiceTest {

    private final SequenceIds ids = new SequenceIds();

    @Test
    void sku_dang_ban_co_du_thong_tin_cho_module_khac() {
        Product product = activeProductWithImage();
        Variant variant = product.variants().getFirst();
        Sku m = variant.skus().get(1);

        Map<UUID, SkuView> views = service(product).skus(List.of(m.id().value()));

        assertThat(views).containsOnlyKeys(m.id().value());
        SkuView view = views.get(m.id().value());
        assertThat(view.skuCode()).isEqualTo(m.code().value());
        assertThat(view.size()).isEqualTo("M");
        assertThat(view.variantId()).isEqualTo(variant.id().value());
        assertThat(view.variantCode()).isEqualTo("x7km2p");
        assertThat(view.productName()).isEqualTo("Áo thun chạy bộ");
        assertThat(view.colorName()).isEqualTo("Đen");
        assertThat(view.imageUrl()).isEqualTo("/a.webp");
        assertThat(view.productUrl()).isEqualTo("/san-pham/ao-thun-chay-bo-den-x7km2p");
        assertThat(view.price()).isEqualTo(199_000);
        assertThat(view.purchasable()).isTrue();
    }

    @Test
    void san_pham_chua_ban_thi_khong_mua_duoc_va_chua_co_anh() {
        Product draft = aDraftProduct(ids);
        UUID skuId = draft.variants().getFirst().skus().getFirst().id().value();

        SkuView view = service(draft).skus(List.of(skuId)).get(skuId);

        assertThat(view.purchasable()).isFalse();
        assertThat(view.imageUrl()).isNull();
    }

    @Test
    void sku_khong_co_thi_bo_qua_khong_nem_loi() {
        Product product = activeProductWithImage();
        UUID known = product.variants().getFirst().skus().getFirst().id().value();

        Map<UUID, SkuView> views = service(product).skus(List.of(known, uuid(404)));

        assertThat(views).containsOnlyKeys(known);
        assertThat(service(product).skus(List.of())).isEmpty();
    }

    private SkuQueryService service(Product product) {
        return new SkuQueryService(new InMemoryProducts().with(product));
    }

    private Product activeProductWithImage() {
        Product product = aDraftProduct(ids);
        product.replaceVariantImages(product.variants().getFirst().id(), List.of(anImage("a.webp")), ids, NOW);
        product.changeStatus(ProductStatus.ACTIVE, NOW);
        return product;
    }
}
