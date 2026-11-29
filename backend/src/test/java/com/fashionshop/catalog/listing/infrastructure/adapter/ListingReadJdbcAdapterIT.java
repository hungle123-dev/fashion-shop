package com.fashionshop.catalog.listing.infrastructure.adapter;

import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.LAUNCHED_AT;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_AO_THUN;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NAM_GIAY;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NU;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.NU_AO;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.uuid;
import static com.fashionshop.catalog.listing.fixtures.ListingFixtures.variantId;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.listing.domain.model.ColorFamily;
import com.fashionshop.catalog.listing.domain.model.ListingSort;
import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCard;
import com.fashionshop.catalog.listing.domain.valueobject.ListingCriteria;
import com.fashionshop.catalog.listing.domain.valueobject.ListingFacetCounts;
import com.fashionshop.catalog.listing.domain.valueobject.ListingPage;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.PriceRange;
import com.fashionshop.catalog.listing.domain.valueobject.ProductId;
import com.fashionshop.catalog.listing.domain.valueobject.SearchText;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;

/**
 * SQL của trang danh sách với PostgreSQL thật. Dữ liệu ghi bằng {@code ListingVariantJdbcAdapter} (đã có IT riêng),
 * rollback sau mỗi test.
 *
 * <p>Bốn thẻ trong danh mục Nam, một thẻ ngoài (Nữ):
 *
 * <pre>
 * mã      danh mục        màu    đối tượng  giá      size     còn hàng  ra mắt
 * aodenn  Nam/Áo thun     BLACK  MEN        199.000  S M L    M         +0
 * aotrng  Nam/Áo thun     WHITE  MEN        299.000  S M L    S L       +1 ngày
 * giaden  Nam/Giày        BLACK  UNISEX     999.000  40 41    41        +2 ngày
 * giaxnv  Nam/Giày        NAVY   KIDS       299.000  40 41    (hết)     +3 ngày
 * nuaooo  Nữ/Áo           PINK   WOMEN      150.000  S M      S M       +4 ngày
 * </pre>
 */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, ListingVariantJdbcAdapter.class, ListingReadJdbcAdapter.class})
class ListingReadJdbcAdapterIT {

    private static final Set<CategoryId> NAM_CHILDREN = Set.of(NAM_AO_THUN, NAM_GIAY);

    private final ListingVariantJdbcAdapter writer;
    private final ListingReadJdbcAdapter adapter;

    ListingReadJdbcAdapterIT(ListingVariantJdbcAdapter writer, ListingReadJdbcAdapter adapter) {
        this.writer = writer;
        this.adapter = adapter;
    }

    @BeforeEach
    void ghiBangDoc() {
        writer.replaceAll(List.of(
                row(
                        1,
                        "aodenn",
                        ColorFamily.BLACK,
                        "MEN",
                        199_000,
                        List.of(NAM, NAM_AO_THUN),
                        List.of("S", "M", "L"),
                        List.of("M"),
                        0),
                row(
                        2,
                        "aotrng",
                        ColorFamily.WHITE,
                        "MEN",
                        299_000,
                        List.of(NAM, NAM_AO_THUN),
                        List.of("S", "M", "L"),
                        List.of("S", "L"),
                        1),
                row(
                        3,
                        "giaden",
                        ColorFamily.BLACK,
                        "UNISEX",
                        999_000,
                        List.of(NAM, NAM_GIAY),
                        List.of("40", "41"),
                        List.of("41"),
                        2),
                row(
                        4,
                        "giaxnv",
                        ColorFamily.NAVY,
                        "KIDS",
                        299_000,
                        List.of(NAM, NAM_GIAY),
                        List.of("40", "41"),
                        List.of(),
                        3),
                row(
                        5,
                        "nuaooo",
                        ColorFamily.PINK,
                        "WOMEN",
                        150_000,
                        List.of(NU, NU_AO),
                        List.of("S", "M"),
                        List.of("S", "M"),
                        4)));
    }

    // ------------------------------------------------------------------ trang

    @Test
    void US01_AC2_US03_AC1_danh_muc_gom_ca_danh_muc_con_moi_nhat_truoc() {
        ListingPage page = adapter.findPage(criteria(NAM).build(), ListingSort.NEWEST, 0, 24);

        assertThat(page.totalItems()).isEqualTo(4);
        assertThat(codes(page)).containsExactly("giaxnv", "giaden", "aotrng", "aodenn");
    }

