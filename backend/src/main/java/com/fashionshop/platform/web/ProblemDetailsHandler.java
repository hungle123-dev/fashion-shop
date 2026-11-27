package com.fashionshop.platform.web;

import com.fashionshop.shared.DomainException;
import com.fashionshop.shared.ErrorCode;
import java.net.URI;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Đổi mọi lỗi sang RFC 9457 Problem Details theo SRS 01 mục 3 (SRS-CODE-29). */
@RestControllerAdvice
class ProblemDetailsHandler {

    private static final Logger log = LoggerFactory.getLogger(ProblemDetailsHandler.class);
    private static final String TYPE_BASE = "https://fashionshop.local/errors/";

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ProblemDetail> domain(DomainException ex) {
        ProblemDetail body = problem(ex.code(), String.valueOf(ex.getMessage()));
        ex.extensions().forEach(body::setProperty);
        if (!ex.fieldErrors().isEmpty()) {
            body.setProperty(
                    "errors",
                    ex.fieldErrors().stream()
                            .map(e ->
                                    Map.of("field", e.field(), "code", e.code().name()))
                            .toList());
        }
        return respond(ex.code(), body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ProblemDetail> invalid(MethodArgumentNotValidException ex) {
        ProblemDetail body = problem(ErrorCode.VALIDATION_FAILED, "Một số trường chưa hợp lệ.");
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> Map.of(
                        "field", e.getField(),
                        "code", ErrorCode.VALIDATION_FAILED.name(),
                        "message", String.valueOf(e.getDefaultMessage())))
                .toList();
        body.setProperty("errors", errors);
        return respond(ErrorCode.VALIDATION_FAILED, body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ProblemDetail> unreadable(HttpMessageNotReadableException ex) {
        return respond(
                ErrorCode.VALIDATION_FAILED, problem(ErrorCode.VALIDATION_FAILED, "Nội dung yêu cầu không đọc được."));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ProblemDetail> conflict(OptimisticLockingFailureException ex) {
        return respond(
                ErrorCode.PRECONDITION_FAILED,
                problem(ErrorCode.PRECONDITION_FAILED, "Vui lòng tải lại dữ liệu mới nhất."));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ProblemDetail> notFound(NoResourceFoundException ex) {
        return respond(ErrorCode.NOT_FOUND, problem(ErrorCode.NOT_FOUND, "Không tìm thấy đường dẫn."));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> unexpected(Exception ex) {
        log.error("Lỗi không lường trước", ex);
        ProblemDetail body = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        body.setProperty("code", ErrorCode.INTERNAL_ERROR.name());
        addRequestId(body);
        return respond(ErrorCode.INTERNAL_ERROR, body);
    }

    static ProblemDetail problem(ErrorCode code, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(code.httpStatus()), detail);
        body.setType(URI.create(TYPE_BASE + code.name().toLowerCase(Locale.ROOT).replace('_', '-')));
        body.setTitle(code.title());
        body.setProperty("code", code.name());
        addRequestId(body);
        return body;
    }

    private static void addRequestId(ProblemDetail body) {
        String requestId = MDC.get(RequestIdFilter.MDC_KEY);
        if (requestId != null) {
            body.setProperty("requestId", requestId);
        }
    }

    private static ResponseEntity<ProblemDetail> respond(ErrorCode code, ProblemDetail body) {
        return ResponseEntity.status(code.httpStatus()).body(body);
    }
}
