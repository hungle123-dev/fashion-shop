package com.fashionshop.catalog.listing.infrastructure.adapter;

import com.fashionshop.catalog.listing.application.port.driven.ListingReadPort;
import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCard;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCriteria;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingPage;
import com.fashionshop.catalog.listing.domain.valueobject.PriceRange;
import com.fashionshop.catalog.listing.domain.valueobject.SearchTerms;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Đọc bảng đọc cho trang danh sách bằng {@code JdbcClient} và SQL dựng theo bộ lọc đang bật (SRS-CODE-17). Mọi luật
 * nghiệp vụ (UNISEX, slug danh mục con) đã áp trong {@link ListingCriteria}; ở đây chỉ dịch sang SQL.
 *
 * <p><b>Facet</b> (SRS-CAT-11): mỗi nhóm đếm với mọi bộ lọc <b>trừ</b> chính nó. Thay vì viết mỗi nhóm một câu
 * {@code WHERE} riêng, CTE {@code scoped} lấy mọi dòng của danh mục rồi tính sẵn cho từng dòng một cờ "khớp nhóm X"
 * ({@code m_size}, {@code m_color}...). Câu đếm của nhóm X ghép bằng {@code AND} mọi cờ trừ {@code m_X}, trong
 * {@code count(*) FILTER (WHERE ...)}. Dòng không khớp vẫn nằm trong nhóm nên lựa chọn có số 0 vẫn hiện (US-02 #4).
 *
 * <p><b>Phạm vi</b> (danh mục và/hoặc từ khoá) nằm trong {@code WHERE} của CTE, không phải một cờ: lựa chọn của mọi
 * nhóm lấy từ các dòng trong phạm vi (SRS-CAT-12 #5). Tìm "giày" thì facet màu chỉ đếm giày, không đếm áo.
 *
 * <p>Mảng truyền dạng {@code String[]} rồi {@code CAST}, như {@code ListingVariantJdbcAdapter}.
 */
@Component
class ListingReadJdbcAdapter implements ListingReadPort {

    private static final String TABLE = "catalog.listing_variant";

    private static final String CARD_COLUMNS = """
            variant_code, url_path, product_name, color_name, image_key, image_alt,
            price, compare_at_price, discount_percent, color_count""";

    private final JdbcClient jdbc;

    ListingReadJdbcAdapter(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public ListingPage findPage(ListingCriteria criteria, ListingSort sort, long offset, int limit) {
        Filters filters = Filters.of(criteria);
        String where = " WHERE " + filters.scope() + filters.all();

        long total = jdbc.sql("SELECT count(*) FROM " + TABLE + where)
                .params(filters.params())
                .query(Long.class)
                .single();
        if (offset >= total) {
            return new ListingPage(List.of(), total);
        }

        Map<String, Object> params = new HashMap<>(filters.params());
        params.put("limit", limit);
        params.put("offset", offset);
        if (sort == ListingSort.RELEVANCE) {
            params.put(
                    "q",
                    Objects.requireNonNull(criteria.terms(), "RELEVANCE cần từ khoá")
                            .joined());
        }
        List<ListingCard> cards = jdbc.sql("SELECT " + CARD_COLUMNS + " FROM " + TABLE + where + " ORDER BY "
                        + orderBy(sort) + " LIMIT :limit OFFSET :offset")
                .params(params)
                .query((row, n) -> new ListingCard(
                        row.getString("variant_code"),
                        row.getString("url_path"),
                        row.getString("product_name"),
                        row.getString("color_name"),
                        row.getString("image_key"),
                        row.getString("image_alt"),
                        row.getLong("price"),
                        row.getObject("compare_at_price", Long.class),
                        row.getInt("discount_percent"),
                        row.getInt("color_count")))
                .list();
        return new ListingPage(cards, total);
    }

    /**
     * Thứ tự phụ {@code launched_at DESC, variant_id} để thứ tự cố định giữa các trang (US-03 #2). {@code similarity}
     * của {@code pg_trgm} nằm ở schema {@code common} (migration bật extension), nên ghi rõ schema.
     */
    private static String orderBy(ListingSort sort) {
        return switch (sort) {
            case RELEVANCE -> "common.similarity(search_text, :q) DESC, launched_at DESC, variant_id";
            case NEWEST -> "launched_at DESC, variant_id";
            case PRICE_ASC -> "price, launched_at DESC, variant_id";
            case PRICE_DESC -> "price DESC, launched_at DESC, variant_id";
        };
    }

    @Override
    public boolean hasInStockSize(VariantId variantId) {
        return jdbc.sql("""
                        SELECT EXISTS (SELECT 1 FROM catalog.listing_variant
                                       WHERE variant_id = :id AND cardinality(in_stock_sizes) > 0)""").param("id", variantId.value()).query(Boolean.class).single();
    }

    @Override
    public ListingFacetCounts countFacets(ListingCriteria criteria) {
        Filters filters = Filters.of(criteria);
        String scoped = "WITH scoped AS (SELECT sizes, in_stock_sizes, color_family, gender, price, category_ids, "
                + filters.flagColumns() + " FROM " + TABLE + " WHERE " + filters.scope() + ") ";

        Map<String, Long> sizes = new HashMap<>();
        jdbc.sql(scoped
                        + "SELECT s.size, count(*) FILTER (WHERE " + filters.flagsExcept(Group.SIZE)
                        + " AND s.size = ANY(in_stock_sizes)) AS cnt"
                        + " FROM scoped CROSS JOIN LATERAL unnest(sizes) AS s(size) GROUP BY s.size")
                .params(filters.params())
                .query(row -> {
                    sizes.put(row.getString("size"), row.getLong("cnt"));
                });

        // Thứ tự size không sắp được bằng SQL (size_sort chỉ là vị trí trong từng màu): trả nguyên các danh sách
        // size để domain ghép (SizeOrder). Danh sách nhiều màu dùng nhất trước; ORDER BY sizes để kết quả cố định
        List<List<String>> sizeSequences = jdbc.sql(
                        scoped + "SELECT sizes FROM scoped GROUP BY sizes ORDER BY count(*) DESC, sizes")
                .params(filters.params())
                .query((row, n) -> List.of((String[]) row.getArray("sizes").getArray()))
                .list();

        Map<String, Long> colors = countBy("color_family", Group.COLOR, scoped, filters);
        Map<String, Long> genders = countBy("gender", Group.GENDER, scoped, filters);

        Map<CategoryId, Long> subcategories = new HashMap<>();
        if (!criteria.childIds().isEmpty()) {
            Map<String, Object> params = new HashMap<>(filters.params());
            params.put("children", uuidArray(criteria.childIds()));
            jdbc.sql(scoped
                            + "SELECT c.id, count(*) FILTER (WHERE " + filters.flagsExcept(Group.SUBCATEGORY)
                            + ") AS cnt FROM scoped CROSS JOIN LATERAL unnest(category_ids) AS c(id)"
                            + " WHERE c.id = ANY(CAST(:children AS uuid[])) GROUP BY c.id")
                    .params(params)
                    .query(row -> {
                        subcategories.put(new CategoryId(row.getObject("id", UUID.class)), row.getLong("cnt"));
                    });
        }

        // Hàm gộp không GROUP BY luôn trả một dòng; không có dòng nào khớp thì min, max là NULL
        @Nullable
        Long[] bounds = jdbc.sql(scoped + "SELECT min(price) AS lo, max(price) AS hi FROM scoped WHERE "
                        + filters.flagsExcept(Group.PRICE))
                .params(filters.params())
                .query((row, n) -> new Long[] {row.getObject("lo", Long.class), row.getObject("hi", Long.class)})
                .single();
        @Nullable
        PriceRange price = bounds[0] == null || bounds[1] == null ? null : new PriceRange(bounds[0], bounds[1]);

        return new ListingFacetCounts(sizes, sizeSequences, colors, genders, subcategories, price);
    }

    private Map<String, Long> countBy(String column, Group group, String scoped, Filters filters) {
        Map<String, Long> counts = new HashMap<>();
        jdbc.sql(scoped + "SELECT " + column + " AS v, count(*) FILTER (WHERE " + filters.flagsExcept(group)
                        + ") AS cnt FROM scoped GROUP BY " + column)
                .params(filters.params())
                .query(row -> {
                    counts.put(row.getString("v"), row.getLong("cnt"));
                });
        return counts;
    }

    private static String[] uuidArray(Collection<CategoryId> ids) {
        return ids.stream().map(id -> id.value().toString()).toArray(String[]::new);
    }

    /** Các nhóm lọc; mỗi nhóm một cờ {@code m_*} trong CTE của facet. */
    private enum Group {
        SIZE("m_size"),
        COLOR("m_color"),
        PRICE("m_price"),
        GENDER("m_gender"),
        SUBCATEGORY("m_sub");

        private final String flag;

        Group(String flag) {
            this.flag = flag;
        }
    }

    /**
     * Điều kiện SQL của phạm vi và của từng nhóm đang bật, cùng tham số. Nhóm không bật thì điều kiện là {@code TRUE}:
     * bỏ qua nhóm đó mà không phải rẽ nhánh khi ghép câu.
     */
    private record Filters(String scope, Map<Group, String> conditions, Map<String, Object> params) {

        static Filters of(ListingCriteria criteria) {
            Map<Group, String> conditions = new EnumMap<>(Group.class);
            Map<String, Object> params = new HashMap<>();
            String scope = scope(criteria, params);

            if (!criteria.sizes().isEmpty()) {
                // US-02 #1: chỉ size còn hàng; && là "giao khác rỗng", dùng chỉ mục GIN của in_stock_sizes
                conditions.put(Group.SIZE, "in_stock_sizes && CAST(:sizes AS text[])");
                params.put("sizes", criteria.sizes().toArray(String[]::new));
            }
            if (!criteria.colors().isEmpty()) {
                conditions.put(Group.COLOR, "color_family = ANY(CAST(:colors AS text[]))");
                params.put(
                        "colors",
                        criteria.colors().stream().map(ColorFamily::name).toArray(String[]::new));
            }
            String price = priceCondition(criteria.priceMin(), criteria.priceMax());
            if (price != null) {
                conditions.put(Group.PRICE, price);
                if (criteria.priceMin() != null) {
                    params.put("priceMin", criteria.priceMin());
                }
                if (criteria.priceMax() != null) {
                    params.put("priceMax", criteria.priceMax());
                }
            }
            if (!criteria.genders().isEmpty()) {
                conditions.put(Group.GENDER, "gender = ANY(CAST(:genders AS text[]))");
                params.put("genders", criteria.genders().toArray(String[]::new));
            }
            if (!criteria.subcategoryIds().isEmpty()) {
                conditions.put(Group.SUBCATEGORY, "category_ids && CAST(:subcategories AS uuid[])");
                params.put("subcategories", uuidArray(criteria.subcategoryIds()));
            }
            return new Filters(scope, conditions, params);
        }

        /**
         * Danh mục: {@code @>} dùng được chỉ mục GIN của {@code category_ids}, {@code = ANY(...)} thì không. Từ khoá:
         * mỗi từ một {@code ILIKE} (SRS-CAT-12 #3, khớp <b>mọi</b> từ), dùng chỉ mục trigram của {@code search_text}.
         */
        private static String scope(ListingCriteria criteria, Map<String, Object> params) {
            List<String> parts = new ArrayList<>();
            CategoryId categoryId = criteria.categoryId();
            if (categoryId != null) {
                parts.add("category_ids @> CAST(:scope AS uuid[])");
                params.put("scope", new String[] {categoryId.value().toString()});
            }
            SearchTerms terms = criteria.terms();
            if (terms != null) {
                for (int i = 0; i < terms.words().size(); i++) {
                    parts.add("search_text ILIKE :term" + i + " ESCAPE '\\'");
                    params.put("term" + i, "%" + escapeLike(terms.words().get(i)) + "%");
                }
            }
            return parts.isEmpty() ? "TRUE" : String.join(" AND ", parts);
        }

        /**
         * Trong {@code LIKE}, {@code %} và {@code _} là ký tự đại diện. Khách gõ "50%" mà không thoát thì {@code %}
         * khớp mọi chuỗi; thoát bằng dấu gạch ngược, nên chính dấu gạch ngược cũng phải thoát (và thoát nó trước, nếu
         * không sẽ nhân đôi dấu vừa thêm cho {@code %}).
         */
        static String escapeLike(String word) {
            return word.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        }

        /** US-02 #7: tính cả hai đầu. */
        private static @Nullable String priceCondition(@Nullable Long min, @Nullable Long max) {
            if (min != null && max != null) {
                return "price BETWEEN :priceMin AND :priceMax";
            }
            if (min != null) {
                return "price >= :priceMin";
            }
            return max != null ? "price <= :priceMax" : null;
        }

        private String condition(Group group) {
            return conditions.getOrDefault(group, "TRUE");
        }

        /** Đoạn {@code AND ...} của mọi nhóm đang bật. */
        String all() {
            return conditions.values().stream()
                    .map(condition -> " AND " + condition)
                    .collect(Collectors.joining());
        }

        /** Các cột cờ của CTE: {@code (in_stock_sizes && ...) AS m_size, TRUE AS m_color, ...}. */
        String flagColumns() {
            return Arrays.stream(Group.values())
                    .map(group -> "(" + condition(group) + ") AS " + group.flag)
                    .collect(Collectors.joining(", "));
        }

        /** {@code m_color AND m_price AND ...}: mọi cờ trừ cờ của {@code excluded}. */
        String flagsExcept(Group excluded) {
            return Arrays.stream(Group.values())
                    .filter(group -> group != excluded)
                    .map(group -> group.flag)
                    .collect(Collectors.joining(" AND "));
        }
    }
}
