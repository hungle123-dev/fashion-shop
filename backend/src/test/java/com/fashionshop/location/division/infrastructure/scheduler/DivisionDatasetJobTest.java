package com.fashionshop.location.division.infrastructure.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand.ProvinceInput;
import com.fashionshop.location.division.application.dto.LoadDivisionDatasetCommand.WardInput;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import tools.jackson.databind.json.JsonMapper;

/**
 * Đọc file thật trong {@code src/main/resources} thành lệnh, không cần database. Việc kiểm hợp lệ (mã trùng, tên rỗng)
 * do domain làm; {@code LocationModuleIT} nạp file thật qua cả chuỗi.
 */
class DivisionDatasetJobTest {

    /** Quyết định 19/2025/QĐ-TTg: 34 tỉnh, 3.321 xã; các nghị quyết tới 388/NQ-UBTVQH16 không thêm, bớt đơn vị nào. */
    private static final int PROVINCES = 34;

    private static final int WARDS = 3321;

    @Test
    void doc_file_that_du_34_tinh_3321_xa_kem_phien_ban_va_nguon() throws Exception {
        LoadDivisionDatasetCommand command =
                jobReading("seed/locations/2026-09-20.json").readCommand();

        assertThat(command.version()).isEqualTo("2026-09-20");
        assertThat(command.source()).contains("19/2025/QĐ-TTg");
        assertThat(command.provinces()).hasSize(PROVINCES);
        assertThat(command.provinces().stream()
                        .mapToInt(province -> province.wards().size())
                        .sum())
                .isEqualTo(WARDS);
        assertThat(command.provinces().getFirst())
                .extracting(ProvinceInput::code, ProvinceInput::name)
                .containsExactly("01", "Thành phố Hà Nội");
        assertThat(command.provinces().stream()
                        .filter(province -> province.code().equals("79"))
                        .flatMap(province -> province.wards().stream()))
                .contains(new WardInput("26743", "Phường Bến Thành"));
    }

    @Test
    void doc_file_thu_nho() throws Exception {
        LoadDivisionDatasetCommand command =
                jobReading("seed/locations/test-v1.json").readCommand();

        assertThat(command.version()).isEqualTo("2026-01-01");
        assertThat(command.provinces()).extracting(ProvinceInput::code).containsExactly("01", "79");
    }

    private static DivisionDatasetJob jobReading(String path) {
        return new DivisionDatasetJob(command -> null, JsonMapper.builder().build(), new ClassPathResource(path));
    }
}
