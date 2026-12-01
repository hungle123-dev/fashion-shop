package com.fashionshop.catalog.product.application.port.driven;

import com.fashionshop.catalog.product.domain.model.Product;
import com.fashionshop.catalog.product.domain.valueobject.ProductId;
import com.fashionshop.catalog.product.domain.valueobject.SkuId;
import com.fashionshop.catalog.product.domain.valueobject.VariantCode;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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

    /** Mọi sản phẩm, không theo thứ tự nào. Chỉ cho lệnh dựng lại bảng đọc (SRS-CAT-10); catalog vài trăm sản phẩm. */
    List<Product> findAll();

    /** Các sản phẩm có ít nhất một SKU trong {@code skuIds}, nạp đủ aggregate (SkuQueryUseCase). */
    List<Product> findBySkuIds(Set<SkuId> skuIds);

    /** Id mọi SKU, không nạp aggregate. */
    List<SkuId> findAllSkuIds();

    /** Sản phẩm chứa biến thể có mã này, nạp đủ aggregate (trang chi tiết biến thể, SRS-CAT-13). */
    Optional<Product> findByVariantCode(VariantCode code);

    /** Bảng sản phẩm có dòng nào chưa. */
    boolean existsAny();

    /** Mã đã có biến thể nào dùng chưa, để service sinh mã khác (SRS-CAT-04). */
    boolean isVariantCodeTaken(VariantCode code);
}
