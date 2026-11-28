package com.fashionshop.catalog.product.infrastructure.mapper;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.NOW;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.STAFF;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.anImage;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.categoryId;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.newVariant;
import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.product.domain.model.ColorFamily;
import com.fashionshop.catalog.product.domain.model.Gender;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.model.ProductStatus;
import com.fashionshop.catalog.product.domain.valueobject.NewVariant;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.domain.valueobject.SizeLabel;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantColor;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.catalog.product.fixtures.ProductFixtures.SequenceIds;
import com.fashionshop.catalog.product.infrastructure.persistence.entity.ProductJdbcEntity;
import com.fashionshop.common.domain.valueobject.Money;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * Test khứ hồi (SRS-CODE-27). {@code Product}, {@code Variant} bằng nhau theo id (SRS-CODE-10) nên không so được
 * trực tiếp; so cây bản ghi, vốn là record lồng nhau và bằng nhau theo mọi trường.
 */
class ProductMapperTest {

    @Test
    void dung_lai_tu_ban_ghi_ra_dung_san_pham_ban_dau() {
        Product product = aFullProduct();

        ProductJdbcEntity entity = ProductMapper.toEntity(product);
        Product restored = ProductMapper.toDomain(entity);

        assertThat(ProductMapper.toEntity(restored)).isEqualTo(entity);
    }

    @Test
    void doc_ra_dung_thu_tu_mau_anh_size_du_bang_con_khong_co_thu_tu() {
        Product restored = ProductMapper.toDomain(ProductMapper.toEntity(aFullProduct()));

        assertThat(restored.variants())
                .extracting(variant -> variant.color().name())
                .containsExactly("Đen", "Trắng");
        assertThat(restored.variants().getFirst().images())
                .extracting(image -> image.storageKey())
                .containsExactly("1.webp", "2.webp", "3.webp");
        assertThat(restored.variants().getFirst().skus())
                .extracting(sku -> sku.size().value())
                .containsExactly("S", "M", "L", "XL");
    }

    /** Đủ mọi loại trường: danh mục phụ, bảng size, giá so sánh, ảnh nhiều tấm, đã từng bán. */
    private static Product aFullProduct() {
        SequenceIds ids = new SequenceIds();
        NewVariant black = new NewVariant(
                new VariantCode("x7km2p"),
                new VariantColor("Đen", ColorFamily.BLACK, "#111111"),
                new VariantPrice(Money.of(199_000), Money.of(250_000)),
                List.of(new SizeLabel("S"), new SizeLabel("M"), new SizeLabel("L"), new SizeLabel("XL")));
        Product product = Product.create(
                new ProductId(uuid(1)),
                new ProductDetails(
                        "Áo thun chạy bộ",
                        "<p>Mát</p>",
                        "Cotton",
                        "Giặt tay",
                        categoryId(1),
                        Set.of(categoryId(2), categoryId(3)),
                        Gender.UNISEX,
                        new SizeChartId(uuid(50))),
                List.of(black, newVariant("aaaaaa", "Trắng", 199_000, "S")),
                ids,
                NOW,
                STAFF);
        product.replaceVariantImages(
                product.variants().getFirst().id(),
                List.of(anImage("1.webp"), anImage("2.webp"), anImage("3.webp")),
                ids,
                NOW);
        product.replaceVariantImages(product.variants().get(1).id(), List.of(anImage("w.webp")), ids, NOW);
        product.changeStatus(ProductStatus.ACTIVE, NOW.plusSeconds(60));
        return product;
    }
}
