package com.fashionshop.common.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.events.AbandonPolicy;
import org.springframework.modulith.events.AbandonedEventPublications;
import org.springframework.modulith.events.EventPublication;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;

class EventRepublishJobTest {

    private final FakeFailed failed = new FakeFailed();
    private final FakeAbandoned abandoned = new FakeAbandoned();
    private final SimpleMeterRegistry meters = new SimpleMeterRegistry();
    private final EventRepublishJob job = new EventRepublishJob(failed, abandoned, meters, Duration.ofMinutes(2));

    @Test
    void gui_lai_su_kien_that_bai_cu_hon_min_age() {
        job.run();

        assertThat(failed.calls).hasSize(1);
        assertThat(failed.calls.getFirst().getMinAge()).isEqualTo(Duration.ofMinutes(2));
    }

    @Test
    void moi_su_kien_bi_bo_chi_bao_mot_lan() {
        abandoned.publications.add(new Publication(UUID.randomUUID()));

        job.run();
        job.run();
        assertThat(stuckCount()).isEqualTo(1);

        abandoned.publications.add(new Publication(UUID.randomUUID()));
        job.run();
        assertThat(stuckCount()).isEqualTo(2);
    }

    private double stuckCount() {
        return meters.get("events.stuck").counter().count();
    }

    private static final class FakeFailed implements FailedEventPublications {
        final List<ResubmissionOptions> calls = new ArrayList<>();

        @Override
        public void resubmit(ResubmissionOptions options) {
            calls.add(options);
        }

        @Override
        public void applyAbandonPolicy() {}

        @Override
        public void applyAbandonPolicy(AbandonPolicy policy) {}
    }

    private static final class FakeAbandoned implements AbandonedEventPublications {
        final List<EventPublication> publications = new ArrayList<>();

        @Override
        public Collection<? extends EventPublication> findAll() {
            return publications;
        }

        @Override
        public void deletePublications(Predicate<EventPublication> filter) {}

        @Override
        public void deletePublicationsOlderThan(Duration duration) {}
    }

    private record Publication(UUID id) implements EventPublication {
        @Override
        public UUID getIdentifier() {
            return id;
        }

        @Override
        public Object getEvent() {
            return "su-kien";
        }

        @Override
        public Instant getPublicationDate() {
            return Instant.EPOCH;
        }

        @Override
        public Optional<Instant> getCompletionDate() {
            return Optional.empty();
        }

        @Override
        public Status getStatus() {
            return Status.ABANDONED;
        }

        @Override
        public Instant getLastResubmissionDate() {
            return Instant.EPOCH;
        }

        @Override
        public int getCompletionAttempts() {
            return 10;
        }
    }
}
