package com.fashionshop.common.time;

import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Mọi nơi lấy giờ qua bean này, không gọi {@code Instant.now()}: test thay bằng {@code Clock.fixed} (SRS-CODE-10). */
@Configuration(proxyBeanMethods = false)
class TimeConfig {

    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }
}
