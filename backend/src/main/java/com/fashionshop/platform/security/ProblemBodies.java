package com.fashionshop.platform.security;

import com.fashionshop.shared.ErrorCode;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.slf4j.MDC;

/** Body Problem Details cho lỗi bảo mật: sinh trước khi request tới controller nên không qua ProblemDetailsHandler. */
final class ProblemBodies {

    private ProblemBodies() {}

    static Map<String, Object> of(ErrorCode code, String detail) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put(
                "type",
                "https://fashionshop.local/errors/"
                        + code.name().toLowerCase(Locale.ROOT).replace('_', '-'));
        body.put("title", code.title());
        body.put("status", code.httpStatus());
        body.put("code", code.name());
        body.put("detail", detail);
        String requestId = MDC.get("requestId");
        if (requestId != null) {
            body.put("requestId", requestId);
        }
        return body;
    }
}
