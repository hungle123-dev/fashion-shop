package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.listing.application.port.driven.SkuStockStatePort;
import com.fashionshop.catalog.listing.domain.valueobject.SkuStockState;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/** {@code catalog.sku_stock_state} bằng {@code JdbcClient} (SRS-CODE-17). */
@Component
class SkuStockStateJdbcAdapter implements SkuStockStatePort {

    /**
     * {@code DO UPDATE … WHERE} chỉ ghi đè khi version mới lớn hơn: PostgreSQL khoá dòng đang xung đột rồi mới xét điều
     * kiện, nên hai sự kiện của cùng SKU chạy song song vẫn giữ bản version lớn nhất. Không ghi thì trả 0 dòng.
     */
    private static final String UPSERT = """
            INSERT INTO catalog.sku_stock_state (sku_id, variant_id, size_label, in_stock, stock_version, updated_at)
            VALUES (:skuId, :variantId, :size, :inStock, :version, :now)
            ON CONFLICT (sku_id) DO UPDATE
               SET variant_id = EXCLUDED.variant_id, size_label = EXCLUDED.size_label, in_stock = EXCLUDED.in_stock,
                   stock_version = EXCLUDED.stock_version, updated_at = EXCLUDED.updated_at
             WHERE catalog.sku_stock_state.stock_version < EXCLUDED.stock_version""";

    private final JdbcClient jdbc;

    SkuStockStateJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean saveIfNewer(SkuStockState state, Instant now) {
        return jdbc.sql(UPSERT)
                        .param("skuId", state.skuId())
                        .param("variantId", state.variantId().value())
                        .param("size", state.size())
                        .param("inStock", state.inStock())
                        .param("version", state.stockVersion())
                        .param("now", now.atOffset(ZoneOffset.UTC))
                        .update()
                == 1;
    }

    @Override
    public List<String> inStockSizes(VariantId variantId) {
        return jdbc.sql("SELECT size_label FROM catalog.sku_stock_state WHERE variant_id = :variantId AND in_stock")
                .param("variantId", variantId.value())
                .query(String.class)
                .list();
    }
}
