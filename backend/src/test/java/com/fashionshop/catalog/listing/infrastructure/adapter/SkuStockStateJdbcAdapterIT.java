package com.fashionshop.catalog.listing.infrastructure.adapter;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.listing.domain.valueobject.SkuStockState;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;

@DataJdbcTest
@Import({TestcontainersConfiguration.class, SkuStockStateJdbcAdapter.class})
class SkuStockStateJdbcAdapterIT {

    private static final Instant NOW = Instant.parse("2026-11-29T03:00:00Z");

    private final SkuStockStateJdbcAdapter adapter;

    SkuStockStateJdbcAdapterIT(SkuStockStateJdbcAdapter adapter) {
        this.adapter = adapter;
    }

    @Test
    void SRS_CAT_10_chi_ghi_de_khi_stock_version_lon_hon() {
        assertThat(adapter.saveIfNewer(state("M", true, 2), NOW)).isTrue();

        assertThat(adapter.saveIfNewer(state("M", false, 1), NOW)).isFalse();
        assertThat(adapter.saveIfNewer(state("M", false, 2), NOW)).isFalse();
        assertThat(adapter.inStockSizes(variantId(1))).containsExactly("M");

        assertThat(adapter.saveIfNewer(state("M", false, 3), NOW)).isTrue();
        assertThat(adapter.inStockSizes(variantId(1))).isEmpty();
    }

    @Test
    void size_con_hang_chi_tinh_sku_cua_bien_the_do() {
        adapter.saveIfNewer(new SkuStockState(uuid(11), variantId(1), "S", true, 1), NOW);
        adapter.saveIfNewer(new SkuStockState(uuid(12), variantId(1), "M", false, 1), NOW);
        adapter.saveIfNewer(new SkuStockState(uuid(21), variantId(2), "L", true, 1), NOW);

        assertThat(adapter.inStockSizes(variantId(1))).containsExactly("S");
    }

    private static SkuStockState state(String size, boolean inStock, long version) {
        return new SkuStockState(uuid(11), variantId(1), size, inStock, version);
    }
}
