package com.fashionshop.catalog.product.application.port.driven;

import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import java.util.Optional;

/** Kho aggregate {@link Product}: lưu, nạp cả biến thể, ảnh, SKU cùng lúc (SRS-CODE-16). */
public interface ProductRepositoryPort {

    /** Chèn sản phẩm mới kèm toàn bộ bảng con. Trả version mới (0), SRS-CODE-24. */
    int add(Product product);

    /**
     * Ghi lại sản phẩm đã có. Trả version mới; version trong DB khác {@code product.version()} (có người sửa trước)
     * thì ném {@code OptimisticLockingFailureException}, handler chung đổi thành 412 (SRS-CODE-24).
     */
    int update(Product product);

    Optional<Product> findById(ProductId id);

    /** Bảng sản phẩm có dòng nào chưa. */
    boolean existsAny();

    /** Mã đã có biến thể nào dùng chưa, để service sinh mã khác (SRS-CAT-04). */
    boolean isVariantCodeTaken(VariantCode code);
}
