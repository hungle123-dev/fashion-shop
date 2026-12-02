package com.fashionshop.location.division.application.dto;

/**
 * Kết quả {@code DivisionQueryUseCase.resolve}: tên tỉnh, tên phường tại lúc hỏi. Đơn hàng lưu bản tên này, nên đổi
 * tên đơn vị sau đó không làm đổi địa chỉ trên đơn cũ (SRS-LOC-01).
 */
public record DivisionView(String provinceCode, String provinceName, String wardCode, String wardName) {}
