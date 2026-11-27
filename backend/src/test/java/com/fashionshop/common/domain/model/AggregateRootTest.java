package com.fashionshop.common.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import com.fashionshop.common.domain.event.DomainEvent;
import com.fashionshop.common.domain.valueobject.Actor;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AggregateRootTest {

    private static final UUID ID = UUID.fromString("019abcde-0000-7000-8000-000000000001");

    @Test
    void pull_tra_su_kien_da_ghi_roi_xoa_de_khong_phat_trung() {
        SampleAggregate aggregate = new SampleAggregate(ID);
        aggregate.rename();

        assertThat(aggregate.pullDomainEvents()).hasSize(1).first().isInstanceOf(SampleRenamed.class);
        assertThat(aggregate.pullDomainEvents()).isEmpty();
    }

    @Test
    void bang_nhau_theo_id_va_lop_cu_the() {
        assertThat(new SampleAggregate(ID))
                .isEqualTo(new SampleAggregate(ID))
                .hasSameHashCodeAs(new SampleAggregate(ID));
        assertThat(new SampleAggregate(ID)).isNotEqualTo(new OtherAggregate(ID));
    }

    record SampleRenamed(UUID eventId, Instant occurredAt, Actor actor) implements DomainEvent {}

    static final class SampleAggregate extends AggregateRoot<UUID> {
        private final UUID id;

        SampleAggregate(UUID id) {
            this.id = id;
        }

        @Override
        public UUID id() {
            return id;
        }

        void rename() {
            registerEvent(new SampleRenamed(UUID.randomUUID(), Instant.EPOCH, Actor.system()));
        }
    }

    static final class OtherAggregate extends AggregateRoot<UUID> {
        private final UUID id;

        OtherAggregate(UUID id) {
            this.id = id;
        }

        @Override
        public UUID id() {
            return id;
        }
    }
}
