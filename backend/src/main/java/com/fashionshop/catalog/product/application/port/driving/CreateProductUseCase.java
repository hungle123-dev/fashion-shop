package com.fashionshop.catalog.product.application.port.driving;

import com.fashionshop.catalog.product.application.dto.CreateProductCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.common.domain.usecase.UseCase;

/**
 * Tạo sản phẩm {@code DRAFT} kèm màu và size (SRS-CAT-15). Lát FS-13 gọi từ dữ liệu mẫu; controller quản trị
 * ({@code POST /api/admin/v1/products}) dùng lại use case này khi có đăng nhập quản trị (FS-40).
 */
public interface CreateProductUseCase extends UseCase<CreateProductCommand, ProductView> {}
