package com.fashionshop.catalog.application.port.in;

import java.util.List;

/** Cây danh mục đang hiển thị cho khách (US-01 #1, SRS 02 mục 5: GET /api/v1/categories/tree). */
public interface GetCategoryTreeQuery {

    List<CategoryNodeView> getCategoryTree();
}
