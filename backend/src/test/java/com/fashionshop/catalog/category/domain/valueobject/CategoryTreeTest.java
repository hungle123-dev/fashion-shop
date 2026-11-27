package com.fashionshop.catalog.category.domain.valueobject;

import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.aChild;
import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.aRoot;
import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.anOutline;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CategoryTreeTest {

    @Test
    void US01_AC1_thay_du_cac_cap_cua_cay() {
        CategoryTree tree = CategoryTree.from(List.of(
                aRoot(1, "Nam", "nam"), aChild(2, 1, "Giày", "nam/giay"), aChild(3, 2, "Chạy bộ", "nam/giay/chay-bo")));

        CategoryNode nam = tree.roots().getFirst();
        CategoryNode giay = nam.children().getFirst();
        CategoryNode chayBo = giay.children().getFirst();

        assertThat(tree.roots()).hasSize(1);
        assertThat(nam.outline().name()).isEqualTo("Nam");
        assertThat(giay.outline().name()).isEqualTo("Giày");
        assertThat(chayBo.outline().name()).isEqualTo("Chạy bộ");
        assertThat(chayBo.children()).isEmpty();
    }

    @Test
    void US01_AC1_anh_em_sap_theo_thu_tu_admin_dat_truoc() {
        CategoryTree tree = CategoryTree.from(List.of(
                anOutline(1, null, "Ao", "ao", 2, true),
                anOutline(2, null, "Zip", "zip", 1, true),
                anOutline(3, null, "Mới", "moi", 0, true)));

        assertThat(namesOf(tree.roots())).containsExactly("Mới", "Zip", "Ao");
    }

    @Test
    void US01_AC1_cung_thu_tu_thi_sap_theo_ten_tieng_viet() {
        // compareTo theo mã Unicode sẽ cho: Ao, Dép, Quần, Áo, Đầm (chữ có dấu xuống cuối)
        CategoryTree tree = CategoryTree.from(List.of(
                aRoot(1, "Quần", "quan"),
                aRoot(2, "Áo", "ao-co-dau"),
                aRoot(3, "Đầm", "dam"),
                aRoot(4, "Ao", "ao"),
                aRoot(5, "Dép", "dep")));

        assertThat(namesOf(tree.roots())).containsExactly("Ao", "Áo", "Dép", "Đầm", "Quần");
    }

    @Test
    void US01_AC1_cung_thu_tu_cung_ten_thi_sap_theo_id() {
        CategoryTree tree = CategoryTree.from(
                List.of(aRoot(2, "Sale", "sale-2"), aRoot(1, "Sale", "sale-1"), aRoot(3, "Sale", "sale-3")));

        assertThat(tree.roots())
                .extracting(node -> node.outline().path().value())
                .containsExactly("sale-1", "sale-2", "sale-3");
    }

    @Test
    void US01_AC3_danh_muc_an_keo_theo_ca_nhanh_con() {
        CategoryTree tree = CategoryTree.from(List.of(
                anOutline(1, null, "Nam", "nam", 0, false),
                aChild(2, 1, "Giày", "nam/giay"),
                aChild(3, 2, "Chạy bộ", "nam/giay/chay-bo"),
                aRoot(4, "Nữ", "nu")));

        assertThat(namesOf(tree.roots())).containsExactly("Nữ");
    }

    @Test
    void US01_AC3_danh_muc_giua_bi_an_thi_cha_van_hien_nhung_mat_nhanh_do() {
        CategoryTree tree = CategoryTree.from(List.of(
                aRoot(1, "Nam", "nam"),
                anOutline(2, 1, "Giày", "nam/giay", 0, false),
                aChild(3, 2, "Chạy bộ", "nam/giay/chay-bo"),
                aChild(4, 1, "Áo", "nam/ao")));

        CategoryNode nam = tree.roots().getFirst();

        assertThat(namesOf(nam.children())).containsExactly("Áo");
    }

    @Test
    void dung_duoc_cay_khi_con_dung_truoc_cha_trong_danh_sach() {
        // Adapter không sắp (SRS-CAT 02 thiết kế C1): thứ tự dòng từ DB là bất kỳ
        CategoryTree tree = CategoryTree.from(List.of(
                aChild(3, 2, "Chạy bộ", "nam/giay/chay-bo"), aChild(2, 1, "Giày", "nam/giay"), aRoot(1, "Nam", "nam")));

        assertThat(tree.roots().getFirst().children().getFirst().children())
                .extracting(node -> node.outline().name())
                .containsExactly("Chạy bộ");
    }

    @Test
    void cay_rong_khi_chua_co_danh_muc() {
        assertThat(CategoryTree.from(List.of()).roots()).isEmpty();
    }

    private static List<String> namesOf(List<CategoryNode> nodes) {
        return nodes.stream().map(node -> node.outline().name()).toList();
    }
}
