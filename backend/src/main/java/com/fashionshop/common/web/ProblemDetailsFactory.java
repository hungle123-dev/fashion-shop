package com.fashionshop.common.web;

import com.fashionshop.common.domain.error.ErrorCode;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;

/**
 * Dựng body lỗi RFC 9457 theo SRS-GEN mục 3. {@link ProblemDetailsHandler} và handler 401/403 của
 * {@code common.security} (chạy trước khi request tới controller) cùng dùng, để hai nơi không lệch nhau.
 */
public final class ProblemDetailsFactory {

    static final String TYPE_BASE = "https://fashionshop.local/errors/";

    private ProblemDetailsFactory() {}

    /** {@code SLUG_TAKEN} thành {@code https://fashionshop.local/errors/slug-taken}. */
    public static URI type(ErrorCode code) {
        return URI.create(TYPE_BASE + code.name().toLowerCase(Locale.ROOT).replace('_', '-'));
    }

    public static ProblemDetail create(
            ErrorCode code, HttpStatusCode status, @Nullable String detail, @Nullable String requestId) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setType(type(code));
        problem.setTitle(code.title());
        problem.setDetail(detail);
        problem.setProperty("code", code.name());
        if (requestId != null) {
            problem.setProperty("requestId", requestId);
        }
        return problem;
    }

    /**
     * Dạng phẳng để ghi thẳng bằng {@code JsonMapper} ở chỗ không có message converter của Spring MVC (handler
     * 401/403). {@code ProblemDetail} ghi trực tiếp sẽ lồng {@code code}, {@code requestId} vào trường
     * {@code properties} thay vì để ở cấp gốc.
     */
    public static Map<String, Object> toMap(ProblemDetail problem) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", problem.getType().toString());
        if (problem.getTitle() != null) {
            body.put("title", problem.getTitle());
        }
        body.put("status", problem.getStatus());
        if (problem.getDetail() != null) {
            body.put("detail", problem.getDetail());
        }
        if (problem.getProperties() != null) {
            body.putAll(problem.getProperties());
        }
        return body;
    }
}
