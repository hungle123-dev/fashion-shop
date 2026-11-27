package com.fashionshop.common.domain.error;

/**
 * Danh mục mã lỗi, khớp đúng SRS-GEN mục 3.1. Một bảng mã ↔ HTTP giữ chung một chỗ để không lệch; thêm mã mới phải
 * thêm vào SRS trước (SRS-CODE-29).
 */
public enum ErrorCode {
    VALIDATION_FAILED(400, "Dữ liệu không hợp lệ"),
    IDEMPOTENCY_KEY_MISSING(400, "Thiếu Idempotency-Key"),
    TERMS_NOT_ACCEPTED(400, "Chưa đồng ý điều khoản"),
    WEAK_PASSWORD(400, "Mật khẩu chưa đủ mạnh"),
    TOKEN_INVALID(400, "Liên kết không hợp lệ hoặc đã hết hạn"),
    UNAUTHENTICATED(401, "Chưa đăng nhập"),
    INVALID_CREDENTIALS(401, "Sai email hoặc mật khẩu"),
    TOTP_REQUIRED(401, "Cần mã xác thực hai lớp"),
    TOTP_INVALID(401, "Mã xác thực hai lớp không đúng"),
    CSRF_INVALID(403, "Phiên làm việc không hợp lệ, vui lòng tải lại trang"),
    FORBIDDEN(403, "Không có quyền"),
    NOT_FOUND(404, "Không tìm thấy"),
    METHOD_NOT_ALLOWED(405, "Phương thức không được hỗ trợ"),
    NOT_ACCEPTABLE(406, "Không trả được định dạng được yêu cầu"),
    PAYLOAD_TOO_LARGE(413, "Dữ liệu gửi lên quá lớn"),
    UNSUPPORTED_MEDIA_TYPE(415, "Định dạng dữ liệu không được hỗ trợ"),
    INVALID_STATE_TRANSITION(409, "Thao tác không còn áp dụng được"),
    INSUFFICIENT_STOCK(409, "Không đủ hàng"),
    PRICE_CHANGED(409, "Giá đã thay đổi"),
    PRODUCT_NOT_PURCHASABLE(409, "Sản phẩm không còn bán"),
    CART_LIMIT_QTY(409, "Vượt số lượng tối đa"),
    CART_LIMIT_LINES(409, "Giỏ hàng đã đủ số dòng tối đa"),
    CART_QTY_EXCEEDS_AVAILABLE(409, "Số lượng vượt quá hàng còn lại"),
    COD_LIMIT_EXCEEDED(409, "Đơn vượt hạn mức COD"),
    ORDER_NOT_PAYABLE(409, "Đơn không còn thanh toán được"),
    SLUG_TAKEN(409, "Slug đã được dùng"),
    CATEGORY_CYCLE(409, "Danh mục không thể là con của chính nó"),
    CATEGORY_NOT_EMPTY(409, "Danh mục còn sản phẩm hoặc danh mục con"),
    SIZE_CHART_IN_USE(409, "Bảng size đang được dùng"),
    PRODUCT_MISSING_IMAGE(409, "Sản phẩm chưa có ảnh"),
    STOCK_BELOW_RESERVED(409, "Tồn kho nhỏ hơn số đang giữ"),
    ADDRESS_BOOK_FULL(409, "Sổ địa chỉ đã đầy"),
    LAST_ADMIN(409, "Không thể bỏ quản trị viên cuối cùng"),
    PRECONDITION_FAILED(412, "Dữ liệu đã bị người khác thay đổi"),
    IDEMPOTENCY_KEY_REUSED(422, "Idempotency-Key đã dùng cho yêu cầu khác"),
    ACCOUNT_LOCKED(423, "Tài khoản đang tạm khoá"),
    PRECONDITION_REQUIRED(428, "Thiếu If-Match"),
    RATE_LIMITED(429, "Thao tác quá nhanh, vui lòng thử lại sau"),
    INTERNAL_ERROR(500, "Lỗi hệ thống"),
    PAYMENT_GATEWAY_UNAVAILABLE(503, "Cổng thanh toán tạm thời không khả dụng");

    private final int httpStatus;
    private final String title;

    ErrorCode(int httpStatus, String title) {
        this.httpStatus = httpStatus;
        this.title = title;
    }

    public int httpStatus() {
        return httpStatus;
    }

    public String title() {
        return title;
    }
}
