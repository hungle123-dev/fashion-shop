package com.fashionshop.catalog.category.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Từng dòng bảng chuẩn hoá tham số path của SRS-CAT-07. */
class CategoryPathTest {

    @Test
    void parse_giu_nguyen_path_da_chuan() {
        assertThat(CategoryPath.parse("nam/giay/chay-bo")).contains(new CategoryPath("nam/giay/chay-bo"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/nam/giay", "nam/giay/", "/nam/giay/"})
    void parse_bo_dau_gach_cheo_o_dau_va_cuoi(String raw) {
        assertThat(CategoryPath.parse(raw)).contains(new CategoryPath("nam/giay"));
    }

    @Test
    void parse_nhan_toi_da_bon_doan() {
        assertThat(CategoryPath.parse("a/b/c/d")).isPresent();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "", // rỗng
                "/", // rỗng sau khi bỏ /
                "//nam", // còn đoạn rỗng sau khi bỏ một / ở đầu
                "nam//giay", // đoạn rỗng
                "a/b/c/d/e", // quá 4 đoạn
                "Nam/giay", // chữ hoa: path do hệ thống sinh, luôn chữ thường
                "ao thun", // khoảng trắng
                "ao_thun", // gạch dưới
                "-ao", // gạch nối ở đầu
                "ao-", // gạch nối ở cuối
                "ao--thun", // hai gạch nối liền
                "áo", // có dấu
                "nam/../admin" // ký tự lạ
            })
    void parse_tra_rong_khi_path_khong_hop_le(String raw) {
        assertThat(CategoryPath.parse(raw)).isEmpty();
    }

    @Test
    void parse_tra_rong_khi_mot_doan_qua_120_ky_tu() {
        assertThat(CategoryPath.parse("a".repeat(121))).isEmpty();
        assertThat(CategoryPath.parse("a".repeat(120))).isPresent();
    }

    @Test
    void parse_nhan_path_dai_nhat_co_the() {
        // 4 đoạn × 120 ký tự + 3 dấu / = 483 < 500 (cột path varchar(500)): mọi path hợp lệ đều vừa cột
        String segment = "a".repeat(120);

        assertThat(CategoryPath.parse(String.join("/", segment, segment, segment, segment)))
                .isPresent();
    }

    @Test
    void parse_tra_rong_khi_qua_500_ky_tu() {
        assertThat(CategoryPath.parse("a/".repeat(5_000))).isEmpty();
    }

    @Test
    void dung_truc_tiep_path_chua_chuan_la_loi_lap_trinh() {
        // Chỉ parse (dữ liệu từ request) và adapter (dữ liệu trong DB, đã chuẩn) dựng CategoryPath
        assertThatIllegalArgumentException().isThrownBy(() -> new CategoryPath("/nam/giay"));
    }
}
