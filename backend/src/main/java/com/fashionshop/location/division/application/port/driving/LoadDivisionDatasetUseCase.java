package com.fashionshop.location.division.application.port.driving;

import com.fashionshop.common.domain.usecase.UseCase;
import com.fashionshop.location.division.application.dto.DivisionDatasetLoadView;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand;

/**
 * Nạp file đơn vị hành chính nếu mới hơn phiên bản đang có (SRS-LOC-01). Gọi lúc khởi động.
 *
 * @throws IllegalArgumentException file sai: mã sai định dạng hoặc trùng, tên rỗng, phiên bản sai dạng
 * @throws IllegalStateException file thiếu tỉnh đang có trong database
 */
public interface LoadDivisionDatasetUseCase extends UseCase<LoadDivisionDatasetCommand, DivisionDatasetLoadView> {}
