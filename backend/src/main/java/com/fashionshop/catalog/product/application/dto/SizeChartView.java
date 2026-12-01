package com.fashionshop.catalog.product.application.dto;

import java.util.List;

/**
 * Bảng size để khách xem trên trang sản phẩm (US-09, SRS-CAT-13). Chỉ đọc: luật khi tạo, sửa (SRS-CAT-18: 2 – 10 cột,
 * 1 – 30 dòng, ô tối đa 30 ký tự) thuộc aggregate {@code SizeChart} của FS-48, dữ liệu lưu rồi thì đã qua luật đó.
 *
 * @param columns tiêu đề cột, cột đầu là size ({@code ["Size", "Ngực (cm)"]})
 * @param rows mỗi dòng một size, cùng số ô với {@code columns}
 */
public record SizeChartView(String name, List<String> columns, List<List<String>> rows) {

    public SizeChartView {
        columns = List.copyOf(columns);
        rows = rows.stream().<List<String>>map(List::copyOf).toList();
    }
}
