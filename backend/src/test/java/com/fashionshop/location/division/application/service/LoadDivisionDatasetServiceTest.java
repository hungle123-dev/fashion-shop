package com.fashionshop.location.division.application.service;

import static com.fashionshop.location.division.fixtures.DivisionFixtures.command;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.province;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.provinceInput;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.version1;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.ward;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.wardInput;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.location.division.application.dto.DivisionDatasetLoadView;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class LoadDivisionDatasetServiceTest {

    private final InMemoryDivisions divisions = new InMemoryDivisions();
    private final LoadDivisionDatasetService service = new LoadDivisionDatasetService(
            divisions, Clock.fixed(Instant.parse("2026-12-02T03:00:00Z"), ZoneOffset.UTC));

    @Test
    void lan_dau_nap_toan_bo_va_ghi_phien_ban() {
        DivisionDatasetLoadView result = service.execute(version1());

        assertThat(result).isEqualTo(new DivisionDatasetLoadView("2026-01-01", true, 2, 4, 0));
        assertThat(divisions.findProvinces())
                .containsExactly(province("01", "Thành phố Hà Nội", 0), province("79", "Thành phố Hồ Chí Minh", 1));
        assertThat(divisions.wards.values()).hasSize(4).allMatch(ward -> ward.active());
        assertThat(divisions.versions).containsExactly("2026-01-01");
    }

    @Test
    void file_khong_moi_hon_phien_ban_da_nap_thi_khong_ghi_gi() {
        divisions.loaded("2026-01-01");

        DivisionDatasetLoadView result = service.execute(version1());

        assertThat(result.loaded()).isFalse();
        assertThat(divisions.provinces).isEmpty();
        assertThat(divisions.versions).containsExactly("2026-01-01");
    }

    @Test
    void file_cu_hon_phien_ban_da_nap_cung_bo_qua() {
        divisions.loaded("2026-06-01");

        assertThat(service.execute(version1()).loaded()).isFalse();
        assertThat(divisions.wards).isEmpty();
    }

    @Test
    void file_moi_hon_doi_ten_them_moi_va_tat_phuong_khong_con_trong_file() {
        service.execute(version1());

        DivisionDatasetLoadView result = service.execute(command(
                "2026-06-01",
                provinceInput("79", "Thành phố Hồ Chí Minh", wardInput("26743", "Phường Bến Thành")),
                provinceInput(
                        "01",
                        "Thủ đô Hà Nội",
                        wardInput("00004", "Phường Ba Đình"),
                        wardInput("00025", "Phường Giảng Võ"))));

        assertThat(result).isEqualTo(new DivisionDatasetLoadView("2026-06-01", true, 2, 3, 2));
        assertThat(divisions.findProvinces())
                .containsExactly(province("79", "Thành phố Hồ Chí Minh", 0), province("01", "Thủ đô Hà Nội", 1));
        assertThat(divisions.wards.get(new WardCode("00025"))).isEqualTo(ward("00025", "01", "Phường Giảng Võ", true));
        // Không còn trong file: tắt chứ không xoá, sổ địa chỉ vẫn đọc được tên
        assertThat(divisions.wards.get(new WardCode("00008"))).isEqualTo(ward("00008", "01", "Phường Ngọc Hà", false));
        assertThat(divisions.wards.get(new WardCode("26734"))).isEqualTo(ward("26734", "79", "Phường Sài Gòn", false));
        assertThat(divisions.versions).containsExactly("2026-01-01", "2026-06-01");
    }

    @Test
    void phuong_tung_bi_tat_ma_co_lai_trong_file_moi_thi_bat_lai() {
        divisions
                .with(province("01", "Thành phố Hà Nội", 0))
                .with(ward("00008", "01", "Phường Ngọc Hà", false))
                .loaded("2025-07-01");

        service.execute(version1());

        assertThat(divisions.wards.get(new WardCode("00008")).active()).isTrue();
    }

    @Test
    void tu_choi_file_thieu_tinh_dang_co_va_khong_ghi_gi() {
        divisions.with(province("24", "Thành phố Bắc Ninh", 0)).loaded("2025-07-01");

        assertThatThrownBy(() -> service.execute(version1()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("[24]");
        assertThat(divisions.wards).isEmpty();
        assertThat(divisions.versions).containsExactly("2025-07-01");
    }

    @Test
    void tu_choi_file_sai_truoc_khi_doc_database() {
        // Mã xã 4 chữ số: lỗi ngay khi dựng DivisionDataset, port chưa được gọi (chưa khoá bảng)
        assertThatThrownBy(() -> service.execute(command(
                        "2026-01-01", provinceInput("01", "Thành phố Hà Nội", wardInput("0004", "Phường Ba Đình")))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(divisions.locked).isFalse();
    }
}
