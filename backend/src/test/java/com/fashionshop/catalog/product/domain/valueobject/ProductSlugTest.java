package com.fashionshop.catalog.product.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.product.domain.exception.InvalidProductDataException;
import com.fashionshop.common.domain.error.DomainException.FieldError;
import org.junit.jupiter.api.Test;

class ProductSlugTest {

    @Test
    void bo_dau_tieng_viet_va_doi_d_gach_thanh_d() {
        assertThat(ProductSlug.fromName("Áo thun Đường phố")).isEqualTo(new ProductSlug("ao-thun-duong-pho"));
    }

    @Test
    void moi_cum_ky_tu_khac_chu_so_thanh_mot_gach_va_bo_gach_dau_cuoi() {
        assertThat(ProductSlug.fromName("  Quần short — 2 lớp (Nam)!  "))
                .isEqualTo(new ProductSlug("quan-short-2-lop-nam"));
    }

    @Test
    void cat_con_120_ky_tu_va_khong_de_gach_o_cuoi() {
        String name = "a".repeat(119) + " bcd";

        ProductSlug slug = ProductSlug.fromName(name);

        assertThat(slug.value()).isEqualTo("a".repeat(119));
    }

    @Test
    void tu_choi_ten_khong_co_chu_hay_so() {
        assertThatThrownBy(() -> ProductSlug.fromName("!!! ---"))
                .isInstanceOfSatisfying(
                        InvalidProductDataException.class,
                        e -> assertThat(e.fieldErrors())
                                .extracting(FieldError::field)
                                .containsExactly("name"));
    }

    @Test
    void constructor_chi_nhan_slug_da_chuan() {
        assertThatIllegalArgumentException().isThrownBy(() -> new ProductSlug("Ao-Thun"));
        assertThatIllegalArgumentException().isThrownBy(() -> new ProductSlug("ao--thun"));
    }
}
