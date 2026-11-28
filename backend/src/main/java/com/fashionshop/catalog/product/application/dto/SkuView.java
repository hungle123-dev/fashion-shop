package com.fashionshop.catalog.product.application.dto;

import java.util.UUID;

/** Một size trong {@link VariantView}. */
public record SkuView(UUID id, String code, String sizeLabel) {}
