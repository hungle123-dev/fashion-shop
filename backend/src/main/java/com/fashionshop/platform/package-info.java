/**
 * Hạ tầng dùng chung: bảo mật, xử lý lỗi web, đồng hồ. Không import module nghiệp vụ (SRS-GEN-02, ARCH-04).
 * Chỉ các gói được đánh dấu named interface (media, html; thêm khi làm) mới cho module nghiệp vụ dùng (SRS-CODE-06).
 */
@ApplicationModule(displayName = "Platform", allowedDependencies = "shared")
@NullMarked
package com.fashionshop.platform;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
