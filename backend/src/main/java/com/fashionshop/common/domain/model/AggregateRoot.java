package com.fashionshop.common.domain.model;

import com.fashionshop.common.domain.event.DomainEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Gốc của aggregate: giữ sự kiện domain sinh ra trong phương thức nghiệp vụ cho tới khi service lưu xong và phát
 * ({@code publisher.publishAll(order.pullDomainEvents())}, SRS-CODE-30).
 */
public abstract class AggregateRoot<ID> extends Entity<ID> {

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    protected final void registerEvent(DomainEvent event) {
        domainEvents.add(event);
    }

    /** Trả bản sao rồi xoá, để gọi hai lần không phát trùng sự kiện. */
    public final List<DomainEvent> pullDomainEvents() {
        List<DomainEvent> pulled = List.copyOf(domainEvents);
        domainEvents.clear();
        return pulled;
    }
}
