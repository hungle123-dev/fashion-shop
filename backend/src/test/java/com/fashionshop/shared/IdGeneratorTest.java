package com.fashionshop.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class IdGeneratorTest {

    @Test
    void sinh_uuid_phien_ban_7_co_thu_tu_theo_thoi_gian() {
        IdGenerator earlier = new IdGenerator(Clock.fixed(Instant.parse("2026-11-27T00:00:00Z"), ZoneOffset.UTC));
        IdGenerator later = new IdGenerator(Clock.fixed(Instant.parse("2026-11-27T00:00:01Z"), ZoneOffset.UTC));

        UUID a = earlier.next();
        UUID b = later.next();

        assertThat(a.version()).isEqualTo(7);
        assertThat(a.variant()).isEqualTo(2);
        assertThat(a.toString()).isLessThan(b.toString());
    }
}
