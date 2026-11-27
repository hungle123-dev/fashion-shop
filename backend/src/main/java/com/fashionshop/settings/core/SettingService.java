package com.fashionshop.settings.core;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Đọc cấu hình. Cache 30 giây (SRS 01 mục 9) và màn sửa (US-43) thêm khi làm module settings đầy đủ. */
@Service
public class SettingService {

    private final SettingRepository settings;

    SettingService(SettingRepository settings) {
        this.settings = settings;
    }

    @Transactional(readOnly = true)
    public long longValue(SettingKey key) {
        return settings.findValue(key).map(Long::parseLong).orElse(key.defaultValue());
    }
}
