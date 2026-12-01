package com.fashionshop.catalog.product.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Optional;
import java.util.random.RandomGenerator;
import java.util.regex.Pattern;

/**
 * Mã biến thể: 6 ký tự từ {@code 23456789abcdefghjkmnpqrstuvwxyz}, sinh ngẫu nhiên, duy nhất, không đổi (SRS-CAT-04).
 * Là phần cuối URL trang sản phẩm, nên đổi tên sản phẩm không làm gãy link (SRS-CAT-06).
 *
 * <p>Bảng chữ bỏ {@code 0 1 i l o} vì dễ đọc nhầm với nhau. 31 ký tự, 6 vị trí: 31⁶ ≈ 887 triệu mã, trùng rất hiếm;
 * service vẫn kiểm trùng và sinh lại, cột {@code variant.code} có {@code UNIQUE} chặn lần cuối.
 */
public record VariantCode(String value) implements ValueObject {

    static final String ALPHABET = "23456789abcdefghjkmnpqrstuvwxyz";
    static final int LENGTH = 6;
    private static final Pattern FORMAT = Pattern.compile("[" + ALPHABET + "]{" + LENGTH + "}");

    public VariantCode {
        if (!FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("Mã biến thể sai định dạng: " + value);
        }
    }

    /** Mã từ bên ngoài (URL, module khác): rỗng khi sai định dạng thay vì ném lỗi, nơi gọi tự quyết thành 404. */
    public static Optional<VariantCode> parse(String raw) {
        return FORMAT.matcher(raw).matches() ? Optional.of(new VariantCode(raw)) : Optional.empty();
    }

    /** Nhận nguồn ngẫu nhiên từ ngoài, để test truyền nguồn có seed cố định và biết trước kết quả. */
    public static VariantCode random(RandomGenerator random) {
        StringBuilder code = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return new VariantCode(code.toString());
    }
}
