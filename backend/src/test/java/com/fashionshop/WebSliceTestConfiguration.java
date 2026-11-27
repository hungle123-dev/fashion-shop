package com.fashionshop;

import com.fashionshop.shared.IdGenerator;
import java.time.Clock;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Bean hạ tầng mà @WebMvcTest không tự nạp: lát cắt web có nạp RequestIdFilter (là một Filter) nhưng không nạp
 * TimeConfig (là @Configuration), nên thiếu IdGenerator. Mọi test controller dùng chung.
 */
@TestConfiguration(proxyBeanMethods = false)
public class WebSliceTestConfiguration {

    @Bean
    IdGenerator idGenerator() {
        return new IdGenerator(Clock.systemUTC());
    }
}
