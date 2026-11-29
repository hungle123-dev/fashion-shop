package com.fashionshop.common.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.fashionshop.TestcontainersConfiguration;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Hạ tầng sự kiện chạy trên PostgreSQL thật (FS-3): sự kiện lỗi được JOB-04 gửi lại tới khi xong, JOB-08 chỉ xoá bản
 * lưu trữ quá hạn, cả hai lấy khoá ShedLock. {@code min-age=0s} để khỏi chờ 2 phút trong test.
 */
@SpringBootTest(properties = "shop.messaging.jobs.republish.min-age=0s")
@Import({TestcontainersConfiguration.class, EventJobsIT.ProbeConfig.class})
class EventJobsIT {

    private final ApplicationEventPublisher publisher;
    private final TransactionTemplate transactions;
    private final JdbcClient jdbc;
    private final Clock clock;
    private final EventRepublishJob republishJob;
    private final EventArchiveCleanupJob cleanupJob;
    private final FlakyListener listener;

    EventJobsIT(
            ApplicationEventPublisher publisher,
            TransactionTemplate transactions,
            JdbcClient jdbc,
            Clock clock,
            EventRepublishJob republishJob,
            EventArchiveCleanupJob cleanupJob,
            FlakyListener listener) {
        this.publisher = publisher;
        this.transactions = transactions;
        this.jdbc = jdbc;
        this.clock = clock;
        this.republishJob = republishJob;
        this.cleanupJob = cleanupJob;
        this.listener = listener;
    }

    @Test
    void su_kien_listener_loi_duoc_job_04_gui_lai_toi_khi_xong() {
        ProbeEvent event = new ProbeEvent(UUID.randomUUID());
        transactions.executeWithoutResult(status -> publisher.publishEvent(event));

        // Lần đầu listener ném lỗi: dòng publication chuyển FAILED, chưa xong
        await().atMost(Duration.ofSeconds(10)).until(() -> "FAILED".equals(status(event)));
        assertThat(listener.calls()).isEqualTo(1);

        republishJob.run();

        // Lần gửi lại chạy được: dòng chuyển sang bảng archive (completion-mode: archive)
        await().atMost(Duration.ofSeconds(10)).until(() -> status(event) == null);
        assertThat(listener.calls()).isEqualTo(2);
        assertThat(jdbc.sql("SELECT count(*) FROM common.event_publication_archive WHERE serialized_event LIKE :id")
                        .param("id", "%" + event.id() + "%")
                        .query(Long.class)
                        .single())
                .isEqualTo(1);
        assertThat(lockExists("EventRepublishJob")).isTrue();
    }

    @Test
    void job_08_chi_xoa_ban_luu_tru_qua_7_ngay() {
        UUID old = archive(Duration.ofDays(8));
        UUID recent = archive(Duration.ofDays(6));

        cleanupJob.run();

        List<UUID> left = jdbc.sql("SELECT id FROM common.event_publication_archive WHERE id IN (:old, :recent)")
                .param("old", old)
                .param("recent", recent)
                .query(UUID.class)
                .list();
        assertThat(left).containsExactly(recent);
        assertThat(lockExists("EventArchiveCleanupJob")).isTrue();
    }

    private @Nullable String status(ProbeEvent event) {
        return jdbc.sql("SELECT status FROM common.event_publication WHERE serialized_event LIKE :id")
                .param("id", "%" + event.id() + "%")
                .query(String.class)
                .optional()
                .orElse(null);
    }

    private UUID archive(Duration age) {
        UUID id = UUID.randomUUID();
        OffsetDateTime completed = OffsetDateTime.ofInstant(clock.instant().minus(age), ZoneOffset.UTC);
        jdbc.sql("""
                        INSERT INTO common.event_publication_archive
                          (id, listener_id, event_type, serialized_event, publication_date, completion_date, status)
                        VALUES (:id, 'probe', 'Probe', '{}', :completed, :completed, 'COMPLETED')""").param("id", id).param("completed", completed).update();
        return id;
    }

    private boolean lockExists(String name) {
        return jdbc.sql("SELECT count(*) FROM common.shedlock WHERE name = :name")
                        .param("name", name)
                        .query(Long.class)
                        .single()
                == 1;
    }

    record ProbeEvent(UUID id) {}

    /** Ném lỗi ở lần chạy đầu, chạy được từ lần thứ hai: giống lỗi tạm thời như mất kết nối. */
    static class FlakyListener {
        private final AtomicInteger calls = new AtomicInteger();

        /** Đọc qua phương thức: bean là proxy (listener bất đồng bộ), đọc thẳng field của proxy sẽ ra null. */
        int calls() {
            return calls.get();
        }

        @ApplicationModuleListener
        void on(ProbeEvent event) {
            if (calls.incrementAndGet() == 1) {
                throw new IllegalStateException("lỗi tạm thời của test");
            }
        }
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class ProbeConfig {
        @Bean
        FlakyListener flakyListener() {
            return new FlakyListener();
        }
    }
}
