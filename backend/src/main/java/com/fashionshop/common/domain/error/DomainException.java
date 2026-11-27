package com.fashionshop.common.domain.error;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Gốc của mọi lỗi nghiệp vụ (SRS-CODE-29). Trừu tượng: mỗi lỗi một class con trong {@code domain.exception} của
 * context, để đọc tên exception là biết lỗi gì (SRS-CODE-38). {@code ProblemDetailsHandler} đổi sang RFC 9457 theo
 * {@link #code()}, nên không module nào cần handler riêng.
 */
public abstract class DomainException extends RuntimeException {

    /** Tên trường đã có trong body lỗi (SRS-GEN mục 3): extension trùng tên sẽ ghi đè, nên chặn từ đầu. */
    private static final Set<String> RESERVED_NAMES =
            Set.of("type", "title", "status", "detail", "instance", "code", "requestId", "errors");

    private final ErrorCode code;
    private final String detail;
    private final Map<String, Object> extensions = new LinkedHashMap<>();
    private final List<FieldError> fieldErrors = new ArrayList<>();

    protected DomainException(ErrorCode code, String detail) {
        super(detail);
        this.code = Objects.requireNonNull(code, "code");
        this.detail = Objects.requireNonNull(detail, "detail");
    }

    public ErrorCode code() {
        return code;
    }

    /** Câu tiếng Việt cho người đọc, vào trường {@code detail} của body lỗi. */
    public String detail() {
        return detail;
    }

    /** Dữ liệu thêm ở cấp gốc body lỗi, ví dụ tổng tiền mới khi {@code PRICE_CHANGED}. */
    public DomainException withExtension(String name, Object value) {
        if (RESERVED_NAMES.contains(name)) {
            throw new IllegalArgumentException("Tên extension trùng trường chuẩn của body lỗi: " + name);
        }
        extensions.put(name, Objects.requireNonNull(value, "value"));
        return this;
    }

    /** Một phần tử của {@code errors[]}: lỗi gắn với một trường của request. */
    public DomainException withFieldError(String field, ErrorCode fieldCode) {
        fieldErrors.add(new FieldError(field, fieldCode));
        return this;
    }

    public Map<String, Object> extensions() {
        return Map.copyOf(extensions);
    }

    public List<FieldError> fieldErrors() {
        return List.copyOf(fieldErrors);
    }

    public record FieldError(String field, ErrorCode code) {}
}
