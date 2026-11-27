package com.fashionshop.common.web;

import com.fashionshop.common.domain.error.DomainException;
import com.fashionshop.common.domain.error.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Handler lỗi duy nhất của ứng dụng: đổi mọi lỗi sang RFC 9457 theo SRS-GEN mục 3 (SRS-CODE-29). Mã lỗi đã nằm trong
 * {@link DomainException}, nên không module nào cần handler riêng.
 *
 * <p>Kế thừa {@link ResponseEntityExceptionHandler} để lỗi của Spring MVC (sai phương thức, sai Content-Type, thiếu
 * tham số...) giữ đúng mã 4xx và header (ví dụ {@code Allow}); ở đây chỉ thay body. Handler {@code Exception} là
 * lưới cuối cho lỗi thật sự bất ngờ.
 */
@RestControllerAdvice
public class ProblemDetailsHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ProblemDetailsHandler.class);

    @ExceptionHandler(DomainException.class)
    ResponseEntity<ProblemDetail> domain(DomainException ex, HttpServletRequest request) {
        ErrorCode code = ex.code();
        ProblemDetail problem = problem(code, HttpStatus.valueOf(code.httpStatus()), ex.detail(), request);
        ex.extensions().forEach(problem::setProperty);
        if (!ex.fieldErrors().isEmpty()) {
            problem.setProperty(
                    "errors",
                    ex.fieldErrors().stream()
                            .map(error -> fieldError(error.field(), error.code()))
                            .toList());
        }
        return ResponseEntity.status(code.httpStatus()).body(problem);
    }

    /** Hai người sửa cùng lúc: phiên bản trong {@code If-Match} đã cũ (US-30 #5). */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ProblemDetail> optimisticLock(OptimisticLockingFailureException ex, HttpServletRequest request) {
        ErrorCode code = ErrorCode.PRECONDITION_FAILED;
        return ResponseEntity.status(code.httpStatus())
                .body(problem(
                        code,
                        HttpStatus.valueOf(code.httpStatus()),
                        "Dữ liệu đã thay đổi, vui lòng tải lại.",
                        request));
    }

    /**
     * Lỗi bảo mật (ví dụ {@code @PreAuthorize} từ chối) ném lại cho Spring Security: chưa đăng nhập thì 401, thiếu quyền
     * thì 403. Nếu để handler {@code Exception} bắt, mọi lỗi quyền sẽ thành 500.
     */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    void security(Exception ex) throws Exception {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> unexpected(Exception ex, HttpServletRequest request) {
        String requestId = RequestIdFilter.currentRequestId(request);
        log.error("Lỗi không lường trước, requestId={}", requestId, ex);
        // SRS-GEN mục 3: lỗi 500 không trả chi tiết nội bộ, chỉ mã và requestId để tra log
        ErrorCode code = ErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(code.httpStatus())
                .body(ProblemDetailsFactory.create(code, HttpStatus.valueOf(code.httpStatus()), null, requestId));
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail problem =
                problem(ErrorCode.VALIDATION_FAILED, status, "Một số trường chưa hợp lệ.", servletRequest(request));
        List<Map<String, Object>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> {
                    Map<String, Object> item = fieldError(error.getField(), ErrorCode.VALIDATION_FAILED);
                    if (error.getDefaultMessage() != null) {
                        item.put("message", error.getDefaultMessage());
                    }
                    return item;
                })
                .toList();
        problem.setProperty("errors", errors);
        return ResponseEntity.status(status).headers(headers).body(problem);
    }

    /** Điểm chung mọi lỗi Spring MVC đi qua: giữ mã HTTP và header, thay body. */
    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErrorCode code = codeFor(status);
        ProblemDetail problem = problem(code, status, detailFor(ex, code), servletRequest(request));
        String field = fieldOf(ex);
        if (field != null) {
            problem.setProperty("errors", List.of(fieldError(field, code)));
        }
        return ResponseEntity.status(status).headers(headers).body(problem);
    }

    private static ProblemDetail problem(
            ErrorCode code, HttpStatusCode status, @Nullable String detail, @Nullable HttpServletRequest request) {
        String requestId = request == null ? null : RequestIdFilter.currentRequestId(request);
        return ProblemDetailsFactory.create(code, status, detail, requestId);
    }

    private static Map<String, Object> fieldError(String field, ErrorCode code) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("field", field);
        item.put("code", code.name());
        return item;
    }

    private static @Nullable HttpServletRequest servletRequest(WebRequest request) {
        return request instanceof NativeWebRequest nativeRequest
                ? nativeRequest.getNativeRequest(HttpServletRequest.class)
                : null;
    }

    private static ErrorCode codeFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 404 -> ErrorCode.NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 406 -> ErrorCode.NOT_ACCEPTABLE;
            case 413 -> ErrorCode.PAYLOAD_TOO_LARGE;
            case 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            default -> status.is4xxClientError() ? ErrorCode.VALIDATION_FAILED : ErrorCode.INTERNAL_ERROR;
        };
    }

    /** Tham số gây lỗi, để frontend biết trường nào sai ({@code errors[].field}). */
    private static @Nullable String fieldOf(Exception ex) {
        return switch (ex) {
            case MethodArgumentTypeMismatchException e -> e.getName();
            case MissingServletRequestParameterException e -> e.getParameterName();
            default -> null;
        };
    }

    private static @Nullable String detailFor(Exception ex, ErrorCode code) {
        return switch (ex) {
            case HttpMessageNotReadableException _ -> "Nội dung yêu cầu không đọc được.";
            case MethodArgumentTypeMismatchException e -> "Tham số " + e.getName() + " không đúng định dạng.";
            case MissingServletRequestParameterException e -> "Thiếu tham số " + e.getParameterName() + ".";
            case NoResourceFoundException _, NoHandlerFoundException _ -> "Không tìm thấy đường dẫn.";
            // 5xx của Spring MVC (ví dụ hết thời gian xử lý bất đồng bộ): không lộ chi tiết, như lỗi 500
            default -> code == ErrorCode.INTERNAL_ERROR ? null : code.title() + ".";
        };
    }
}