    @Test
    void the_doc_du_cot() {
        ListingCard card = adapter.findPage(criteria(NAM_AO_THUN).build(), ListingSort.PRICE_ASC, 0, 1)
                .cards()
                .getFirst();

        assertThat(card)
                .isEqualTo(new ListingCard(
                        "aodenn",
                        "san-pham-aodenn",
                        "Sản phẩm aodenn",
                        "Màu aodenn",
                        "sample/aodenn-1.webp",
                        "Ảnh aodenn",
                        199_000,
                        null,
                        0,
                        2));
    }

    @Test
    void US03_AC2_gia_tang_dan_cung_gia_thi_moi_nhat_truoc() {
        assertThat(codes(adapter.findPage(criteria(NAM).build(), ListingSort.PRICE_ASC, 0, 24)))
                .containsExactly("aodenn", "giaxnv", "aotrng", "giaden");
        assertThat(codes(adapter.findPage(criteria(NAM).build(), ListingSort.PRICE_DESC, 0, 24)))
                .containsExactly("giaden", "giaxnv", "aotrng", "aodenn");
    }

    @Test
    void US05_AC3_chia_trang_va_trang_vuot_qua_thi_rong_van_co_tong_so() {
        assertThat(codes(adapter.findPage(criteria(NAM).build(), ListingSort.NEWEST, 2, 2)))
                .containsExactly("aotrng", "aodenn");

        ListingPage beyond = adapter.findPage(criteria(NAM).build(), ListingSort.NEWEST, 10, 2);
        assertThat(beyond.cards()).isEmpty();
        assertThat(beyond.totalItems()).isEqualTo(4);
    }

    @Test
    void US02_AC1_AC2_size_chi_tinh_size_con_hang_trong_nhom_la_hoac() {
        assertThat(codes(adapter.findPage(criteria(NAM).sizes("M", "L").build(), ListingSort.NEWEST, 0, 24)))
                .containsExactly("aotrng", "aodenn");
        // Size 40 có ở hai màu giày nhưng đều hết hàng
        assertThat(adapter.findPage(criteria(NAM).sizes("40").build(), ListingSort.NEWEST, 0, 24)
                        .totalItems())
                .isZero();
    }

    @Test
    void US02_AC3_khac_nhom_la_va() {
        ListingCriteria blackWith41 =
                criteria(NAM).sizes("41").colors(ColorFamily.BLACK).build();

        assertThat(codes(adapter.findPage(blackWith41, ListingSort.NEWEST, 0, 24)))
                .containsExactly("giaden");
    }

    @Test
    void US02_AC7_khoang_gia_tinh_ca_hai_dau() {
        ListingCriteria between = criteria(NAM).price(299_000L, 999_000L).build();
        ListingCriteria onlyMax = criteria(NAM).price(null, 299_000L).build();

        assertThat(codes(adapter.findPage(between, ListingSort.NEWEST, 0, 24)))
                .containsExactly("giaxnv", "giaden", "aotrng");
        assertThat(codes(adapter.findPage(onlyMax, ListingSort.NEWEST, 0, 24)))
                .containsExactly("giaxnv", "aotrng", "aodenn");
    }

    @Test
    void US02_AC8_doi_tuong_va_danh_muc_con() {
        // Tiêu chí đã mở rộng sẵn: chọn "Nữ" là {WOMEN, UNISEX}
        ListingCriteria womenShoes =
                criteria(NAM).genders("WOMEN", "UNISEX").subcategories(NAM_GIAY).build();

        assertThat(codes(adapter.findPage(womenShoes, ListingSort.NEWEST, 0, 24)))
                .containsExactly("giaden");
    }

    // ------------------------------------------------------------------ facet

    @Test
    void US02_AC4_moi_nhom_dem_voi_moi_bo_loc_tru_chinh_no_lua_chon_0_van_co_mat() {
        ListingFacetCounts counts =
                adapter.countFacets(criteria(NAM).colors(ColorFamily.BLACK).build());

        // Nhóm size: lọc màu Đen (aodenn, giaden), đếm size còn hàng
        assertThat(counts.sizes())
                .containsOnly(
                        Map.entry("S", 0L),
                        Map.entry("M", 1L),
                        Map.entry("L", 0L),
                        Map.entry("40", 0L),
                        Map.entry("41", 1L));
        // Nhóm màu: bỏ bộ lọc màu của chính nó
        assertThat(counts.colors()).containsOnly(Map.entry("BLACK", 2L), Map.entry("WHITE", 1L), Map.entry("NAVY", 1L));
        // KIDS có trong danh mục nhưng không màu Đen nào: số 0
        assertThat(counts.genders()).containsOnly(Map.entry("MEN", 1L), Map.entry("UNISEX", 1L), Map.entry("KIDS", 0L));
        assertThat(counts.subcategories()).containsOnly(Map.entry(NAM_AO_THUN, 1L), Map.entry(NAM_GIAY, 1L));
        assertThat(counts.price()).isEqualTo(new PriceRange(199_000, 999_000));
    }

