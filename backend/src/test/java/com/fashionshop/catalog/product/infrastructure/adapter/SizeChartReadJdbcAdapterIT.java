package com.fashionshop.catalog.product.infrastructure.adapter;

import static com.fashionshop.catalog.product.fixtures.ProductFixtures.uuid;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * Đọc bảng size thật từ PostgreSQL: hai cột {@code jsonb} ra đúng thứ tự cột, dòng, ô (US-09). Slice JDBC không có
 * Jackson nên nạp thêm auto-config của nó, để adapter dùng đúng {@code JsonMapper} như khi chạy thật.
 */
@DataJdbcTest
@ImportAutoConfiguration(JacksonAutoConfiguration.class)
@Import({TestcontainersConfiguration.class, SizeChartReadJdbcAdapter.class})
class SizeChartReadJdbcAdapterIT {

    private final SizeChartReadJdbcAdapter adapter;
    private final JdbcClient jdbc;

    SizeChartReadJdbcAdapterIT(SizeChartReadJdbcAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @Test
    void US09_doc_du_ten_cot_dong_theo_thu_tu_luu() {
        jdbc.sql("""
                        INSERT INTO catalog.size_chart (id, name, size_system, columns, rows)
                        VALUES (:id, 'Nữ', 'Quốc tế', '["Size", "Ngực (cm)", "Eo (cm)"]',
                                '[["S", "80 - 84", "62 - 66"], ["M", "84 - 88", "66 - 70"]]')
                        """).param("id", uuid(60)).update();

        assertThat(adapter.findById(new SizeChartId(uuid(60))))
                .contains(new SizeChartView(
                        "Nữ",
                        List.of("Size", "Ngực (cm)", "Eo (cm)"),
                        List.of(List.of("S", "80 - 84", "62 - 66"), List.of("M", "84 - 88", "66 - 70"))));
    }

    @Test
    void id_khong_co_thi_rong() {
        assertThat(adapter.findById(new SizeChartId(uuid(61)))).isEmpty();
    }
}
