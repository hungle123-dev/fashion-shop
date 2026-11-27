package com.fashionshop.catalog.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.domain.CategoryTree.Node;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;

class CategoryTreeTest {

    private final UUID nam = UUID.randomUUID();
    private final UUID nu = UUID.randomUUID();
    private final UUID giay = UUID.randomUUID();
    private final UUID chayBo = UUID.randomUUID();

    @Test
    void dung_cay_tu_danh_sach_phang() {
        // Con đứng TRƯỚC cha trong danh sách: kết quả không được phụ thuộc thứ tự đầu vào
        List<Node> tree = CategoryTree.from(List.of(
                        outline(giay, nam, "Giày", "nam/giay", 0, true),
                        outline(nam, null, "Nam", "nam", 1, true),
                        outline(nu, null, "Nữ", "nu", 2, true)))
                .roots();

        assertThat(tree).extracting(Node::name).containsExactly("Nam", "Nữ");
        assertThat(tree.get(0).children()).extracting(Node::path).containsExactly("nam/giay");
        assertThat(tree.get(1).children()).isEmpty();
    }

    @Test
    void bo_danh_muc_an_va_ca_nhanh_con_chau() {
        // SRS-CAT-07: danh mục có tổ tiên bị ẩn cũng không hiện, dù bản thân visible = true
        List<Node> tree = CategoryTree.from(List.of(
                        outline(nam, null, "Nam", "nam", 0, false),
                        outline(giay, nam, "Giày", "nam/giay", 0, true),
                        outline(chayBo, giay, "Chạy bộ", "nam/giay/chay-bo", 0, true),
                        outline(nu, null, "Nữ", "nu", 1, true)))
                .roots();

        assertThat(tree).extracting(Node::name).containsExactly("Nữ");
    }

    @Test
    void sap_xep_anh_em_theo_sort_order_roi_theo_ten() {
        List<Node> tree = CategoryTree.from(List.of(
                        outline(nu, null, "Nữ", "nu", 2, true),
                        outline(giay, null, "Giày", "giay", 1, true),
                        outline(nam, null, "Nam", "nam", 1, true)))
                .roots();

        assertThat(tree).extracting(Node::name).containsExactly("Giày", "Nam", "Nữ");
    }

    @Test
    void danh_sach_rong_tra_cay_rong() {
        assertThat(CategoryTree.from(List.of()).roots()).isEmpty();
    }

    private static CategoryOutline outline(
            UUID id, @Nullable UUID parentId, String name, String path, int sortOrder, boolean visible) {
        return new CategoryOutline(id, parentId, name, path, sortOrder, visible);
    }
}
