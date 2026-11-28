package com.fashionshop.settings.setting.infrastructure.mapper;

import com.fashionshop.settings.setting.domain.model.Setting;
import com.fashionshop.settings.setting.domain.model.SettingKey;
import com.fashionshop.settings.setting.infrastructure.persistence.entity.SettingJdbcEntity;
import java.util.Optional;

/** Đổi bản ghi ↔ domain (SRS-CODE-27). */
public final class SettingMapper {

    private SettingMapper() {}

    /**
     * Rỗng khi mã trong database không còn trong {@link SettingKey} (mã đã bỏ khỏi code): bỏ qua dòng đó thay vì làm
     * hỏng việc đọc mọi cấu hình khác.
     */
    public static Optional<Setting> toDomain(SettingJdbcEntity entity) {
        return SettingKey.fromCode(entity.code())
                .map(key -> Setting.restore(
                        key, Long.parseLong(entity.value()), entity.version(), entity.updatedBy(), entity.updatedAt()));
    }

    public static SettingJdbcEntity toEntity(Setting setting) {
        return new SettingJdbcEntity(
                setting.key().code(),
                Long.toString(setting.value()),
                setting.updatedBy(),
                setting.updatedAt(),
                setting.version());
    }
}
