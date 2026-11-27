package com.fashionshop.common.domain.model;

/**
 * Entity bên trong một aggregate: bằng nhau khi cùng lớp và cùng id, không theo giá trị các trường (SRS 12 mục 2.5).
 */
public abstract class Entity<ID> {

    public abstract ID id();

    @Override
    public final boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        // So lớp cụ thể: Order và OrderLine cùng id (khó xảy ra với UUIDv7) vẫn không được coi là bằng nhau
        return other != null && other.getClass() == getClass() && id().equals(((Entity<?>) other).id());
    }

    @Override
    public final int hashCode() {
        return 31 * getClass().hashCode() + id().hashCode();
    }
}
