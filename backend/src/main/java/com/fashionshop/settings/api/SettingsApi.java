package com.fashionshop.settings.api;

/** Module khác đọc cấu hình CFG- qua interface này (SRS 01 mục 9). Mã là chuỗi CFG- để api không lộ kiểu core. */
public interface SettingsApi {

    /** Giá trị số nguyên hoặc tiền (đồng) của một mã CFG-. Mã không tồn tại thì ném lỗi NOT_FOUND. */
    long longValue(String code);
}
