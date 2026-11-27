package com.fashionshop.common.web.restapi;

import java.time.Clock;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Điểm kiểm tra của walking skeleton: chứng minh request đi được Nginx → backend → PostgreSQL. Không phải API nghiệp
 * vụ; healthcheck của container dùng {@code /actuator/health}.
 *
 * <p>Không trả phiên bản database hay số migration (SRS-GEN-04): lộ phiên bản giúp kẻ tấn công chọn lỗ hổng để thử.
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
        // Database không trả lời thì câu này ném lỗi và ProblemDetailsHandler trả 500, nên "UP" nghĩa là đã đọc được DB
        jdbc.sql("SELECT 1").query(Integer.class).single();
        return new StatusResponse("UP", clock.instant());
    }
}
