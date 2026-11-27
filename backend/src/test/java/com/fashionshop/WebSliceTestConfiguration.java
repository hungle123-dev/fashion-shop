package com.fashionshop;

import com.fashionshop.common.id.UuidV7IdGenerator;
import com.fashionshop.common.security.SecurityConfig;
import com.fashionshop.common.web.ProblemDetailsHandler;
import com.fashionshop.common.web.RequestIdFilter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Hạ tầng web mà {@code @WebMvcTest} không tự nạp (SRS 12 mục 12): {@code SecurityConfig} là {@code @Configuration}
 * thường, {@code UuidV7IdGenerator} là {@code @Component} thường. Handler lỗi và filter được slice quét sẵn; import lại
 * không sinh bean trùng (Spring bỏ bản import khi class đã được quét) nhưng ghi rõ test web dựa vào chúng.
 */
@TestConfiguration(proxyBeanMethods = false)
@Import({SecurityConfig.class, ProblemDetailsHandler.class, RequestIdFilter.class, UuidV7IdGenerator.class})
public class WebSliceTestConfiguration {

    public static final Instant NOW = Instant.parse("2026-11-27T08:00:00Z");

    @Bean
    Clock clock() {
        return Clock.fixed(NOW, ZoneOffset.UTC);
    }
}
