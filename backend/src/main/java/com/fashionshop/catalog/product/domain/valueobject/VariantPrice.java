package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.model.ValueObject;
import com.fashionshop.common.domain.valueobject.Money;
import java.util.Objects;
import org.jspecify.annotations.Nullable;

/**
 * Giá của biến thể (RULE-CAT-03: mọi size cùng màu cùng giá): giá bán và giá so sánh (giá gạch ngang) nếu có. Gom hai
 * giá vào một value object vì luật "giá so sánh phải lớn hơn giá bán" (RULE-CAT-04) cần cả hai.
 */
public record VariantPrice(Money price, @Nullable Money compareAtPrice) implements ValueObject {

    public VariantPrice {
        Objects.requireNonNull(price, "price");
        if (price.amount() == 0) {
            throw new InvalidProductDataException("price", "Giá bán phải lớn hơn 0.");
        }
        // US-30 #2, SRS-CAT-15: lỗi gắn trường compareAtPrice
        if (compareAtPrice != null && !compareAtPrice.isGreaterThan(price)) {
            throw new InvalidProductDataException("compareAtPrice", "Giá so sánh phải lớn hơn giá bán.");
        }
    }

    /**
     * Dựng từ số người dùng gửi (đồng). Số âm không dựng được {@link Money} ({@code IllegalArgumentException}), nên
     * chặn trước và báo lỗi theo trường như các luật giá khác.
     */
    public static VariantPrice of(long price, @Nullable Long compareAtPrice) {
        return new VariantPrice(
                money(price, "price"), compareAtPrice == null ? null : money(compareAtPrice, "compareAtPrice"));
    }

    private static Money money(long amount, String field) {
        if (amount < 0) {
            throw new InvalidProductDataException(field, "Giá không được âm.");
        }
        return Money.of(amount);
    }

    /**
     * % giảm hiển thị = {@code floor((compareAt − price) × 100 / compareAt)} (SRS-CAT-05, US-06 #2); 0 khi không có giá
     * so sánh. Chia số nguyên dương trong Java là làm tròn xuống, đúng chữ "floor" của SRS: 250.000 → 199.000 là 20,4%,
     * hiển thị 20%, không làm tròn lên thành mức giảm khách không thật sự được.
     */
    public int discountPercent() {
        if (compareAtPrice == null) {
            return 0;
        }
        long saved = compareAtPrice.minus(price).amount();
        return (int) (Math.multiplyExact(saved, 100) / compareAtPrice.amount());
    }
}
