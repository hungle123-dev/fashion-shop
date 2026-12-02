package com.fashionshop.location.division.application.dto;

/** Một tỉnh, thành phố cho ô chọn tỉnh (02-catalog mục 9). Chỉ kiểu JDK, không lộ kiểu domain (ARCH-12). */
public record ProvinceView(String code, String name) {}
