package com.fashionshop.location.division.infrastructure.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.location.division.application.port.driving.LoadDivisionDatasetUseCase;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.TestPropertySource;
import tools.jackson.databind.json.JsonMapper;

/**
 * Ứng dụng đầy đủ khởi động với file thử nhỏ thay cho file thật ({@code shop.location.dataset}), nên context và
 * container Postgres riêng. Hai test không phụ thuộc thứ tự: chạy lại file cũ không bao giờ ghi gì.
 */
@SpringBootTest
@TestPropertySource(properties = "shop.location.dataset=classpath:seed/locations/test-v1.json")
@Import(TestcontainersConfiguration.class)
class DivisionDatasetJobIT {

    private final DivisionDatasetJob job;
    private final LoadDivisionDatasetUseCase loadDataset;
    private final JsonMapper jsonMapper;
    private final JdbcClient jdbc;

    DivisionDatasetJobIT(
            DivisionDatasetJob job, LoadDivisionDatasetUseCase loadDataset, JsonMapper jsonMapper, JdbcClient jdbc) {
        this.job = job;
        this.loadDataset = loadDataset;
        this.jsonMapper = jsonMapper;
        this.jdbc = jdbc;
    }

    @Test
    void khoi_dong_lai_cung_phien_ban_khong_ghi_gi() throws Exception {
        List<Map<String, Object>> before = snapshot();

        job.run(null);

        assertThat(snapshot()).isEqualTo(before);
        assertThat(jdbc.sql("SELECT count(*) FROM location.dataset_version WHERE version = '2026-01-01'")
                        .query(Long.class)
                        .single())
                .isEqualTo(1);
    }

    @Test
    void file_moi_hon_doi_ten_them_phuong_moi_tat_phuong_thieu_khong_xoa() throws Exception {
        assertThat(wardRow("00008")).containsEntry("active", true);

        jobReading("seed/locations/test-v2.json").run(null);

        assertThat(jdbc.sql("SELECT code FROM location.province ORDER BY sort_order")
                        .query(String.class)
                        .list())
                .containsExactly("79", "01");
        assertThat(jdbc.sql("SELECT name FROM location.province WHERE code = '01'")
                        .query(String.class)
                        .single())
                .isEqualTo("Thủ đô Hà Nội");
        assertThat(wardRow("00025")).containsEntry("name", "Phường Giảng Võ").containsEntry("active", true);
        // Không còn trong file v2: vẫn còn dòng, tên giữ nguyên, chỉ tắt
        assertThat(wardRow("00008")).containsEntry("name", "Phường Ngọc Hà").containsEntry("active", false);
        assertThat(wardRow("26734")).containsEntry("active", false);
        assertThat(jdbc.sql("SELECT max(version) FROM location.dataset_version")
                        .query(String.class)
                        .single())
                .isEqualTo("2026-06-01");
    }

    private DivisionDatasetJob jobReading(String path) {
        return new DivisionDatasetJob(loadDataset, jsonMapper, new ClassPathResource(path));
    }

    private Map<String, Object> wardRow(String code) {
        return jdbc.sql("SELECT name, active FROM location.ward WHERE code = :code")
                .param("code", code)
                .query()
                .singleRow();
    }

    private List<Map<String, Object>> snapshot() {
        return jdbc.sql("""
                        SELECT w.code, w.name, w.active, p.name AS province, p.sort_order
                        FROM location.ward w JOIN location.province p ON p.code = w.province_code
                        ORDER BY w.code""").query().listOfRows();
    }
}
