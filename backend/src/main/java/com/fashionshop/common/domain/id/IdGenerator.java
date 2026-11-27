package com.fashionshop.common.domain.id;

import java.util.UUID;

/**
 * Sinh id cho aggregate và sự kiện. Domain nhận id từ ngoài thay vì gọi {@code UUID.randomUUID()}, để test cố định
 * được và để id có thứ tự theo thời gian (UUIDv7, SRS-CODE-32).
 */
public interface IdGenerator {

    UUID next();
}
