package com.fashionshop.shared;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lỗi nghiệp vụ duy nhất, phân biệt bằng {@link ErrorCode} (SRS-CODE-29). */
public class DomainException extends RuntimeException {

    private final ErrorCode code;
    private final Map<String, Object> extensions = new LinkedHashMap<>();
    private final List<FieldError> fieldErrors = new ArrayList<>();

    public DomainException(ErrorCode code, String detail) {
        super(detail);
        this.code = code;
    }

    public DomainException withExtension(String name, Object value) {
        extensions.put(name, value);
        return this;
    }

    public DomainException withFieldError(String field, ErrorCode fieldCode) {
        fieldErrors.add(new FieldError(field, fieldCode));
        return this;
    }

    public ErrorCode code() {
        return code;
    }

    public Map<String, Object> extensions() {
        return Map.copyOf(extensions);
    }

    public List<FieldError> fieldErrors() {
        return List.copyOf(fieldErrors);
    }

    public record FieldError(String field, ErrorCode code) {}
}
