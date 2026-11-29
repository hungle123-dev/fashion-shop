package com.fashionshop.catalog.listing.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class SizeOrderTest {

    @Test
    void mau_thieu_size_dau_khong_lam_lech_thu_tu() {
        // Áo thun cổ tròn mẫu: Đen S–XL, Navy thiếu S. Lấy vị trí nhỏ nhất sẽ ra M, S, L, XL
        List<String> order = SizeOrder.merge(List.of(List.of("S", "M", "L", "XL"), List.of("M", "L", "XL")));

        assertThat(order).containsExactly("S", "M", "L", "XL");
    }

    @Test
    void ghep_thong_tin_dung_truoc_tu_nhieu_mau() {
        // Không màu nào đủ cả bốn size, nhưng ghép lại vẫn ra một thứ tự
        List<String> order = SizeOrder.merge(List.of(List.of("M", "L"), List.of("S", "M"), List.of("L", "XL")));

        assertThat(order).containsExactly("S", "M", "L", "XL");
    }

    @Test
    void nhom_size_khong_so_duoc_voi_nhau_thi_giu_theo_lan_dau_xuat_hien() {
        List<String> order = SizeOrder.merge(
                List.of(List.of("S", "M", "L"), List.of("29", "30"), List.of("39", "40"), List.of("M", "XL")));

        assertThat(order).containsExactly("S", "M", "L", "XL", "29", "30", "39", "40");
    }

    @Test
    void du_lieu_mau_thuan_van_ra_du_size_khong_lap_vo_han() {
        List<String> order = SizeOrder.merge(List.of(List.of("S", "M"), List.of("M", "S")));

        assertThat(order).containsExactly("S", "M");
    }

    @Test
    void khong_co_mau_nao_thi_rong() {
        assertThat(SizeOrder.merge(List.of())).isEmpty();
    }
}
