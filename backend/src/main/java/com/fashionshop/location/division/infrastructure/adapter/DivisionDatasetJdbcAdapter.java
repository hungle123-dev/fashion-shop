package com.fashionshop.location.division.infrastructure.adapter;

import com.fashionshop.location.division.application.port.driven.DivisionDatasetPort;
import com.fashionshop.location.division.domain.valueobject.DatasetVersion;
import com.fashionshop.location.division.domain.valueobject.Province;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.Ward;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Ghi file đơn vị hành chính (SRS-LOC-01). Thêm, sửa bằng {@code INSERT … ON CONFLICT DO UPDATE}, gửi theo lô
 * ({@code NamedParameterJdbcTemplate.batchUpdate}) vì có vài nghìn phường mà {@code JdbcClient} không gửi lô được.
 * Không có câu {@code DELETE} nào: phường không còn trong file chỉ bị tắt.
 */
@Component
class DivisionDatasetJdbcAdapter implements DivisionDatasetPort {

    /** {@code EXCLUSIVE} xung đột với chính nó nên bản nạp thứ hai phải chờ, nhưng vẫn cho {@code SELECT}. */
    private static final String LOCK = "LOCK TABLE location.dataset_version IN EXCLUSIVE MODE";

    private static final String UPSERT_PROVINCE = """
            INSERT INTO location.province (code, name, sort_order) VALUES (:code, :name, :sortOrder)
            ON CONFLICT (code) DO UPDATE SET name = EXCLUDED.name, sort_order = EXCLUDED.sort_order""";

    /** {@code active = EXCLUDED.active}: phường từng bị tắt mà có lại trong file mới thì được bật lại. */
    private static final String UPSERT_WARD = """
            INSERT INTO location.ward (code, province_code, name, active) VALUES (:code, :provinceCode, :name, :active)
            ON CONFLICT (code) DO UPDATE
               SET province_code = EXCLUDED.province_code, name = EXCLUDED.name, active = EXCLUDED.active""";

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batch;

    DivisionDatasetJdbcAdapter(JdbcClient jdbc, NamedParameterJdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    @Override
    public void lockVersions() {
        jdbc.sql(LOCK).update();
    }

    @Override
    public Optional<DatasetVersion> latestVersion() {
        return jdbc.sql("SELECT max(version) FROM location.dataset_version")
                .query(String.class)
                .optional()
                .map(DatasetVersion::parse);
    }

    @Override
    public Set<ProvinceCode> provinceCodes() {
        return new HashSet<>(jdbc.sql("SELECT code FROM location.province")
                .query((row, rowNumber) -> new ProvinceCode(row.getString("code")))
                .list());
    }

    @Override
    public void upsertProvinces(List<Province> provinces) {
        batch.batchUpdate(
                UPSERT_PROVINCE,
                provinces.stream()
                        .map(province -> new MapSqlParameterSource()
                                .addValue("code", province.code().value())
                                .addValue("name", province.name())
                                .addValue("sortOrder", province.sortOrder()))
                        .toArray(SqlParameterSource[]::new));
    }

    @Override
    public void upsertWards(List<Ward> wards) {
        batch.batchUpdate(
                UPSERT_WARD,
                wards.stream()
                        .map(ward -> new MapSqlParameterSource()
                                .addValue("code", ward.code().value())
                                .addValue("provinceCode", ward.provinceCode().value())
                                .addValue("name", ward.name())
                                .addValue("active", ward.active()))
                        .toArray(SqlParameterSource[]::new));
    }

    /** Mảng truyền dạng {@code String[]} rồi {@code CAST}, như các adapter của catalog. */
    @Override
    public int deactivateWardsNotIn(Set<WardCode> kept) {
        return jdbc.sql("UPDATE location.ward SET active = false WHERE active AND code <> ALL(CAST(:kept AS text[]))")
                .param("kept", kept.stream().map(WardCode::value).toArray(String[]::new))
                .update();
    }

    @Override
    public void recordVersion(DatasetVersion version, String source, Instant loadedAt) {
        jdbc.sql("""
                        INSERT INTO location.dataset_version (version, source, loaded_at)
                        VALUES (:version, :source, :loadedAt)""")
                .param("version", version.text())
                .param("source", source)
                .param("loadedAt", loadedAt.atOffset(ZoneOffset.UTC))
                .update();
    }
}
