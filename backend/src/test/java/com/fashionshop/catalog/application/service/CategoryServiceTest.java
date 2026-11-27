package com.fashionshop.catalog.application.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.catalog.application.port.in.CategoryNodeView;
import com.fashionshop.catalog.application.port.out.CategoryReadModel;
import com.fashionshop.catalog.domain.CategoryOutline;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class CategoryServiceTest {

    @Test
    void tra_cay_danh_muc_dang_hien_thi_duoi_dang_view() {
        UUID nam = UUID.randomUUID();
        UUID giay = UUID.randomUUID();
        CategoryReadModel categories = () -> List.of(
                new CategoryOutline(nam, null, "Nam", "nam", 0, true),
                new CategoryOutline(giay, nam, "Giày", "nam/giay", 0, true));

        List<CategoryNodeView> tree = new CategoryService(categories).getCategoryTree();

        assertThat(tree).extracting(CategoryNodeView::path).containsExactly("nam");
        assertThat(tree.get(0).children()).extracting(CategoryNodeView::path).containsExactly("nam/giay");
    }
}
