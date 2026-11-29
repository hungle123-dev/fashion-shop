package com.fashionshop.catalog.listing.infrastructure.scheduler;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fashionshop.TestcontainersConfiguration;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

/**
 * Profile {@code dev} trên DB sạch: {@code SampleProductJob} nạp sản phẩm mẫu, rồi {@link SampleListingJob} dựng bảng
 * đọc. Đi qua đủ đường thật: use case product, use case category, adapter JDBC. Cùng cấu hình với
 * {@code SampleProductJobIT} nên Spring dùng lại context (và container) của nó.
 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class SampleListingJobIT {

    /** Mọi màu mẫu đều đang bán, có ảnh và danh mục chính hiển thị ({@code sample/catalog-products.json}). */
    private static final long VARIANTS = 17;

    /** Áo thun cổ tròn màu Đen, size S, M, L, XL. */
    private static final String AO_THUN_DEN = "product_name = 'Áo thun cổ tròn cotton' AND color_name = 'Đen'";

    private final SampleListingJob job;
    private final JdbcClient jdbc;

    SampleListingJobIT(SampleListingJob job, JdbcClient jdbc) {
        this.job = job;
        this.jdbc = jdbc;
    }

    @Test
    void khoi_dong_dev_dung_bang_doc_moi_mau_mot_dong() {
        assertThat(count()).isEqualTo(VARIANTS);
    }

    @Test
    void ao_thun_co_tron_co_3_mau_url_va_danh_muc_to_tien() {
        List<String> row = jdbc.sql(
                        "SELECT url_path, color_count::text, search_text FROM catalog.listing_variant WHERE "
                                + AO_THUN_DEN)
                .query((rs, n) -> List.of(rs.getString(1), rs.getString(2), rs.getString(3)))
                .single();

        assertThat(row.get(0)).matches("ao-thun-co-tron-cotton-den-[a-z0-9]{6}");
        assertThat(row.get(1)).isEqualTo("3");
        assertThat(row.get(2)).isEqualTo("ao thun co tron cotton den nam ao thun nu ao");
        assertThat(jdbc.sql("""
                        SELECT count(*) FROM catalog.listing_variant lv
                        WHERE lv.product_name = 'Áo thun cổ tròn cotton'
                          AND lv.category_ids @> ARRAY[(SELECT id FROM catalog.category WHERE path = 'nam')]""").query(Long.class).single()).isEqualTo(3);
    }

    /**
     * {@code SampleStockJob} nhập tồn mẫu, sự kiện {@code StockStatusChanged} đi qua inventory sang listing sau commit
     * (bất đồng bộ), nên chờ tới khi khớp. Dựng lại sau đó tính từ {@code sku_stock_state}, vẫn khớp (SRS-CAT-10).
     */
    @Test
    void SRS_CAT_10_size_con_hang_khop_ton_kho_ke_ca_sau_khi_dung_lai() throws Exception {
        await().atMost(Duration.ofSeconds(30))
                .untilAsserted(() -> assertThat(mismatches()).isZero());
        assertThat(jdbc.sql("SELECT count(*) FROM catalog.listing_variant WHERE cardinality(in_stock_sizes) > 0")
                        .query(Long.class)
                        .single())
                .isPositive();

        job.run(null);

        assertThat(count()).isEqualTo(VARIANTS);
        assertThat(mismatches()).isZero();
    }

    /** Số dòng bảng đọc có {@code in_stock_sizes} khác size còn hàng thật trong {@code inventory.stock_item}. */
    private long mismatches() {
        return jdbc.sql("""
                        SELECT count(*) FROM catalog.listing_variant lv
                        WHERE lv.in_stock_sizes IS DISTINCT FROM ARRAY(
                            SELECT s.size_label FROM catalog.sku s
                            JOIN inventory.stock_item si ON si.sku_id = s.id
                            WHERE s.variant_id = lv.variant_id AND si.on_hand - si.reserved > 0
                            ORDER BY array_position(lv.sizes, s.size_label))::text[]""").query(Long.class).single();
    }

    private long count() {
        return jdbc.sql("SELECT count(*) FROM catalog.listing_variant")
                .query(Long.class)
                .single();
    }
}
