package com.fashionshop.catalog.listing.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class SearchTextTest {

    @Test
    void bo_dau_va_doi_d_gach_thanh_d_chu_thuong() {
        assertThat(SearchText.normalize("Áo thun Đường phố Nữ")).isEqualTo("ao thun duong pho nu");
    }

    @Test
    void dau_chong_nhieu_lop_cung_bo_het() {
        assertThat(SearchText.normalize("Giày chạy bộ Ưu Việt Ế Ẩm")).isEqualTo("giay chay bo uu viet e am");
    }

    @Test
    void gop_khoang_trang_lien_tiep_va_bo_dau_cuoi_giu_dau_cau() {
        assertThat(SearchText.normalize("  Đen  /\tTrắng \n")).isEqualTo("den / trang");
    }

    @Test
    void of_ghep_cac_phan_bang_mot_khoang_trang() {
        assertThat(SearchText.of("Áo thun", "Đen", "Nam")).isEqualTo(new SearchText("ao thun den nam"));
    }

    @Test
    void constructor_chi_nhan_chuoi_da_chuan_hoa() {
        assertThatIllegalArgumentException().isThrownBy(() -> new SearchText("Áo thun"));
        assertThatIllegalArgumentException().isThrownBy(() -> new SearchText("ao  thun"));
    }
}
