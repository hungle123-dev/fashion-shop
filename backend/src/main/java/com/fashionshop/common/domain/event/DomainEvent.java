package com.fashionshop.common.domain.event;

import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.UUID;

/**
 * Sự kiện domain (SRS-GEN-15). {@code eventId} để bên nghe xử lý idempotent khi Modulith gửi lại (SRS-GEN-17).
 */
public interface DomainEvent {

    UUID eventId();

    Instant occurredAt();

    Actor actor();
}
