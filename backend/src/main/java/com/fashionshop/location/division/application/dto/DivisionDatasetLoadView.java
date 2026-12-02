package com.fashionshop.location.division.application.dto;

/**
 * Kết quả một lần nạp file đơn vị hành chính, để ghi log lúc khởi động.
 *
 * @param loaded {@code false} khi file không mới hơn phiên bản đã nạp, không ghi gì
 * @param deactivatedWardCount số phường vừa chuyển sang không hoạt động vì không còn trong file
 */
public record DivisionDatasetLoadView(
        String version, boolean loaded, int provinceCount, int wardCount, int deactivatedWardCount) {}