    @Test
    void khoang_gia_bo_qua_bo_loc_gia_cua_chinh_no() {
        ListingFacetCounts counts =
                adapter.countFacets(criteria(NAM).price(500_000L, null).build());

        assertThat(counts.price()).isEqualTo(new PriceRange(199_000, 999_000));
        assertThat(counts.colors()).containsEntry("BLACK", 1L).containsEntry("WHITE", 0L);
    }

    @Test
    void chuoi_size_moi_loai_mot_lan_nhieu_mau_dung_nhat_truoc_bo_qua_bo_loc() {
        // Lọc size 41 không làm mất chuỗi S, M, L: lựa chọn của facet lấy từ mọi dòng của danh mục
        ListingFacetCounts counts =
                adapter.countFacets(criteria(NAM).sizes("41").build());

        // Hai chuỗi cùng 2 màu dùng: hoà thì theo ORDER BY sizes ('{40,41}' < '{S,M,L}')
        assertThat(counts.sizeSequences()).containsExactly(List.of("40", "41"), List.of("S", "M", "L"));
    }

    @Test
    void danh_muc_khong_co_dong_nao_thi_moi_nhom_rong_va_khong_co_khoang_gia() {
        ListingFacetCounts counts =
                adapter.countFacets(criteria(new CategoryId(uuid(99))).build());

        assertThat(counts.sizes()).isEmpty();
        assertThat(counts.sizeSequences()).isEmpty();
        assertThat(counts.colors()).isEmpty();
        assertThat(counts.subcategories()).isEmpty();
        assertThat(counts.price()).isNull();
    }

    // ------------------------------------------------------------------ dữ liệu

    private static List<String> codes(ListingPage page) {
        return page.cards().stream().map(ListingCard::variantCode).toList();
    }

    private static ListingVariant row(
            int number,
            String code,
            ColorFamily color,
            String gender,
            long price,
            List<CategoryId> categoryIds,
            List<String> sizes,
            List<String> inStock,
            int daysAfterLaunch) {
        return new ListingVariant(
                variantId(number),
                new ProductId(uuid(100 + number)),
                code,
                "san-pham-" + code,
                "Sản phẩm " + code,
                "Màu " + code,
                color.name(),
                "sample/" + code + "-1.webp",
                "Ảnh " + code,
                price,
                null,
                0,
                gender,
                categoryIds,
                LAUNCHED_AT.plus(Duration.ofDays(daysAfterLaunch)),
                2,
                sizes,
                inStock,
                SearchText.of("Sản phẩm " + code));
    }

    private static CriteriaBuilder criteria(CategoryId categoryId) {
        return new CriteriaBuilder(categoryId);
    }

    /** Dựng tiêu chí đã áp luật sẵn, để test SQL không phụ thuộc {@code ListingCriteria.of}. */
    private static final class CriteriaBuilder {

        private final CategoryId categoryId;
        private Set<String> sizes = Set.of();
        private Set<ColorFamily> colors = Set.of();
        private @Nullable Long priceMin;
        private @Nullable Long priceMax;
        private Set<String> genders = Set.of();
        private Set<CategoryId> subcategories = Set.of();

        CriteriaBuilder(CategoryId categoryId) {
            this.categoryId = categoryId;
        }

        CriteriaBuilder sizes(String... values) {
            sizes = Set.of(values);
            return this;
        }

        CriteriaBuilder colors(ColorFamily... values) {
            colors = Set.of(values);
            return this;
        }

        CriteriaBuilder price(@Nullable Long min, @Nullable Long max) {
            priceMin = min;
            priceMax = max;
            return this;
        }

        CriteriaBuilder genders(String... values) {
            genders = Set.of(values);
            return this;
        }

        CriteriaBuilder subcategories(CategoryId... ids) {
            subcategories = Set.of(ids);
            return this;
        }

        ListingCriteria build() {
            return new ListingCriteria(
                    categoryId,
                    sizes,
                    colors,
                    priceMin,
                    priceMax,
                    genders,
                    subcategories,
                    categoryId.equals(NAM) ? NAM_CHILDREN : Set.of());
        }
    }
}
