package com.fashionshop.location.division.infrastructure.adapter;

import static com.fashionshop.location.division.fixtures.DivisionFixtures.province;
import static com.fashionshop.location.division.fixtures.DivisionFixtures.ward;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.location.division.domain.valueobject.ProvinceCode;
import com.fashionshop.location.division.domain.valueobject.WardCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

@DataJdbcTest
@Import({TestcontainersConfiguration.class, DivisionReadJdbcAdapter.class})
class DivisionReadJdbcAdapterIT {

    private final DivisionReadJdbcAdapter adapter;
    private final JdbcClient jdbc;

    DivisionReadJdbcAdapterIT(DivisionReadJdbcAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void napDuLieu() {
        insertProvince("79", "Thành phố Hồ Chí Minh", 1);
        insertProvince("01", "Thành phố Hà Nội", 0);
        insertWard("26743", "79", "Phường Bến Thành", true);
        insertWard("26737", "79", "Phường Đã Nhập", false);
        insertWard("00004", "01", "Phường Ba Đình", true);
    }

    @Test
    void tinh_theo_sort_order() {
        assertThat(adapter.findProvinces())
                .containsExactly(province("01", "Thành phố Hà Nội", 0), province("79", "Thành phố Hồ Chí Minh", 1));
        assertThat(adapter.findProvince(new ProvinceCode("79"))).contains(province("79", "Thành phố Hồ Chí Minh", 1));
        assertThat(adapter.findProvince(new ProvinceCode("99"))).isEmpty();
    }

    @Test
    void phuong_cua_tinh_tra_ca_phuong_khong_hoat_dong_de_domain_loc() {
        assertThat(adapter.findWardsOf(new ProvinceCode("79")))
                .containsExactlyInAnyOrder(
                        ward("26743", "79", "Phường Bến Thành", true), ward("26737", "79", "Phường Đã Nhập", false));
    }

    @Test
    void tim_phuong_theo_ma_ke_ca_khong_hoat_dong() {
        assertThat(adapter.findWard(new WardCode("26737"))).contains(ward("26737", "79", "Phường Đã Nhập", false));
        assertThat(adapter.findWard(new WardCode("99999"))).isEmpty();
    }

    private void insertProvince(String code, String name, int sortOrder) {
        jdbc.sql("INSERT INTO location.province (code, name, sort_order) VALUES (:code, :name, :sortOrder)")
                .param("code", code)
                .param("name", name)
                .param("sortOrder", sortOrder)
                .update();
    }

    private void insertWard(String code, String provinceCode, String name, boolean active) {
        jdbc.sql("""
                        INSERT INTO location.ward (code, province_code, name, active)
                        VALUES (:code, :provinceCode, :name, :active)""")
                .param("code", code)
                .param("provinceCode", provinceCode)
                .param("name", name)
                .param("active", active)
                .update();
    }
}
