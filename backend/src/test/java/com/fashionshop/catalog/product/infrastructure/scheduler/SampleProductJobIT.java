package com.fashionshop.catalog.product.infrastructure.scheduler;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;

/**
 * Profile {@code dev} trên DB sạch (FS-13b): Flyway chạy cả {@code db/sample}, rồi {@link SampleProductJob} nạp sản
 * phẩm qua use case lúc khởi động. Context riêng nên có container Postgres riêng, không lẫn dữ liệu với IT khác.
 */
@SpringBootTest
@ActiveProfiles("dev")
@Import(TestcontainersConfiguration.class)
class SampleProductJobIT {

    /** Đếm từ {@code sample/catalog-products.json}: 8 mẫu, 17 màu, 57 size. */
    private static final long PRODUCTS = 8;

    private static final long VARIANTS = 17;
    private static final long SKUS = 57;

    private final SampleProductJob job;
    private final JdbcClient jdbc;

    SampleProductJobIT(SampleProductJob job, JdbcClient jdbc) {
        this.job = job;
        this.jdbc = jdbc;
    }

    @Test
    void khoi_dong_dev_co_cay_danh_muc_va_bang_size_mau() {
        assertThat(jdbc.sql("SELECT path FROM catalog.category ORDER BY path")
                        .query(String.class)
                        .list())
                .containsExactly(
                        "nam",
                        "nam/ao-thun",
                        "nam/giay",
                        "nam/giay/chay-bo",
                        "nam/quan-short",
                        "nu",
                        "nu/ao",
                        "nu/dam");
        assertThat(count("catalog.size_chart")).isEqualTo(4);
    }

    @Test
    void khoi_dong_dev_nap_san_pham_dang_ban_du_anh_va_size() {
        assertThat(count("catalog.product")).isEqualTo(PRODUCTS);
        assertThat(jdbc.sql("SELECT count(*) FROM catalog.product WHERE status = 'ACTIVE' AND launched_at IS NOT NULL")
                        .query(Long.class)
                        .single())
                .isEqualTo(PRODUCTS);
        assertThat(count("catalog.variant")).isEqualTo(VARIANTS);
        assertThat(count("catalog.variant_image")).isEqualTo(VARIANTS * SampleProductJob.IMAGES_PER_VARIANT);
        assertThat(count("catalog.sku")).isEqualTo(SKUS);
        assertThat(jdbc.sql("SELECT storage_key FROM catalog.variant_image WHERE storage_key NOT LIKE 'sample/%.webp'")
                        .query(String.class)
                        .list())
                .isEmpty();
    }

    @Test
    void chay_lai_khong_nap_trung() throws Exception {
        job.run(null);

        assertThat(count("catalog.product")).isEqualTo(PRODUCTS);
    }

    private long count(String table) {
        return jdbc.sql("SELECT count(*) FROM " + table).query(Long.class).single();
    }
}
