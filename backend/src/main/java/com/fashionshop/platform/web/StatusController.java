package com.fashionshop.platform.web;

import java.time.Clock;
import java.time.Instant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Điểm kiểm tra của walking skeleton: chứng minh request đi được Nginx → Next.js → backend → PostgreSQL.
 * Không phải API nghiệp vụ; healthcheck của container dùng /actuator/health (không mở ra ngoài qua Nginx).
 *
 * <p>API công khai: không trả phiên bản database hay số migration (SRS-GEN-04), vì lộ phiên bản giúp kẻ tấn công
 * chọn lỗ hổng để thử.
 */
@RestController
class StatusController {

    private final JdbcClient jdbc;
    private final Clock clock;

    StatusController(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @GetMapping("/api/v1/status")
    StatusResponse status() {
        // Database không trả lời thì câu này ném lỗi và endpoint trả 500, nên "UP" nghĩa là đã đọc được database
        jdbc.sql("SELECT 1").query(Integer.class).single();
        return new StatusResponse("UP", clock.instant());
    }

    record StatusResponse(String status, Instant time) {}
}
