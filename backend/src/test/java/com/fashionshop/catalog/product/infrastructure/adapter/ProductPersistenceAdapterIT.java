package com.fashionshop.catalog.product.infrastructure.adapter;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.STAFF;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.aDraftProduct;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.product.domain.model.Gender;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.valueobject.CategoryId;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.fixtures.ProductFixtures;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import com.fashionshop.catalog.product.infrastructure.mapper.ProductMapper;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Slice JDBC không quét {@code @Component}, nên import adapter (SRS 12 mục 12). Mỗi test rollback sau khi chạy. */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, ProductPersistenceAdapter.class})
class ProductPersistenceAdapterIT {

    private final ProductPersistenceAdapter adapter;
    private final JdbcClient jdbc;
    private final SequenceIds ids = new SequenceIds();

    ProductPersistenceAdapterIT(ProductPersistenceAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void insertCategoriesAndSizeChart() {
        insertCategory(uuid(1), "nam");
        insertCategory(uuid(2), "sale");
        jdbc.sql("""
                        INSERT INTO catalog.size_chart (id, name, size_system, columns, rows)
                        VALUES (:id, 'Áo nam', 'Quốc tế', '["Size"]', '[["S"]]')
                        """).param("id", uuid(50)).update();
    }

    @Test
    void them_roi_doc_lai_du_ca_bien_the_anh_sku_danh_muc_phu() {
        Product product = aProductWithEverything();

        int version = adapter.add(product);
        Product loaded = adapter.findById(product.id()).orElseThrow();

        assertThat(version).isZero();
        assertThat(ProductMapper.toEntity(loaded)).isEqualTo(ProductMapper.toEntity(product));
    }

    @Test
    void bang_con_cua_bien_the_tro_ve_variant_id() {
        Product product = aProductWithEverything();
        adapter.add(product);
        UUID variantId = product.variants().getFirst().id().value();

        long skuRows = jdbc.sql("SELECT count(*) FROM catalog.sku WHERE variant_id = :id")
                .param("id", variantId)
                .query(Long.class)
                .single();
        long imageRows = jdbc.sql("SELECT count(*) FROM catalog.variant_image WHERE variant_id = :id")
                .param("id", variantId)
                .query(Long.class)
                .single();

        assertThat(skuRows).isEqualTo(2);
        assertThat(imageRows).isEqualTo(1);
    }

    @Test
    void cap_nhat_tang_version_va_ghi_lai_bang_con_giu_id_va_ngay_tao_sku() {
        Product product = aDraftProduct(ids);
        adapter.add(product);
        Product loaded = adapter.findById(product.id()).orElseThrow();
        loaded.replaceVariantImages(
                loaded.variants().getFirst().id(), List.of(anImage("a.webp"), anImage("b.webp")), ids, NOW);
        loaded.changeStatus(ProductStatus.ACTIVE, NOW.plusSeconds(60));

        int version = adapter.update(loaded);
        Product reloaded = adapter.findById(product.id()).orElseThrow();

        assertThat(version).isEqualTo(1);
        assertThat(reloaded.version()).isEqualTo(1);
        assertThat(reloaded.status()).isEqualTo(ProductStatus.ACTIVE);
        assertThat(reloaded.variants().getFirst().images())
                .extracting(image -> image.storageKey())
                .containsExactly("a.webp", "b.webp");
        assertThat(reloaded.variants().getFirst().skus())
                .extracting(sku -> sku.id(), sku -> sku.createdAt())
                .containsExactlyElementsOf(product.variants().getFirst().skus().stream()
                        .map(sku -> tuple(sku.id(), sku.createdAt()))
                        .toList());
    }

    @Test
    void cap_nhat_ban_cu_thi_bao_xung_dot_version() {
        Product product = aDraftProduct(ids);
        adapter.add(product);
        Product first = adapter.findById(product.id()).orElseThrow();
        Product second = adapter.findById(product.id()).orElseThrow();
        adapter.update(first); // version trong DB thành 1, second vẫn giữ 0

        assertThatThrownBy(() -> adapter.update(second)).isInstanceOf(OptimisticLockingFailureException.class);
    }

    @Test
    void kiem_ma_bien_the_da_dung() {
        adapter.add(aDraftProduct(ids));

        assertThat(adapter.isVariantCodeTaken(new VariantCode("x7km2p"))).isTrue();
        assertThat(adapter.isVariantCodeTaken(new VariantCode("aaaaaa"))).isFalse();
    }

    @Test
    void biet_bang_da_co_san_pham_hay_chua() {
        assertThat(adapter.existsAny()).isFalse();

        adapter.add(aDraftProduct(ids));

        assertThat(adapter.existsAny()).isTrue();
    }

    @Test
    void tim_san_pham_theo_sku() {
        Product product = aDraftProduct(ids);
        adapter.add(product);
        SkuId m = product.variants().getFirst().skus().get(1).id();

        assertThat(adapter.findBySkuIds(Set.of(m, new SkuId(uuid(404)))))
                .extracting(Product::id)
                .containsExactly(product.id());
        assertThat(adapter.findBySkuIds(Set.of(new SkuId(uuid(404))))).isEmpty();
    }

    @Test
    void tim_san_pham_theo_ma_bien_the() {
        Product product = aDraftProduct(ids);
        adapter.add(product);

        assertThat(adapter.findByVariantCode(new VariantCode("x7km2p")))
                .map(Product::id)
                .contains(product.id());
        assertThat(adapter.findByVariantCode(new VariantCode("aaaaaa"))).isEmpty();
    }

    @Test
    void khong_co_san_pham_thi_tra_rong() {
        assertThat(adapter.findById(new ProductId(uuid(777)))).isEmpty();
    }

    /** Có danh mục phụ, bảng size, giá so sánh, ảnh: đủ mọi bảng con và cột có thể null. */
    private Product aProductWithEverything() {
        Product product = Product.create(
                new ProductId(uuid(1)),
                new ProductDetails(
                        "Áo thun chạy bộ",
                        "<p>Mát</p>",
                        "Cotton",
                        "",
                        new CategoryId(uuid(1)),
                        Set.of(new CategoryId(uuid(2))),
                        Gender.MEN,
                        new SizeChartId(uuid(50))),
                List.of(ProductFixtures.newVariant("x7km2p", "Đen", 199_000, "S", "M")),
                ids,
                NOW,
                STAFF);
        product.replaceVariantImages(product.variants().getFirst().id(), List.of(anImage("a.webp")), ids, NOW);
        return product;
    }

    private void insertCategory(UUID id, String slug) {
        jdbc.sql("""
                        INSERT INTO catalog.category (id, name, slug, path, depth)
                        VALUES (:id, :slug, :slug, :slug, 0)
                        """).param("id", id).param("slug", slug).update();
    }
}
