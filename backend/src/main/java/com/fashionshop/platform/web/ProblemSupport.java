package com.fashionshop.platform.web;

import com.fashionshop.shared.ErrorCode;
import java.net.URI;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;

/**
 * Phần dùng chung của mọi body lỗi RFC 9457 (SRS 01 mục 3): đường dẫn {@code type} và {@code requestId}. Cả
 * {@link ProblemDetailsHandler} lẫn lỗi bảo mật (sinh trước khi tới controller) đều lấy từ đây để không lệch nhau.
 */
public final class ProblemSupport {

    /** Khoá MDC và tên thuộc tính {@code requestId} trong body lỗi. */
    public static final String REQUEST_ID = "requestId";

    private static final String TYPE_BASE = "https://fashionshop.local/errors/";

    private ProblemSupport() {}

    public static URI type(ErrorCode code) {
        return URI.create(TYPE_BASE + code.name().toLowerCase(Locale.ROOT).replace('_', '-'));
    }

    public static @Nullable String currentRequestId() {
        return MDC.get(REQUEST_ID);
    }
}
