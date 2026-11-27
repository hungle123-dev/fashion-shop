package com.fashionshop.settings.adapter.out.persistence;

import java.time.Instant;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.relational.core.mapping.Table;

/** Trùng 1-1 với bảng settings.setting (SRS 08 mục 3, SRS-CODE-23). */
@Table(schema = "settings", name = "setting")
record SettingRecord(
        @Id String code,
        String value,
        @Nullable UUID updatedBy,
        Instant updatedAt,
        @Version int version) {}
