package com.fashionshop.catalog;

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class CatalogModuleIT {

    @Test
    void module_khoi_dong_duoc() {}
}
