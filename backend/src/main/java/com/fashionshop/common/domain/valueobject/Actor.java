package com.fashionshop.common.domain.valueobject;

import com.fashionshop.common.domain.model.ValueObject;
import java.util.Objects;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

/** Người hoặc hệ thống gây ra sự kiện. {@code id} null với khách vãng lai, tác vụ hệ thống, cổng thanh toán. */
public record Actor(ActorType type, @Nullable UUID id) implements ValueObject {

    public Actor {
        Objects.requireNonNull(type, "type");
    }

    public static Actor customer(@Nullable UUID customerId) {
        return new Actor(ActorType.CUSTOMER, customerId);
    }

    public static Actor staff(UUID staffId) {
        return new Actor(ActorType.STAFF, Objects.requireNonNull(staffId, "staffId"));
    }

    public static Actor system() {
        return new Actor(ActorType.SYSTEM, null);
    }

    public static Actor gateway() {
        return new Actor(ActorType.GATEWAY, null);
    }
}
