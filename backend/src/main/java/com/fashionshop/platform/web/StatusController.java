package com.fashionshop.platform.web;

import java.time.Clock;
import java.time.Instant;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Điểm kiểm tra của walking skeleton: chứng minh request đi được Nginx → Next.js → backend → PostgreSQL.
 * Không phải API nghiệp vụ; healthcheck của container dùng /actuator/health (không mở ra ngoài qua Nginx).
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
        String database = jdbc.sql("SELECT version()").query(String.class).single();
        int migrations = jdbc.sql("SELECT count(*) FROM platform.flyway_schema_history WHERE success")
                .query(Integer.class)
                .single();
        return new StatusResponse("UP", database.split(" on ")[0], migrations, clock.instant());
    }

    record StatusResponse(String status, String database, int migrations, Instant time) {}
}
