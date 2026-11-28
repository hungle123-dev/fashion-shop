package com.fashionshop.settings.setting.infrastructure.persistence.entity;

import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

/** Một dòng {@code settings.setting}, kiểu cột thô (SRS-CODE-23). {@code value} là chuỗi, mapper đổi sang số. */
@Table(schema = "settings", name = "setting")
public record SettingJdbcEntity(
        @Id String code,
        String value,
        @Nullable UUID updatedBy,
        Instant updatedAt,
        @Version Integer version) {}
