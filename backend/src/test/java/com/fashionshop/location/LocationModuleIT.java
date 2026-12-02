package com.fashionshop.location;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.location.division.application.dto.DivisionView;
import com.fashionshop.location.division.application.port.driving.DivisionQueryUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

/**
 * Module chỉ phụ thuộc {@code common} (SAD 6.2). Khởi động nạp file thật {@code seed/locations/2026-09-20.json} qua
 * cả chuỗi job → use case → domain → adapter, nên file sai thì test này đỏ.
 */
@ApplicationModuleTest(extraIncludes = "common") // bean Clock, IdGenerator, DomainEventPublisher (SRS 12 mục 12)
@Import(TestcontainersConfiguration.class)
class LocationModuleIT {

    private final DivisionQueryUseCase divisionQuery;

    LocationModuleIT(DivisionQueryUseCase divisionQuery) {
        this.divisionQuery = divisionQuery;
    }

    @Test
    void khoi_dong_nap_du_34_tinh() {
        assertThat(divisionQuery.provinces()).hasSize(34);
    }

    @Test
    void resolve_cho_module_khac_phuong_thuoc_dung_tinh() {
        assertThat(divisionQuery.resolve("79", "26743"))
                .contains(new DivisionView("79", "Thành phố Hồ Chí Minh", "26743", "Phường Bến Thành"));
        // 05-ordering bảng kiểm checkout dòng 3: phường không thuộc tỉnh → bên gọi trả VALIDATION_FAILED
        assertThat(divisionQuery.resolve("01", "26743")).isEmpty();
    }
}
