package com.fashionshop.catalog.product.application.dto;

import java.util.UUID;

/** Một size trong {@link VariantView}. */
public record VariantSkuView(UUID id, String code, String sizeLabel) {}
