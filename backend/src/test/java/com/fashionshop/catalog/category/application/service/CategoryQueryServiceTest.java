package com.fashionshop.catalog.category.application.service;

import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.aChild;
import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.aRoot;
import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.anOutline;
import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.categoryId;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.fashionshop.catalog.category.application.dto.CategoryLinkView;
import com.fashionshop.catalog.category.application.dto.CategoryResolutionView;
import com.fashionshop.catalog.category.application.port.driven.CategoryReadPort;
import com.fashionshop.catalog.category.domain.exception.CategoryNotFoundException;
import com.fashionshop.catalog.category.domain.valueobject.CategoryId;
import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import com.fashionshop.catalog.category.domain.valueobject.CategoryPath;
import com.fashionshop.catalog.category.domain.valueobject.CategorySeo;
import com.fashionshop.common.domain.error.ErrorCode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class CategoryQueryServiceTest {

    private final FakeCategoryReadPort categories = new FakeCategoryReadPort();
    private final CategoryQueryService service = new CategoryQueryService(categories);

    @Test
    void tim_thay_tra_breadcrumb_tu_goc_va_con_dang_hien_thi() {
        categories.outlines = List.of(
                aRoot(1, "Nam", "nam"),
                new CategoryOutline(
                        categoryId(2),
                        categoryId(1),
                        "Giày",
                        new CategoryPath("nam/giay"),
                        0,
                        true,
                        new CategorySeo("Giày nam chính hãng", null)),
                aChild(3, 2, "Chạy bộ", "nam/giay/chay-bo"),
                anOutline(4, 2, "Sandal", "nam/giay/sandal", 0, false));

        CategoryResolutionView result = service.resolve("nam/giay");

        assertThat(result).isInstanceOfSatisfying(CategoryResolutionView.Found.class, found -> {
            assertThat(found.id()).isEqualTo(categoryId(2).value());
            assertThat(found.seoTitle()).isEqualTo("Giày nam chính hãng");
            assertThat(found.seoDescription()).isNull();
            assertThat(found.breadcrumb())
                    .containsExactly(new CategoryLinkView("Nam", "nam"), new CategoryLinkView("Giày", "nam/giay"));
            assertThat(found.children()).singleElement().satisfies(child -> {
                assertThat(child.name()).isEqualTo("Chạy bộ");
                assertThat(child.children()).isEmpty();
            });
        });
    }

    @Test
    void chap_nhan_path_co_gach_cheo_o_dau_cuoi() {
        categories.outlines = List.of(aRoot(1, "Nam", "nam"));

        assertThat(service.resolve("/nam/")).isInstanceOf(CategoryResolutionView.Found.class);
    }

    @Test
    void path_rac_nem_category_not_found() {
        assertThatThrownBy(() -> service.resolve("Nam//GIAY"))
                .isInstanceOfSatisfying(
                        CategoryNotFoundException.class,
                        error -> assertThat(error.code()).isEqualTo(ErrorCode.NOT_FOUND));
    }

    @Test
    void US01_AC3_danh_muc_an_nem_category_not_found() {
        categories.outlines = List.of(anOutline(1, null, "Nam", "nam", 0, false), aChild(2, 1, "Giày", "nam/giay"));

        assertThatThrownBy(() -> service.resolve("nam/giay")).isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void US29_AC3_path_cu_tra_chuyen_huong_toi_path_hien_tai() {
        categories.outlines = List.of(aRoot(1, "Giày", "giay"), aChild(2, 1, "Chạy bộ", "giay/giay-chay-bo"));
        categories.redirects.put(new CategoryPath("giay/giay-chay"), categoryId(2));

        assertThat(service.resolve("giay/giay-chay"))
                .isEqualTo(new CategoryResolutionView.Redirect("/danh-muc/giay/giay-chay-bo"));
    }

    @Test
    void chuyen_huong_toi_danh_muc_dang_an_nem_category_not_found() {
        // Chuyển hướng tới trang 404 không có ích (02-catalog, hình dạng resolve)
        categories.outlines = List.of(anOutline(1, null, "Giày", "giay", 0, false));
        categories.redirects.put(new CategoryPath("giay-cu"), categoryId(1));

        assertThatThrownBy(() -> service.resolve("giay-cu")).isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void khong_co_ca_danh_muc_lan_chuyen_huong_nem_category_not_found() {
        categories.outlines = List.of(aRoot(1, "Nam", "nam"));

        assertThatThrownBy(() -> service.resolve("nu")).isInstanceOf(CategoryNotFoundException.class);
    }

    @Test
    void tim_id_theo_path_ke_ca_danh_muc_an() {
        categories.outlines = List.of(anOutline(1, null, "Nam", "nam", 0, false), aChild(2, 1, "Giày", "nam/giay"));

        assertThat(service.findIdByPath("nam/giay")).contains(categoryId(2).value());
        assertThat(service.findIdByPath("nu")).isEmpty();
        assertThat(service.findIdByPath("Nam//GIAY")).isEmpty();
    }

    /** Port giả viết tay (SRS 12 mục 12): đủ đơn giản, không cần mock framework. */
    // --- findVisibleByPath (FS-15, API danh sách) ---

    @Test
    void find_visible_tra_danh_muc_kem_mot_tang_con_dang_hien_thi() {
        categories.outlines = List.of(
                aRoot(1, "Nam", "nam"),
                aChild(2, 1, "Giày", "nam/giay"),
                aChild(3, 2, "Chạy bộ", "nam/giay/chay-bo"),
                anOutline(4, 1, "Áo ẩn", "nam/ao-an", 0, false));

        assertThat(service.findVisibleByPath("nam")).hasValueSatisfying(node -> {
            assertThat(node.id()).isEqualTo(categoryId(1).value());
            assertThat(node.children()).singleElement().satisfies(child -> {
                assertThat(child.path()).isEqualTo("nam/giay");
                assertThat(child.children()).isEmpty();
            });
        });
    }

    @Test
    void find_visible_rong_khi_an_khong_co_hoac_path_rac() {
        categories.outlines = List.of(aRoot(1, "Nam", "nam"), anOutline(2, 1, "Áo ẩn", "nam/ao-an", 0, false));

        assertThat(service.findVisibleByPath("nam/ao-an")).isEmpty();
        assertThat(service.findVisibleByPath("nu")).isEmpty();
        assertThat(service.findVisibleByPath("Nam//X")).isEmpty();
    }

    private static final class FakeCategoryReadPort implements CategoryReadPort {
        private List<CategoryOutline> outlines = List.of();
        private final Map<CategoryPath, CategoryId> redirects = new HashMap<>();

        @Override
        public List<CategoryOutline> findAllOutlines() {
            return outlines;
        }

        @Override
        public Optional<CategoryId> findRedirect(CategoryPath oldPath) {
            return Optional.ofNullable(redirects.get(oldPath));
        }
    }
}
