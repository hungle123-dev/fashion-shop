package com.fashionshop.location.division.domain.valueobject;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DatasetVersionTest {

    @Test
    void so_sanh_theo_ngay() {
        DatasetVersion older = DatasetVersion.parse("2025-07-01");
        DatasetVersion newer = DatasetVersion.parse("2026-09-20");

        assertThat(newer.isNewerThan(older)).isTrue();
        assertThat(older.isNewerThan(newer)).isFalse();
        assertThat(newer.isNewerThan(DatasetVersion.parse("2026-09-20"))).isFalse();
    }

    @Test
    void dang_luu_la_yyyy_MM_dd_nen_so_chuoi_cung_dung_thu_tu() {
        assertThat(DatasetVersion.parse("2026-09-20").text()).isEqualTo("2026-09-20");
        assertThat("2025-12-31").isLessThan("2026-01-01");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "v5.2.0", "2026-9-20", "20/09/2026", "2026-02-30"})
    void tu_choi_phien_ban_khong_phai_ngay(String raw) {
        assertThatThrownBy(() -> DatasetVersion.parse(raw))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("yyyy-MM-dd");
    }
}
