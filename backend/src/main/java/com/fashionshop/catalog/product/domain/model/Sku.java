package com.fashionshop.catalog.product.domain.model;

import com.fashionshop.catalog.product.domain.valueobject.SizeLabel;
import com.fashionshop.catalog.product.domain.valueobject.SkuCode;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.common.domain.model.Entity;
import java.time.Instant;
import java.util.Objects;

/**
 * Một size của biến thể, đơn vị nhỏ nhất để bán và giữ tồn kho. Bất biến: mã và size không đổi sau khi tạo
 * (RULE-CAT-08); bỏ một size là xoá SKU (SRS-CAT-15), không sửa.
 */
public final class Sku extends Entity<SkuId> {

    private final SkuId id;
    private final SkuCode code;
    private final SizeLabel size;
    private final int sizeSort;
    private final Instant createdAt;

    private Sku(SkuId id, SkuCode code, SizeLabel size, int sizeSort, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.code = Objects.requireNonNull(code, "code");
        this.size = Objects.requireNonNull(size, "size");
        this.sizeSort = sizeSort;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    /** Chỉ {@link Variant} tạo SKU, để luật không trùng size nằm ở một chỗ. */
    static Sku create(SkuId id, SkuCode code, SizeLabel size, int sizeSort, Instant now) {
        return new Sku(id, code, size, sizeSort, now);
    }

    /** Dựng lại từ lưu trữ, chỉ mapper gọi (SRS-CODE-10, ARCH-10). */
    public static Sku restore(SkuId id, SkuCode code, SizeLabel size, int sizeSort, Instant createdAt) {
        return new Sku(id, code, size, sizeSort, createdAt);
    }

    @Override
    public SkuId id() {
        return id;
    }

    public SkuCode code() {
        return code;
    }

    public SizeLabel size() {
        return size;
    }

    /** Thứ tự hiển thị trong biến thể (S, M, L…), bằng vị trí trong danh sách size lúc tạo. */
    public int sizeSort() {
        return sizeSort;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
