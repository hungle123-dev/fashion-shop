package com.fashionshop.common.messaging;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * JOB-08 (SRS-GEN-18): xoá sự kiện đã xử lý xong quá hạn giữ khỏi {@code common.event_publication_archive}.
 *
 * <p>{@code completion-mode: archive} chuyển sự kiện xong sang bảng archive thay vì xoá, để còn tra lại khi điều tra
 * lỗi; không dọn thì bảng lớn mãi. Viết thẳng câu {@code DELETE} thay vì {@code CompletedEventPublications}: API đó
 * không nói rõ xoá ở bảng nào khi bật archive, còn câu SQL thì đọc là biết.
 */
@Component
class EventArchiveCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(EventArchiveCleanupJob.class);

    private final JdbcClient jdbc;
    private final Clock clock;
    private final Duration retention;

    EventArchiveCleanupJob(
            JdbcClient jdbc,
            Clock clock,
            @Value("${shop.messaging.jobs.archive-cleanup.retention}") Duration retention) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.retention = retention;
    }

    @Scheduled(cron = "${shop.messaging.jobs.archive-cleanup.cron}", zone = "${shop.scheduling.zone}")
    @SchedulerLock(name = "EventArchiveCleanupJob", lockAtMostFor = "30m")
    void run() {
        int deleted = jdbc.sql("DELETE FROM common.event_publication_archive WHERE completion_date < :cutoff")
                .param("cutoff", OffsetDateTime.ofInstant(clock.instant().minus(retention), ZoneOffset.UTC))
                .update();
        log.info("Đã xoá {} sự kiện lưu trữ cũ hơn {}", deleted, retention);
    }
}
