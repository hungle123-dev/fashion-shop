package com.fashionshop.shared;

import java.security.SecureRandom;
import java.time.Clock;
import java.util.UUID;

/** Sinh UUID v7 (RFC 9562): 48 bit thời gian mili giây, còn lại ngẫu nhiên. Có thứ tự theo thời gian, tốt cho chỉ mục. */
public final class IdGenerator {

    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public IdGenerator(Clock clock) {
        this.clock = clock;
    }

    public UUID next() {
        long millis = clock.millis();
        long randA = random.nextLong() & 0x0FFFL;
        long msb = (millis << 16) | 0x7000L | randA;
        long lsb = (random.nextLong() & 0x3FFFFFFFFFFFFFFFL) | 0x8000000000000000L;
        return new UUID(msb, lsb);
    }
}
