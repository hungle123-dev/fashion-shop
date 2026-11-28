package com.fashionshop.settings.setting.domain.model;

import com.fashionshop.common.domain.model.AggregateRoot;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/**
 * Giá trị hiện tại của một cấu hình. Lát FS-12 chỉ đọc nên chưa có phương thức đổi giá trị; sửa cấu hình (kiểm khoảng
 * hợp lệ, phát {@code SettingChanged}, SRS-ADM-10) thêm ở FS-53.
 */
public final class Setting extends AggregateRoot<SettingKey> {

    private final SettingKey key;
    private final long value;
    private final int version;
    private final @Nullable UUID updatedBy;
    private final Instant updatedAt;

    private Setting(SettingKey key, long value, int version, @Nullable UUID updatedBy, Instant updatedAt) {
        this.key = Objects.requireNonNull(key, "key");
        this.value = value;
        this.version = version;
        this.updatedBy = updatedBy;
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /** Dựng lại từ lưu trữ, chỉ mapper gọi (SRS-CODE-10, ARCH-10). Không kiểm lại khoảng hợp lệ. */
    public static Setting restore(
            SettingKey key, long value, int version, @Nullable UUID updatedBy, Instant updatedAt) {
        return new Setting(key, value, version, updatedBy, updatedAt);
    }

    @Override
    public SettingKey id() {
        return key;
    }

    public SettingKey key() {
        return key;
    }

    public long value() {
        return value;
    }

    public int version() {
        return version;
    }

    /** Nhân viên sửa lần cuối; null khi vẫn là giá trị mặc định do migration chèn. */
    public @Nullable UUID updatedBy() {
        return updatedBy;
    }

    public Instant updatedAt() {
        return updatedAt;
    }
}
