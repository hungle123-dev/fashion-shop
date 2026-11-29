package com.fashionshop.catalog.listing.infrastructure.adapter;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.LAUNCHED_AT;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.listing.domain.valueobject.ListingSizes;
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
    void SRS_CAT_10_size_con_hang_doc_tu_bang_trang_thai_ton() {
        state(uuid(11), variantId(1), "S", true);
        state(uuid(12), variantId(1), "M", true);
        state(uuid(13), variantId(1), "L", false);
        state(uuid(21), variantId(2), "S", false);

        Map<VariantId, List<String>> sizes = adapter.lockAndFindInStockSizes();

        assertThat(sizes).containsOnlyKeys(variantId(1));
        assertThat(sizes.get(variantId(1))).containsExactlyInAnyOrder("S", "M");
    }

    @Test
    void doc_va_ghi_size_con_hang_cua_mot_bien_the() {
        adapter.replaceAll(List.of(row(variantId(1), List.of("M"))));

        assertThat(adapter.findSizes(variantId(1)))
                .contains(new ListingSizes("x2a2b3", List.of("S", "M", "L"), List.of("M")));
        assertThat(adapter.findSizes(variantId(2))).isEmpty();

        adapter.lockForStockUpdate();
        adapter.updateInStockSizes(variantId(1), List.of("S", "L"));

        assertThat(adapter.findSizes(variantId(1)).orElseThrow().inStockSizes()).containsExactly("S", "L");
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

        assertThat(jdbc.sql("SELECT variant_id FROM catalog.listing_variant")
                        .query(UUID.class)
                        .list())
                .containsExactly(variantId(2).value());
    }

    @Test
    void chi_muc_trigram_tim_duoc_chuoi_con() {
        adapter.replaceAll(List.of(row(variantId(1), List.of())));

        assertThat(jdbc.sql("SELECT count(*) FROM catalog.listing_variant WHERE search_text ILIKE '%thun%'")
                        .query(Long.class)
                        .single())
                .isEqualTo(1);
    }

    private void state(UUID skuId, VariantId variantId, String size, boolean inStock) {
        jdbc.sql("""
                        INSERT INTO catalog.sku_stock_state (sku_id, variant_id, size_label, in_stock, stock_version, updated_at)
                        VALUES (:sku, :variant, :size, :inStock, 1, now())""")
                .param("sku", skuId)
                .param("variant", variantId.value())
                .param("size", size)
                .param("inStock", inStock)
                .update();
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
