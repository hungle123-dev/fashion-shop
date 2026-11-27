package com.fashionshop.settings.adapter.in.module;

import com.fashionshop.settings.api.SettingsApi;
import com.fashionshop.settings.core.SettingKey;
import com.fashionshop.settings.core.SettingService;
import org.springframework.stereotype.Component;

@Component
class SettingsApiAdapter implements SettingsApi {

    private final SettingService settings;

    SettingsApiAdapter(SettingService settings) {
        this.settings = settings;
    }

    @Override
    public long longValue(String code) {
        return settings.longValue(SettingKey.fromCode(code));
    }
}
