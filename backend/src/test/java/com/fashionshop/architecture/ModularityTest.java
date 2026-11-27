package com.fashionshop.architecture;

import com.fashionshop.ShopApplication;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/** ARCH-01: không vòng phụ thuộc (kể cả qua kiểu sự kiện), chỉ dùng named interface đã khai (SRS-DEC-11, 12). */
class ModularityTest {

    private final ApplicationModules modules = ApplicationModules.of(ShopApplication.class);

    @Test
    void ranh_gioi_module_hop_le() {
        modules.verify();
    }

    @Test
    void sinh_tai_lieu_module() {
        new Documenter(modules).writeModulesAsPlantUml().writeIndividualModulesAsPlantUml();
    }
}
