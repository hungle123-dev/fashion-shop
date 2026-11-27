package com.fashionshop.common.domain.event;

import java.util.Collection;

/**
 * Cổng phát sự kiện cho {@code application.service}: service không phụ thuộc Spring
 * ({@code ApplicationEventPublisher}), chỉ phụ thuộc interface Java thuần này (luật 2, SRS 12 mục 3.1).
 */
public interface DomainEventPublisher {

    void publish(DomainEvent event);

    void publishAll(Collection<? extends DomainEvent> events);
}
