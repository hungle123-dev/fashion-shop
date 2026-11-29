package com.fashionshop.catalog.listing.infrastructure.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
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
        assertThat(jdbc.sql("SELECT count(*) FROM catalog.listing_variant WHERE cardinality(in_stock_sizes) > 0")
                        .query(Long.class)
                        .single())
                .isZero();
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

    @Test
    void chay_lai_giu_nguyen_size_con_hang() throws Exception {
        jdbc.sql("UPDATE catalog.listing_variant SET in_stock_sizes = ARRAY['M'] WHERE " + AO_THUN_DEN)
                .update();

        try {
            job.run(null);

            assertThat(count()).isEqualTo(VARIANTS);
            assertThat(jdbc.sql("SELECT array_to_string(in_stock_sizes, ',') FROM catalog.listing_variant WHERE "
                                    + AO_THUN_DEN)
                            .query(String.class)
                            .single())
                    .isEqualTo("M");
        } finally {
            // Context dùng chung với test khác (không rollback): trả bảng về như lúc khởi động
            jdbc.sql("UPDATE catalog.listing_variant SET in_stock_sizes = '{}'").update();
        }
    }

    private long count() {
        return jdbc.sql("SELECT count(*) FROM catalog.listing_variant")
                .query(Long.class)
                .single();
    }
}
