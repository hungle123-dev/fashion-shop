package com.fashionshop.catalog.listing.domain.model;

import com.fashionshop.catalog.listing.domain.valueobject.CategoryId;
import com.fashionshop.catalog.listing.domain.valueobject.ListingVariant;
import com.fashionshop.catalog.listing.domain.valueobject.ProductSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.SearchText;
import com.fashionshop.catalog.listing.domain.valueobject.VariantId;
import com.fashionshop.catalog.listing.domain.valueobject.VariantSnapshot;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategories;
import com.fashionshop.catalog.listing.domain.valueobject.VisibleCategory;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Tính các dòng bảng đọc của một sản phẩm (SRS-CAT-09, 10). Domain service (SRS-CODE-13): không trạng thái ngoài tập
 * danh mục đang hiển thị nhận lúc dựng, không gọi port.
 *
 * <p>Một biến thể có dòng khi là <b>biến thể hiển thị</b> (SRS-CAT-01): sản phẩm {@code ACTIVE}, biến thể
 * {@code ACTIVE}, có ít nhất một ảnh, danh mục chính đang hiển thị (nó và mọi tổ tiên, US-01 #3).
 */
public final class ListingPolicy {

    private final VisibleCategories categories;

    public ListingPolicy(VisibleCategories categories) {
        this.categories = Objects.requireNonNull(categories, "categories");
    }

    /**
     * Biến thể hiển thị (SRS-CAT-01): dùng chung cho bảng đọc (danh mục, tìm kiếm) và ô chọn màu của trang sản phẩm
     * (SRS-CAT-13), để hai nơi không lệch nhau. Nhận giá trị rời vì hai nơi có kiểu snapshot khác nhau.
     */
    public boolean isVisible(
            boolean productActive, CategoryId primaryCategoryId, boolean variantActive, boolean hasImage) {
        return productActive && categories.contains(primaryCategoryId) && variantActive && hasImage;
    }

    /**
     * @param storedInStockSizes size còn hàng theo biến thể, đọc từ {@code sku_stock_state} (SRS-CAT-10): trạng thái
     *     đến từ inventory, không có trong dữ liệu catalog. Biến thể chưa có trạng thái nào thì rỗng: SKU mới có tồn
     *     kho 0 cho tới khi nhập hàng.
     * @return rỗng nếu sản phẩm không có biến thể hiển thị nào
     */
    public List<ListingVariant> rowsFor(ProductSnapshot product, Map<VariantId, List<String>> storedInStockSizes) {
        List<VariantSnapshot> visible = product.variants().stream()
                .filter(variant -> isVisible(
                        product.active(), product.primaryCategoryId(), variant.active(), variant.coverImage() != null))
                .toList();
        if (visible.isEmpty()) {
            return List.of();
        }
        Instant launchedAt = product.launchedAt();
        if (launchedAt == null) {
            // Product đặt launchedAt ngay lần đầu ACTIVE (SRS-CAT-16), thiếu là dữ liệu hỏng chứ không phải lỗi nhập
            throw new IllegalStateException(
                    "Sản phẩm ACTIVE thiếu launchedAt: " + product.id().value());
        }
        List<VisibleCategory> productCategories = categoriesOf(product);
        List<CategoryId> categoryIds =
                productCategories.stream().map(VisibleCategory::id).toList();
        List<String> categoryNames =
                productCategories.stream().map(VisibleCategory::name).toList();

        List<ListingVariant> rows = new ArrayList<>();
        for (VariantSnapshot variant : visible) {
            VariantSnapshot.CoverImage cover = Objects.requireNonNull(variant.coverImage());
            rows.add(new ListingVariant(
                    variant.id(),
                    product.id(),
                    variant.code(),
                    variant.path(),
                    product.name(),
                    variant.colorName(),
                    variant.colorFamily(),
                    cover.key(),
                    cover.alt(),
                    variant.price(),
                    variant.compareAtPrice(),
                    variant.discountPercent(),
                    product.gender(),
                    categoryIds,
                    launchedAt,
                    visible.size(),
                    variant.sizes(),
                    keptInStockSizes(variant, storedInStockSizes),
                    searchText(product, variant, categoryNames)));
        }
        return List.copyOf(rows);
    }

    /**
     * Danh mục chính rồi các danh mục phụ (sắp theo id cho kết quả cố định), mỗi cái kèm tổ tiên từ gốc xuống, bỏ
     * trùng. Danh mục phụ đang ẩn bị bỏ: trang của nó trả 404 nên không cần có trong {@code category_ids}.
     */
    private List<VisibleCategory> categoriesOf(ProductSnapshot product) {
        Stream<CategoryId> secondaries = product.secondaryCategoryIds().stream()
                .sorted(Comparator.comparing(id -> id.value().toString()));
        Map<CategoryId, VisibleCategory> distinct = new LinkedHashMap<>();
        Stream.concat(Stream.of(product.primaryCategoryId()), secondaries)
                .flatMap(id -> categories.lineageOf(id).stream())
                .forEach(category -> distinct.putIfAbsent(category.id(), category));
        return List.copyOf(distinct.values());
    }

    /** Chỉ giữ size biến thể còn bán, theo thứ tự hiển thị của biến thể: size đã bỏ không còn lọc được. */
    private static List<String> keptInStockSizes(
            VariantSnapshot variant, Map<VariantId, List<String>> storedInStockSizes) {
        List<String> stored = storedInStockSizes.getOrDefault(variant.id(), List.of());
        return variant.sizes().stream().filter(stored::contains).toList();
    }

    /** Tên sản phẩm, tên màu, tên các danh mục (02-catalog SRS-CAT-09), để "ao thun nam den" khớp được. */
    private static SearchText searchText(ProductSnapshot product, VariantSnapshot variant, List<String> categoryNames) {
        List<String> parts = new ArrayList<>();
        parts.add(product.name());
        parts.add(variant.colorName());
        parts.addAll(categoryNames);
        return SearchText.of(parts.toArray(String[]::new));
    }
}
