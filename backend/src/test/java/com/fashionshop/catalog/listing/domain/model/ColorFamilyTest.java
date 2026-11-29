package com.fashionshop.catalog.listing.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

/**
 * Listing giữ bản riêng của 14 nhóm màu (domain không dùng kiểu của product). Test này là sợi dây nối hai bản: thêm,
 * bớt, đổi thứ tự hay đổi nhãn ở product mà quên listing thì đỏ.
 */
class ColorFamilyTest {

    @Test
    void khop_ten_thu_tu_va_nhan_voi_nhom_mau_cua_product() {
        assertThat(Arrays.stream(ColorFamily.values()).map(family -> family.name() + "=" + family.label()))
                .containsExactlyElementsOf(
                        Arrays.stream(com.fashionshop.catalog.product.domain.model.ColorFamily.values())
                                .map(family -> family.name() + "=" + family.label())
                                .toList());
    }
}
