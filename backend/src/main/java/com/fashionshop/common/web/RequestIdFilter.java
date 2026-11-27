package com.fashionshop.common.web;

import com.fashionshop.common.domain.id.IdGenerator;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Gắn requestId cho mỗi request (SRS-GEN-03): header {@code X-Request-Id} của response, log (MDC) và body lỗi. Lấy từ
 * header của request nếu hợp lệ, không thì sinh mới.
 *
 * <p>Chạy đầu tiên, trước Spring Security, để cả lỗi 401/403 cũng có requestId. Ngoài MDC còn ghi vào request
 * attribute: MDC gắn với luồng và bị xoá khi filter kết thúc, còn attribute đi theo request tới mọi chỗ cần đọc.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class RequestIdFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Request-Id";
    public static final String MDC_KEY = "requestId";
    static final String ATTRIBUTE = RequestIdFilter.class.getName() + ".requestId";

    // Giá trị từ client đi thẳng vào log: chỉ nhận ký tự an toàn, độ dài giới hạn (chống giả dòng log, chuỗi khổng lồ)
    private static final Pattern ACCEPTED = Pattern.compile("[A-Za-z0-9-]{8,64}");

    private final IdGenerator ids;

    public RequestIdFilter(IdGenerator ids) {
        this.ids = ids;
    }

    /** requestId của request đang xử lý, null nếu request chưa đi qua filter (ví dụ test không nạp filter). */
    public static @Nullable String currentRequestId(HttpServletRequest request) {
        return request.getAttribute(ATTRIBUTE) instanceof String requestId ? requestId : null;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String requestId = resolveRequestId(request.getHeader(HEADER));
        request.setAttribute(ATTRIBUTE, requestId);
        response.setHeader(HEADER, requestId);
        MDC.put(MDC_KEY, requestId);
        try {
            chain.doFilter(request, response);
        } finally {
            MDC.remove(MDC_KEY);
        }
    }

    private String resolveRequestId(@Nullable String fromClient) {
        if (fromClient != null && ACCEPTED.matcher(fromClient).matches()) {
            return fromClient;
        }
        return ids.next().toString();
    }
}
