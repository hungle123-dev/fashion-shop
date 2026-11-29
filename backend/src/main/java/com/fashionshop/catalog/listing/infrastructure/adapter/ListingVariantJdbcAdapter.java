package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.listing.application.port.driven.ListingVariantPort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ListingSizes;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.sql.Array;
import java.sql.SQLException;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Ghi bảng đọc bằng {@code JdbcClient} (SRS-CODE-17): bảng đọc không phải aggregate nên không dùng Spring Data JDBC.
 *
 * <p>Mảng truyền dạng {@code String[]} rồi {@code CAST} trong SQL: driver PostgreSQL chắc chắn đổi được
 * {@code String[]} sang {@code text[]}, còn {@code UUID[]} tuỳ phiên bản driver.
 */
@Component
class ListingVariantJdbcAdapter implements ListingVariantPort {

    /**
     * {@code EXCLUSIVE} chặn mọi lệnh ghi khác vào bảng (dựng lại khác, cập nhật tồn kho) nhưng vẫn cho {@code SELECT}:
     * trang danh sách đọc bản cũ cho tới khi giao dịch dựng lại commit. {@code TRUNCATE} cũng nhanh nhưng giữ khoá
     * {@code ACCESS EXCLUSIVE}, chặn cả người đọc, nên xoá bằng {@code DELETE}.
     */
    private static final String LOCK = "LOCK TABLE catalog.listing_variant IN EXCLUSIVE MODE";

    private static final String INSERT = """
            INSERT INTO catalog.listing_variant
              (variant_id, product_id, variant_code, url_path, product_name, color_name, color_family,
               image_key, image_alt, price, compare_at_price, discount_percent, gender, category_ids, launched_at,
               color_count, sizes, in_stock_sizes, search_text)
            VALUES
              (:variantId, :productId, :variantCode, :urlPath, :productName, :colorName, :colorFamily,
               :imageKey, :imageAlt, :price, :compareAtPrice, :discountPercent, :gender, CAST(:categoryIds AS uuid[]),
               :launchedAt, :colorCount, CAST(:sizes AS text[]), CAST(:inStockSizes AS text[]), :searchText)""";

    private final JdbcClient jdbc;

    ListingVariantJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<VariantId, List<String>> lockAndFindInStockSizes() {
        jdbc.sql(LOCK).update();
        Map<VariantId, List<String>> sizes = new HashMap<>();
        jdbc.sql("""
                        SELECT variant_id, array_agg(size_label) AS sizes FROM catalog.sku_stock_state
                        WHERE in_stock GROUP BY variant_id""").query(row -> {
            sizes.put(new VariantId(row.getObject("variant_id", UUID.class)), toList(row.getArray("sizes")));
        });
        return sizes;
    }

    /** Mỗi dòng một câu INSERT: dựng lại hiếm khi chạy, catalog vài trăm biến thể. */
    @Override
    public void replaceAll(List<ListingVariant> rows) {
        jdbc.sql("DELETE FROM catalog.listing_variant").update();
        for (ListingVariant row : rows) {
            jdbc.sql(INSERT)
                    .param("variantId", row.variantId().value())
                    .param("productId", row.productId().value())
                    .param("variantCode", row.variantCode())
                    .param("urlPath", row.urlPath())
                    .param("productName", row.productName())
                    .param("colorName", row.colorName())
                    .param("colorFamily", row.colorFamily())
                    .param("imageKey", row.imageKey())
                    .param("imageAlt", row.imageAlt())
                    .param("price", row.price())
                    .param("compareAtPrice", row.compareAtPrice())
                    .param("discountPercent", row.discountPercent())
                    .param("gender", row.gender())
                    .param("categoryIds", toTextArray(row.categoryIds()))
                    .param("launchedAt", row.launchedAt().atOffset(ZoneOffset.UTC))
                    .param("colorCount", row.colorCount())
                    .param("sizes", row.sizes().toArray(String[]::new))
                    .param("inStockSizes", row.inStockSizes().toArray(String[]::new))
                    .param("searchText", row.searchText().value())
                    .update();
        }
    }

    @Override
    public void lockForStockUpdate() {
        jdbc.sql("LOCK TABLE catalog.listing_variant IN ROW EXCLUSIVE MODE").update();
    }

    @Override
    public Optional<ListingSizes> findSizes(VariantId variantId) {
        return jdbc.sql("""
                        SELECT variant_code, sizes, in_stock_sizes FROM catalog.listing_variant
                        WHERE variant_id = :variantId FOR UPDATE""")
                .param("variantId", variantId.value())
                .query((row, n) -> new ListingSizes(
                        row.getString("variant_code"),
                        toList(row.getArray("sizes")),
                        toList(row.getArray("in_stock_sizes"))))
                .optional();
    }

    @Override
    public void updateInStockSizes(VariantId variantId, List<String> inStockSizes) {
        jdbc.sql("UPDATE catalog.listing_variant SET in_stock_sizes = CAST(:sizes AS text[]) WHERE variant_id = :id")
                .param("id", variantId.value())
                .param("sizes", inStockSizes.toArray(String[]::new))
                .update();
    }

    private static String[] toTextArray(List<CategoryId> ids) {
        return ids.stream().map(id -> id.value().toString()).toArray(String[]::new);
    }

    private static List<String> toList(Array array) throws SQLException {
        return List.of((String[]) array.getArray());
    }
}
