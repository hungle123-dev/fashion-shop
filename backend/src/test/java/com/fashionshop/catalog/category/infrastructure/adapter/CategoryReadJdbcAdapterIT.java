package com.fashionshop.catalog.category.infrastructure.adapter;

import static com.fashionshop.catalog.category.fixtures.CategoryFixtures.categoryId;
import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.TestcontainersConfiguration;
import com.fashionshop.catalog.category.domain.valueobject.CategoryOutline;
import com.fashionshop.catalog.category.domain.valueobject.CategoryPath;
import com.fashionshop.catalog.category.domain.valueobject.CategorySeo;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jdbc.test.autoconfigure.DataJdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;

/** Slice JDBC không quét {@code @Component}, nên import adapter (SRS 12 mục 12). Mỗi test rollback sau khi chạy. */
@DataJdbcTest
@Import({TestcontainersConfiguration.class, CategoryReadJdbcAdapter.class})
class CategoryReadJdbcAdapterIT {

    private final CategoryReadJdbcAdapter adapter;
    private final JdbcClient jdbc;

    CategoryReadJdbcAdapterIT(CategoryReadJdbcAdapter adapter, JdbcClient jdbc) {
        this.adapter = adapter;
        this.jdbc = jdbc;
    }

    @Test
    void doc_moi_dong_ke_ca_danh_muc_an_va_seo_null() {
        insert(categoryId(1).value(), null, "Nam", "nam", "nam", 0, 2, true, "Thời trang nam", null);
        insert(categoryId(2).value(), categoryId(1).value(), "Giày", "giay", "nam/giay", 1, 0, false, null, null);

        List<CategoryOutline> outlines = adapter.findAllOutlines();

        assertThat(outlines)
                .containsExactlyInAnyOrder(
                        new CategoryOutline(
                                categoryId(1),
                                null,
                                "Nam",
                                new CategoryPath("nam"),
                                2,
                                true,
                                new CategorySeo("Thời trang nam", null)),
                        new CategoryOutline(
                                categoryId(2),
                                categoryId(1),
                                "Giày",
                                new CategoryPath("nam/giay"),
                                0,
                                false,
                                new CategorySeo(null, null)));
    }

    @Test
    void tra_danh_sach_rong_khi_chua_co_danh_muc() {
        assertThat(adapter.findAllOutlines()).isEmpty();
    }

    @Test
    void tim_chuyen_huong_theo_path_cu() {
        insert(categoryId(1).value(), null, "Giày", "giay-chay-bo", "giay-chay-bo", 0, 0, true, null, null);
        jdbc.sql("INSERT INTO catalog.category_redirect (old_path, category_id) VALUES ('giay-chay', :id)")
                .param("id", categoryId(1).value())
                .update();

        assertThat(adapter.findRedirect(new CategoryPath("giay-chay"))).contains(categoryId(1));
        assertThat(adapter.findRedirect(new CategoryPath("khong-co"))).isEmpty();
    }

    private void insert(
            UUID id,
            @Nullable UUID parentId,
            String name,
            String slug,
            String path,
            int depth,
            int sortOrder,
            boolean visible,
            @Nullable String seoTitle,
            @Nullable String seoDescription) {
        jdbc.sql("""
                        INSERT INTO catalog.category
                          (id, parent_id, name, slug, path, depth, sort_order, visible, seo_title, seo_description)
                        VALUES (:id, :parentId, :name, :slug, :path, :depth, :sortOrder, :visible, :seoTitle, :seoDescription)""")
                .param("id", id)
                .param("parentId", parentId)
                .param("name", name)
                .param("slug", slug)
                .param("path", path)
                .param("depth", depth)
                .param("sortOrder", sortOrder)
                .param("visible", visible)
                .param("seoTitle", seoTitle)
                .param("seoDescription", seoDescription)
                .update();
    }
}
