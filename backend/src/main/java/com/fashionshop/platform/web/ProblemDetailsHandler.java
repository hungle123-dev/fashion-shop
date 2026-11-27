package com.fashionshop.platform.web;

import com.fashionshop.shared.DomainException;
import com.fashionshop.shared.ErrorCode;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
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
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Đổi mọi lỗi sang RFC 9457 Problem Details theo SRS 01 mục 3 (SRS-CODE-29).
 *
 * <p>Kế thừa {@link ResponseEntityExceptionHandler} để lỗi của Spring MVC (sai phương thức, sai định dạng tham số,
 * thiếu tham số, sai Content-Type...) giữ đúng mã 4xx; ở đây chỉ đổi body sang định dạng của dự án. Handler cho
 * {@code Exception} là lưới cuối cho lỗi thật sự bất ngờ.
 */
@RestControllerAdvice
class ProblemDetailsHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ProblemDetailsHandler.class);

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
        return ResponseEntity.status(ex.code().httpStatus()).body(body);
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    ResponseEntity<ProblemDetail> conflict(OptimisticLockingFailureException ex) {
        return ResponseEntity.status(ErrorCode.PRECONDITION_FAILED.httpStatus())
                .body(problem(ErrorCode.PRECONDITION_FAILED, "Vui lòng tải lại dữ liệu mới nhất."));
    }

    /**
     * Lỗi bảo mật (ví dụ {@code @PreAuthorize} từ chối) ném lại để Spring Security xử lý: chưa đăng nhập thì 401, đã
     * đăng nhập mà thiếu quyền thì 403. Ném lại đúng exception gốc thì Spring coi như advice không xử lý.
     */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    void security(Exception ex) throws Exception {
        throw ex;
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ProblemDetail> unexpected(Exception ex) {
        log.error("Lỗi không lường trước", ex);
        // SRS 01 mục 3: lỗi 500 không trả chi tiết nội bộ
        return ResponseEntity.status(ErrorCode.INTERNAL_ERROR.httpStatus())
                .body(problem(ErrorCode.INTERNAL_ERROR, ErrorCode.INTERNAL_ERROR.title()));
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ProblemDetail body = problem(ErrorCode.VALIDATION_FAILED, "Một số trường chưa hợp lệ.");
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> Map.of(
                        "field", e.getField(),
                        "code", ErrorCode.VALIDATION_FAILED.name(),
                        "message", String.valueOf(e.getDefaultMessage())))
                .toList();
        body.setProperty("errors", errors);
        return ResponseEntity.status(status).headers(headers).body(body);
    }

    /** Điểm chung mọi lỗi Spring MVC đi qua: giữ mã HTTP và header (ví dụ {@code Allow}), thay body. */
    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception ex, @Nullable Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ErrorCode code = codeFor(status);
        ProblemDetail problem = problem(code, detailFor(ex, code));
        problem.setStatus(status.value());
        return ResponseEntity.status(status).headers(headers).body(problem);
    }

    static ProblemDetail problem(ErrorCode code, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(code.httpStatus()), detail);
        body.setType(ProblemSupport.type(code));
        body.setTitle(code.title());
        body.setProperty("code", code.name());
        String requestId = ProblemSupport.currentRequestId();
        if (requestId != null) {
            body.setProperty(ProblemSupport.REQUEST_ID, requestId);
        }
        return body;
    }

    private static ErrorCode codeFor(HttpStatusCode status) {
        return switch (status.value()) {
            case 400 -> ErrorCode.VALIDATION_FAILED;
            case 404 -> ErrorCode.NOT_FOUND;
            case 405 -> ErrorCode.METHOD_NOT_ALLOWED;
            case 406 -> ErrorCode.NOT_ACCEPTABLE;
            case 413 -> ErrorCode.PAYLOAD_TOO_LARGE;
            case 415 -> ErrorCode.UNSUPPORTED_MEDIA_TYPE;
            default -> status.is4xxClientError() ? ErrorCode.VALIDATION_FAILED : ErrorCode.INTERNAL_ERROR;
        };
    }

    private static String detailFor(Exception ex, ErrorCode code) {
        return switch (ex) {
            case HttpMessageNotReadableException _ -> "Nội dung yêu cầu không đọc được.";
            case MethodArgumentTypeMismatchException e -> "Tham số " + e.getName() + " không đúng định dạng.";
            case TypeMismatchException _ -> "Tham số không đúng định dạng.";
            case MissingServletRequestParameterException e -> "Thiếu tham số " + e.getParameterName() + ".";
            case NoResourceFoundException _ -> "Không tìm thấy đường dẫn.";
            default -> code.title() + ".";
        };
    }
}
