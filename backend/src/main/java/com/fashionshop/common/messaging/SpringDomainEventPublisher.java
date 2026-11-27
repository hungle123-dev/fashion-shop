package com.fashionshop.common.messaging;

import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.event.DomainEventPublisher;
import java.util.Collection;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

/**
 * Phát qua {@link ApplicationEventPublisher}: Spring Modulith chặn ở đây và ghi một dòng {@code event_publication}
 * cho mỗi listener giao dịch, trong cùng giao dịch của service (ADR-005, SRS-GEN-16).
 */
@Component
class SpringDomainEventPublisher implements DomainEventPublisher {

    private final ApplicationEventPublisher publisher;

    SpringDomainEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(DomainEvent event) {
        publisher.publishEvent(event);
    }

    @Override
    public void publishAll(Collection<? extends DomainEvent> events) {
        events.forEach(publisher::publishEvent);
    }
}
