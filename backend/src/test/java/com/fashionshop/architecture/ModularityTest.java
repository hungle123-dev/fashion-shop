package com.fashionshop.architecture;

import com.fashionshop.ShopApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/**
 * ARCH-01: không vòng phụ thuộc giữa module (tính cả kiểu sự kiện), chỉ dùng named interface và chỉ phụ thuộc module
 * đã khai trong allowedDependencies (SRS-CODE-04 – 06).
 */
class ModularityTest {

    @Test
    void ARCH_01_ranh_gioi_module_hop_le() {
        ApplicationModules.of(ShopApplication.class).verify();
    }
}
