package com.fashionshop.catalog.product.application.port.driving;

import com.fashionshop.catalog.product.application.dto.ProductView;
import com.fashionshop.catalog.product.application.dto.ReplaceVariantImagesCommand;
import com.fashionshop.common.domain.usecase.UseCase;

/**
 * Thay ảnh của một màu (02-catalog mục 7, US-30 #3). Lát FS-13 gọi từ dữ liệu mẫu; controller quản trị dùng lại khi có
 * đăng nhập quản trị (FS-40) và kho ảnh (SRS-CAT-17).
 */
public interface ReplaceVariantImagesUseCase extends UseCase<ReplaceVariantImagesCommand, ProductView> {}
