package com.fashionshop.platform.time;

import com.fashionshop.shared.IdGenerator;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Domain không gọi Instant.now() hay UUID.randomUUID(); lấy từ hai bean này (SRS-CODE-10, SRS-CODE-32). */
@Configuration(proxyBeanMethods = false)
class TimeConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    IdGenerator idGenerator(Clock clock) {
        return new IdGenerator(clock);
    }
}
