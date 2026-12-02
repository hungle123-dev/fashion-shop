package com.fashionshop.location.division.infrastructure.adapter;

import static com.fashionshop.location.division.fixtures.DivisionFixtures.province;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.ward;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.location.division.domain.valueobject.DatasetVersion;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Slice JDBC không quét {@code @Component}, nên import adapter (SRS 12 mục 12). Mỗi test rollback sau khi chạy. */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, DivisionDatasetJdbcAdapter.class})
class DivisionDatasetJdbcAdapterIT {

    private final DivisionDatasetJdbcAdapter adapter;
    private final JdbcClient jdbc;

    DivisionDatasetJdbcAdapterIT(DivisionDatasetJdbcAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @Test
    void chua_nap_lan_nao_thi_khong_co_phien_ban() {
        adapter.lockVersions();

        assertThat(adapter.latestVersion()).isEmpty();
        assertThat(adapter.provinceCodes()).isEmpty();
    }

    @Test
    void phien_ban_lon_nhat_la_ngay_moi_nhat() {
        adapter.recordVersion(DatasetVersion.parse("2026-09-20"), "Nguồn B", Instant.parse("2026-12-01T00:00:00Z"));
        adapter.recordVersion(DatasetVersion.parse("2025-07-01"), "Nguồn A", Instant.parse("2026-12-02T00:00:00Z"));

        assertThat(adapter.latestVersion()).contains(DatasetVersion.parse("2026-09-20"));
    }

    @Test
    void upsert_them_moi_roi_sua_ten_va_thu_tu_theo_ma() {
        adapter.upsertProvinces(List.of(province("01", "Thành phố Hà Nội", 0), province("79", "TP. HCM", 1)));
        adapter.upsertProvinces(List.of(province("79", "Thành phố Hồ Chí Minh", 0)));

        assertThat(adapter.provinceCodes()).containsExactlyInAnyOrder(new ProvinceCode("01"), new ProvinceCode("79"));
        assertThat(provinceRow("79"))
                .containsEntry("name", "Thành phố Hồ Chí Minh")
                .containsEntry("sort_order", 0);
    }

    @Test
    void phuong_khong_con_trong_file_bi_tat_khong_bi_xoa_va_co_lai_thi_bat_lai() {
        adapter.upsertProvinces(List.of(province("01", "Thành phố Hà Nội", 0)));
        adapter.upsertWards(List.of(
                ward("00004", "01", "Phường Ba Đình", true),
                ward("00008", "01", "Phường Ngọc Hà", true),
                ward("00025", "01", "Phường Giảng Võ", true)));

        int deactivated = adapter.deactivateWardsNotIn(Set.of(new WardCode("00004")));

        assertThat(deactivated).isEqualTo(2);
        assertThat(activeByCode())
                .containsExactlyInAnyOrderEntriesOf(Map.of("00004", true, "00008", false, "00025", false));

        // Lần nạp sau có lại 00008: upsert bật lại; tắt lần nữa không đếm phường đã tắt sẵn
        adapter.upsertWards(List.of(ward("00008", "01", "Phường Ngọc Hà", true)));
        assertThat(adapter.deactivateWardsNotIn(Set.of(new WardCode("00004"), new WardCode("00008"))))
                .isZero();
        assertThat(activeByCode()).containsEntry("00008", true).containsEntry("00025", false);
    }

    @Test
    void ghi_phien_ban_kem_nguon_va_thoi_diem_nap() {
        adapter.recordVersion(DatasetVersion.parse("2026-09-20"), "QĐ 19/2025", Instant.parse("2026-12-02T03:00:00Z"));

        assertThat(jdbc.sql("SELECT source, loaded_at FROM location.dataset_version WHERE version = '2026-09-20'")
                        .query((row, n) -> row.getString("source") + " @ "
                                + row.getObject("loaded_at", OffsetDateTime.class)
                                        .toInstant())
                        .single())
                .isEqualTo("QĐ 19/2025 @ 2026-12-02T03:00:00Z");
    }

    private Map<String, Object> provinceRow(String code) {
        return jdbc.sql("SELECT name, sort_order FROM location.province WHERE code = :code")
                .param("code", code)
                .query()
                .singleRow();
    }

    private Map<String, Boolean> activeByCode() {
        return jdbc
                .sql("SELECT code, active FROM location.ward")
                .query((row, n) -> Map.entry(row.getString("code"), row.getBoolean("active")))
                .list()
                .stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}
