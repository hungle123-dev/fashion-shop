package com.fashionshop.location.division.infrastructure.adapter;

import com.fashionshop.location.division.application.port.driven.DivisionReadPort;
import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Đọc đơn vị hành chính bằng {@code JdbcClient} (SRS-CODE-17). Không lọc {@code active}, không sắp phường: đó là luật
 * của {@code WardSelectionPolicy}. Mã trong database đã được kiểm lúc nạp, nên dựng value object thẳng.
 */
@Component
class DivisionReadJdbcAdapter implements DivisionReadPort {

    private static final String SELECT_PROVINCE = "SELECT code, name, sort_order FROM location.province";
    private static final String SELECT_WARD = "SELECT code, province_code, name, active FROM location.ward";

    private final JdbcClient jdbc;

    DivisionReadJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Thứ tự hiển thị là dữ liệu đã lưu ({@code sort_order}), không phải luật, nên sắp ngay trong SQL. */
    @Override
    public List<Province> findProvinces() {
        return jdbc.sql(SELECT_PROVINCE + " ORDER BY sort_order, code")
                .query((row, rowNumber) -> toProvince(row))
                .list();
    }

    @Override
    public Optional<Province> findProvince(ProvinceCode code) {
        return jdbc.sql(SELECT_PROVINCE + " WHERE code = :code")
                .param("code", code.value())
                .query((row, rowNumber) -> toProvince(row))
                .optional();
    }

    @Override
    public List<Ward> findWardsOf(ProvinceCode province) {
        return jdbc.sql(SELECT_WARD + " WHERE province_code = :province")
                .param("province", province.value())
                .query((row, rowNumber) -> toWard(row))
                .list();
    }

    @Override
    public Optional<Ward> findWard(WardCode code) {
        return jdbc.sql(SELECT_WARD + " WHERE code = :code")
                .param("code", code.value())
                .query((row, rowNumber) -> toWard(row))
                .optional();
    }

    private static Province toProvince(ResultSet row) throws SQLException {
        return new Province(new ProvinceCode(row.getString("code")), row.getString("name"), row.getInt("sort_order"));
    }

    private static Ward toWard(ResultSet row) throws SQLException {
        return new Ward(
                new WardCode(row.getString("code")),
                new ProvinceCode(row.getString("province_code")),
                row.getString("name"),
                row.getBoolean("active"));
    }
}
