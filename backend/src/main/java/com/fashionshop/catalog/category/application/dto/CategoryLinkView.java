package com.fashionshop.catalog.category.application.dto;

/** Một mắt của breadcrumb (US-01 #6). {@code path} là path trần, frontend ghép {@code /danh-muc/}. */
public record CategoryLinkView(String name, String path) {}
