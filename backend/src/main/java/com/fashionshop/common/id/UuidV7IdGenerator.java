package com.fashionshop.common.id;

import com.fashionshop.common.domain.id.IdGenerator;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * UUID phiên bản 7 (RFC 9562 mục 5.7): 48 bit đầu là thời điểm tính bằng mili giây, còn lại ngẫu nhiên. Id sinh sau có
 * giá trị lớn hơn nên B-tree của khoá chính chỉ chèn vào cuối, không tách trang như UUIDv4. Tự viết vì chỉ vài dòng,
 * không đáng thêm thư viện.
 */
@Component
public class UuidV7IdGenerator implements IdGenerator {

    private static final long VERSION_7 = 0x7000L;
    private static final long VARIANT_RFC = 0x8000_0000_0000_0000L;

    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public UuidV7IdGenerator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public UUID next() {
        long unixMillis = clock.millis();
        long randomA = random.nextLong() & 0x0FFFL; // 12 bit
        long randomB = random.nextLong() & 0x3FFF_FFFF_FFFF_FFFFL; // 62 bit
        long mostSignificant = (unixMillis << 16) | VERSION_7 | randomA;
        long leastSignificant = VARIANT_RFC | randomB;
        return new UUID(mostSignificant, leastSignificant);
    }
}
