package com.fashionshop.catalog.product.fixtures;

import com.fashionshop.catalog.product.domain.model.ColorFamily;
import com.fashionshop.catalog.product.domain.model.Gender;
import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.CategoryId;
import com.fashionshop.catalog.product.domain.valueobject.NewVariant;
import com.fashionshop.catalog.product.domain.valueobject.NewVariantImage;
import com.fashionshop.catalog.product.domain.valueobject.ProductDetails;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import com.fashionshop.catalog.product.domain.valueobject.SizeLabel;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import com.fashionshop.catalog.product.domain.valueobject.VariantColor;
import com.fashionshop.catalog.product.domain.valueobject.VariantPrice;
import com.fashionshop.common.domain.id.IdGenerator;
import com.fashionshop.common.domain.valueobject.Actor;
import com.fashionshop.common.domain.valueobject.Money;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/** Dữ liệu sản phẩm cho test (SRS-TST-02). Id đánh số để đọc test dễ, vẫn đúng định dạng UUIDv7. */
public final class ProductFixtures {

    public static final Instant NOW = Instant.parse("2026-11-28T03:00:00Z");
    public static final Actor STAFF = Actor.staff(uuid(9_999));

    private ProductFixtures() {}

    public static UUID uuid(long number) {
        return UUID.fromString("019abcde-0000-7000-8000-%012d".formatted(number));
    }

    public static CategoryId categoryId(int number) {
        return new CategoryId(uuid(number));
    }

    /** Sinh id tăng dần 1001, 1002…, để biết trước id của biến thể, SKU, sự kiện. */
    public static final class SequenceIds implements IdGenerator {

        private long next = 1_001;

        @Override
        public UUID next() {
            return uuid(next++);
        }
    }

    public static ProductDetails details(String name) {
        return details(name, null);
    }

    public static ProductDetails details(String name, @Nullable SizeChartId sizeChartId) {
        return new ProductDetails(
                name, "<p>Vải mát</p>", "100% cotton", "Giặt máy", categoryId(1), Set.of(), Gender.MEN, sizeChartId);
    }

    public static NewVariant newVariant(String code, String colorName, long price, String... sizes) {
        return new NewVariant(
                new VariantCode(code),
                new VariantColor(colorName, ColorFamily.BLACK, "#111111"),
                new VariantPrice(Money.of(price), null),
                Arrays.stream(sizes).map(SizeLabel::new).toList());
    }

    public static NewVariantImage anImage(String storageKey) {
        return new NewVariantImage(storageKey, "Áo thun đen mặt trước", 1600, 2000);
    }

    /** Sản phẩm nháp một màu đen (mã {@code x7km2p}) hai size S, M, chưa gắn bảng size. */
    public static Product aDraftProduct(IdGenerator ids) {
        return aDraftProduct(ids, null);
    }

    public static Product aDraftProduct(IdGenerator ids, @Nullable SizeChartId sizeChartId) {
        return Product.create(
                new ProductId(uuid(1)),
                details("Áo thun chạy bộ", sizeChartId),
                List.of(newVariant("x7km2p", "Đen", 199_000, "S", "M")),
                ids,
                NOW,
                STAFF);
    }
}
