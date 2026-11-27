package com.fashionshop.catalog.domain;

import org.jspecify.annotations.Nullable;

/** SEO riêng của một danh mục; null thì frontend dựng giá trị mặc định (SRS-FE-16). */
public record CategorySeo(@Nullable String title, @Nullable String description) {}
