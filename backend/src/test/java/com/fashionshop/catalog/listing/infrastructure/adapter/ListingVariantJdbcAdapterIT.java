package com.fashionshop.catalog.listing.infrastructure.adapter;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.LAUNCHED_AT;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.ProductId;
import com.fashionshop.catalog.listing.domain.valueobject.SearchText;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Slice JDBC không quét {@code @Component}, nên import adapter (SRS 12 mục 12). Mỗi test rollback sau khi chạy. */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, ListingVariantJdbcAdapter.class})
class ListingVariantJdbcAdapterIT {

    private final ListingVariantJdbcAdapter adapter;
    private final JdbcClient jdbc;

    ListingVariantJdbcAdapterIT(ListingVariantJdbcAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @Test
    void ghi_roi_doc_lai_mang_size_con_hang() {
        adapter.replaceAll(List.of(row(variantId(1), List.of("S", "M")), row(variantId(2), List.of())));

        Map<VariantId, List<String>> sizes = adapter.lockAndFindInStockSizes();

        assertThat(sizes).containsOnly(Map.entry(variantId(1), List.of("S", "M")), Map.entry(variantId(2), List.of()));
    }

    @Test
    void ghi_du_cot_mang_uuid_va_thoi_diem_utc() {
        adapter.replaceAll(List.of(row(variantId(1), List.of("M"))));

        assertThat(jdbc.sql("""
                        SELECT category_ids, launched_at, search_text, compare_at_price, color_count
                        FROM catalog.listing_variant""")
                        .query((rs, n) -> List.of(
                                List.of((UUID[]) rs.getArray("category_ids").getArray()),
                                rs.getObject("launched_at", java.time.OffsetDateTime.class)
                                        .toInstant(),
                                rs.getString("search_text"),
                                rs.getObject("compare_at_price"),
                                rs.getInt("color_count")))
                        .single())
                .containsExactly(List.of(NAM.value(), NAM_AO_THUN.value()), LAUNCHED_AT, "ao thun den", 249_000L, 3);
    }

    @Test
    void replace_all_xoa_dong_cu_khong_con_trong_danh_sach_moi() {
        adapter.replaceAll(List.of(row(variantId(1), List.of()), row(variantId(2), List.of())));

        adapter.replaceAll(List.of(row(variantId(2), List.of("L"))));

        assertThat(adapter.lockAndFindInStockSizes()).containsOnly(Map.entry(variantId(2), List.of("L")));
    }

    @Test
    void chi_muc_trigram_tim_duoc_chuoi_con() {
        adapter.replaceAll(List.of(row(variantId(1), List.of())));

        assertThat(jdbc.sql("SELECT count(*) FROM catalog.listing_variant WHERE search_text ILIKE '%thun%'")
                        .query(Long.class)
                        .single())
                .isEqualTo(1);
    }

    private static ListingVariant row(VariantId id, List<String> inStockSizes) {
        return new ListingVariant(
                id,
                new ProductId(uuid(100)),
                "x2a2b3",
                "ao-thun-den-x2a2b3",
                "Áo thun",
                "Đen",
                "BLACK",
                "sample/ao-thun-den-1.webp",
                "Áo thun màu Đen",
                199_000,
                249_000L,
                20,
                "MEN",
                List.of(NAM, NAM_AO_THUN),
                LAUNCHED_AT,
                3,
                List.of("S", "M", "L"),
                inStockSizes,
                SearchText.of("Áo thun", "Đen"));
    }
}
