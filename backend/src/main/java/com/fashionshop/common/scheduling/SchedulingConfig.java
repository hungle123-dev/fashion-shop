package com.fashionshop.common.scheduling;

import javax.sql.DataSource;
import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Bật {@code @Scheduled} cho mọi module và khoá ShedLock (SRS-GEN-19).
 *
 * <p>Tác vụ dọn dẹp, gửi lại sự kiện gắn {@code @SchedulerLock(name = ...)}: khi chạy nhiều bản backend, chỉ bản ghi
 * được dòng khoá trong {@code common.shedlock} chạy lượt đó. {@code usingDbTime}: so thời hạn khoá bằng giờ của
 * PostgreSQL, không phụ thuộc đồng hồ từng máy chạy backend.
 *
 * <p>{@code defaultLockAtMostFor}: bản đang giữ khoá chết giữa chừng thì sau thời hạn này bản khác mới chạy được. Mỗi
 * tác vụ tự đặt giá trị riêng khi cần.
 */
@Configuration(proxyBeanMethods = false)
@EnableScheduling
@EnableSchedulerLock(defaultLockAtMostFor = "10m")
class SchedulingConfig {

    @Bean
    LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(JdbcTemplateLockProvider.Configuration.builder()
                .withJdbcTemplate(new JdbcTemplate(dataSource))
                .withTableName("common.shedlock")
                .usingDbTime()
                .build());
    }
}
