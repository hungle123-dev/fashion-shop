package com.fashionshop.settings.setting.application.service;

import com.fashionshop.settings.setting.application.dto.SettingView;
import com.fashionshop.settings.setting.application.port.driven.SettingRepositoryPort;
import com.fashionshop.settings.setting.application.port.driving.SettingQueryUseCase;
import com.fashionshop.settings.setting.domain.exception.SettingNotFoundException;
import com.fashionshop.settings.setting.domain.model.Setting;
import com.fashionshop.settings.setting.domain.model.SettingKey;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class SettingQueryService implements SettingQueryUseCase {

    private final SettingRepositoryPort settings;

    SettingQueryService(SettingRepositoryPort settings) {
        this.settings = settings;
    }

    @Override
    @Transactional(readOnly = true)
    public SettingView get(String code) {
        SettingKey key = SettingKey.fromCode(code).orElseThrow(() -> new SettingNotFoundException(code));
        long value = settings.findAll().stream()
                .filter(setting -> setting.key() == key)
                .findFirst()
                .map(Setting::value)
                // Mã mới thêm vào code mà quên migration chèn dòng: dùng mặc định thay vì làm hỏng cả luồng gọi
                .orElse(key.defaultValue());
        return new SettingView(key.code(), value);
    }
}
