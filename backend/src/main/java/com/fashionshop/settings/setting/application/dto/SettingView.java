package com.fashionshop.settings.setting.application.dto;

/**
 * Giá trị cấu hình trả cho module khác.
 *
 * @param value số nguyên, hoặc tiền tính bằng đồng; module dùng tự đổi sang kiểu của mình (ví dụ {@code Money})
 */
public record SettingView(String code, long value) {}
