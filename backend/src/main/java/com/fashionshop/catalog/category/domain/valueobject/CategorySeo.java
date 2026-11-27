package com.fashionshop.catalog.category.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import org.jspecify.annotations.Nullable;

/** SEO admin đặt cho danh mục. Chưa đặt thì null; giá trị mặc định do frontend dựng (SRS-FE-16). */
public record CategorySeo(@Nullable String title, @Nullable String description) implements ValueObject {}
