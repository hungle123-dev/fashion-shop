package com.fashionshop.catalog;

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest(extraIncludes = "common") // bean Clock, IdGenerator, DomainEventPublisher (SRS 12 mục 12)
@Import(TestcontainersConfiguration.class)
class CatalogModuleIT {

    @Test
    void module_khoi_dong_duoc() {}
}
