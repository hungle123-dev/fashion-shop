package com.fashionshop.catalog.listing.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SearchTermsTest {

    @Test
    void US04_AC1_khong_phan_biet_hoa_thuong_va_dau() {
        assertThat(SearchTerms.parse("  Áo THUN  Đỏ ").words()).containsExactly("ao", "thun", "do");
    }

    @Test
    void tu_trung_sau_chuan_hoa_chi_giu_mot() {
        assertThat(SearchTerms.parse("áo Ao ÁO thun").words()).containsExactly("ao", "thun");
    }

    @Test
    void toi_da_8_tu() {
        assertThat(SearchTerms.parse("a b c d e f g h i j").words())
                .containsExactly("a", "b", "c", "d", "e", "f", "g", "h");
    }

    @Test
    void US04_AC5_chi_dung_100_ky_tu_dau() {
        // 99 chữ x, một khoảng trắng, rồi "thun": "thun" nằm ngoài 100 ký tự đầu
        String raw = "x".repeat(99) + " thun";

        assertThat(SearchTerms.parse(raw).words()).containsExactly("x".repeat(99));
    }

    @Test
    void cat_100_ky_tu_truoc_khi_bo_dau() {
        // "ế" NFD thành 3 code point; cắt trên chuỗi khách gõ nên 100 chữ "ế" vẫn đủ 100 chữ "e"
        assertThat(SearchTerms.parse("ế".repeat(150)).words()).containsExactly("e".repeat(100));
    }

    @Test
    void khoang_trang_dau_cuoi_khong_tinh_vao_100_ky_tu() {
        assertThat(SearchTerms.parse(" ".repeat(50) + "y".repeat(100)).words()).containsExactly("y".repeat(100));
    }

    @Test
    void cau_tim_kiem_cho_do_giong_la_cac_tu_ghep_bang_khoang_trang() {
        assertThat(SearchTerms.parse("Áo   thun").joined()).isEqualTo("ao thun");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "\t\n", "\u0301", " \u0301\u0300 "})
    void rong_sau_chuan_hoa_thi_khong_co_tu(String raw) {
        assertThat(SearchTerms.hasWords(raw)).isFalse();
        assertThatIllegalArgumentException().isThrownBy(() -> SearchTerms.parse(raw));
    }

    @Test
    void co_chu_thi_co_tu() {
        assertThat(SearchTerms.hasWords(" đ ")).isTrue();
    }

    @Test
    void dung_truc_tiep_tu_chua_chuan_hoa_la_loi_lap_trinh() {
        assertThatIllegalArgumentException().isThrownBy(() -> new SearchTerms(List.of("Áo")));
        assertThatIllegalArgumentException().isThrownBy(() -> new SearchTerms(List.of("ao thun")));
        assertThatIllegalArgumentException().isThrownBy(() -> new SearchTerms(List.of()));
    }
}
