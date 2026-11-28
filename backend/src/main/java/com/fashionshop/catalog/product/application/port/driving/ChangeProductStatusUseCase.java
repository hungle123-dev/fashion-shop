package com.fashionshop.catalog.product.application.port.driving;

import com.fashionshop.catalog.product.application.dto.ChangeProductStatusCommand;
import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.common.domain.usecase.UseCase;

/**
 * Đổi trạng thái sản phẩm theo bảng SRS-CAT-16 (US-31). Lát FS-13 gọi từ dữ liệu mẫu; controller quản trị dùng lại khi
 * có đăng nhập quản trị (FS-40).
 */
public interface ChangeProductStatusUseCase extends UseCase<ChangeProductStatusCommand, ProductView> {}
