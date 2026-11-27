package com.fashionshop.common.id;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class UuidV7IdGeneratorTest {

    private static final Instant NOW = Instant.parse("2026-11-27T08:00:00Z");

    @Test
    void sinh_uuid_phien_ban_7_bien_the_rfc() {
        UUID id = generatorAt(NOW).next();

        assertThat(id.version()).isEqualTo(7);
        assertThat(id.variant()).isEqualTo(2);
    }

    @Test
    void bon_muoi_tam_bit_dau_la_thoi_diem_mili_giay() {
        UUID id = generatorAt(NOW).next();

        assertThat(id.getMostSignificantBits() >>> 16).isEqualTo(NOW.toEpochMilli());
    }

    @Test
    void id_sinh_sau_lon_hon_id_sinh_truoc() {
        UUID earlier = generatorAt(NOW).next();
        UUID later = generatorAt(NOW.plusMillis(1)).next();

        assertThat(earlier.toString()).isLessThan(later.toString());
    }

    @Test
    void cung_mot_mili_giay_van_khong_trung() {
        UuidV7IdGenerator generator = generatorAt(NOW);
        Set<UUID> ids = new HashSet<>();

        for (int i = 0; i < 10_000; i++) {
            ids.add(generator.next());
        }

        assertThat(ids).hasSize(10_000);
    }

    private static UuidV7IdGenerator generatorAt(Instant instant) {
        return new UuidV7IdGenerator(Clock.fixed(instant, ZoneOffset.UTC));
    }
}
