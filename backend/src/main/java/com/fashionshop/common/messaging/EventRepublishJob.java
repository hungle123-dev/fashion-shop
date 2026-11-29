package com.fashionshop.common.messaging;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.modulith.events.AbandonedEventPublications;
import org.springframework.modulith.events.EventPublication;
import org.springframework.modulith.events.FailedEventPublications;
import org.springframework.modulith.events.ResubmissionOptions;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * JOB-04 (SRS-GEN-18): gửi lại sự kiện mà listener đã chạy lỗi.
 *
 * <p>Spring Modulith ghi mỗi cặp (sự kiện, listener giao dịch) một dòng {@code common.event_publication}. Listener ném
 * lỗi, hoặc kẹt quá {@code staleness.*}, thì dòng chuyển {@code FAILED}; Modulith <b>không</b> tự chạy lại, chỉ tác vụ
 * này chạy lại. {@code minAge} 2 phút: chừa thời gian cho lỗi tạm thời (database khởi động lại) qua đi, và không đụng
 * sự kiện vừa lỗi xong.
 *
 * <p>Lỗi quá {@code resubmission.abandon-after-attempts} lần thì Modulith chuyển {@code ABANDONED} và thôi gửi. Tác vụ
 * báo mỗi sự kiện bị bỏ đúng một lần (mỗi bản backend): log {@code ERROR} và tăng {@code events_stuck_total} để người
 * vận hành xử lý tay. Khởi động lại thì báo lại các sự kiện còn nằm đó, như một lời nhắc.
 */
@Component
class EventRepublishJob {

    private static final Logger log = LoggerFactory.getLogger(EventRepublishJob.class);

    private final FailedEventPublications failed;
    private final AbandonedEventPublications abandoned;
    private final Duration minAge;
    private final Counter stuck;
    private final Set<UUID> reported = ConcurrentHashMap.newKeySet();

    EventRepublishJob(
            FailedEventPublications failed,
            AbandonedEventPublications abandoned,
            MeterRegistry meters,
            @Value("${shop.messaging.jobs.republish.min-age}") Duration minAge) {
        this.failed = failed;
        this.abandoned = abandoned;
        this.minAge = minAge;
        this.stuck = Counter.builder("events.stuck")
                .description("Sự kiện bị bỏ sau khi gửi lại quá số lần cho phép (SRS-GEN-18)")
                .register(meters);
    }

    @Scheduled(
            fixedDelayString = "${shop.messaging.jobs.republish.delay}",
            initialDelayString = "${shop.messaging.jobs.republish.delay}")
    @SchedulerLock(name = "EventRepublishJob", lockAtMostFor = "5m")
    void run() {
        failed.resubmit(ResubmissionOptions.defaults().withMinAge(minAge));
        reportAbandoned();
    }

    private void reportAbandoned() {
        for (EventPublication publication : abandoned.findAll()) {
            if (reported.add(publication.getIdentifier())) {
                stuck.increment();
                log.error(
                        "Sự kiện bị bỏ sau {} lần chạy lỗi, cần xử lý tay: publication={}, event={}",
                        publication.getCompletionAttempts(),
                        publication.getIdentifier(),
                        publication.getEvent().getClass().getName());
            }
        }
    }
}
