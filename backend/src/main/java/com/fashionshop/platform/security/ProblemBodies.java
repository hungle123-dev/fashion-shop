package com.fashionshop.platform.security;

import com.fashionshop.platform.web.ProblemSupport;
import com.fashionshop.shared.ErrorCode;
import java.util.LinkedHashMap;
import java.util.Map;

/** Body Problem Details cho lỗi bảo mật: sinh trước khi request tới controller nên không qua ProblemDetailsHandler. */
final class ProblemBodies {

    private ProblemBodies() {}

    static Map<String, Object> of(ErrorCode code, String detail) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", ProblemSupport.type(code).toString());
        body.put("title", code.title());
        body.put("status", code.httpStatus());
        body.put("code", code.name());
        body.put("detail", detail);
        String requestId = ProblemSupport.currentRequestId();
        if (requestId != null) {
            body.put(ProblemSupport.REQUEST_ID, requestId);
        }
        return body;
    }
}
