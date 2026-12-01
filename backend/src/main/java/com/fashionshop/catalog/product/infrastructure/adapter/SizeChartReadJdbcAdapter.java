package com.fashionshop.catalog.product.infrastructure.adapter;

import com.fashionshop.catalog.product.application.dto.SizeChartView;
import com.fashionshop.catalog.product.application.port.driven.SizeChartReadPort;
import com.fashionshop.catalog.product.domain.valueobject.SizeChartId;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Đọc {@code catalog.size_chart}. Hai cột {@code jsonb} lấy ra dạng chữ ({@code ::text}) rồi Jackson đọc thành
 * {@code List}: chỉ một câu đọc nên không cần converter {@code jsonb} cho Spring Data JDBC; phía ghi (FS-48) tự chọn
 * cách lưu.
 */
@Component
class SizeChartReadJdbcAdapter implements SizeChartReadPort {

    private static final TypeReference<List<String>> COLUMNS = new TypeReference<>() {};
    private static final TypeReference<List<List<String>>> ROWS = new TypeReference<>() {};

    private final JdbcClient jdbc;
    private final JsonMapper json;

    SizeChartReadJdbcAdapter(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public Optional<SizeChartView> findById(SizeChartId id) {
        return jdbc.sql(
                        "SELECT name, columns::text AS columns, rows::text AS rows FROM catalog.size_chart WHERE id = :id")
                .param("id", id.value())
                .query((row, rowNumber) -> new SizeChartView(
                        row.getString("name"),
                        json.readValue(row.getString("columns"), COLUMNS),
                        json.readValue(row.getString("rows"), ROWS)))
                .optional();
    }
}
