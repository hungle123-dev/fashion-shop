# 09. Notification: email

User story: US-21, US-24, US-26, US-44 #1, US-51 · BRD mục 8.10 · ADR: [ADR-005](../02-architecture/adr/ADR-005-outbox-chua-dung-broker.md)

## 1. Danh sách email

| ID | Mẫu | Sự kiện | Gửi cho | Nội dung chính |
|---|---|---|---|---|
| N-01 | `ORDER_PLACED` | `OrderPlaced` | Email của đơn | Mã đơn, các dòng, tạm tính, phí ship, tổng, địa chỉ, phương thức thanh toán, thời gian giao dự kiến, link tra cứu (US-21 #1, US-51 #1) |
| N-02 | `ORDER_CANCELLED` | `OrderCancelled` | Email của đơn | Lý do huỷ. Nếu đơn đã trả online: "Tiền sẽ được hoàn về tài khoản thanh toán" |
| N-03 | `ORDER_SHIPPED` | `OrderShipped` | Email của đơn | Hãng vận chuyển, mã vận đơn |
| N-04 | `ORDER_DELIVERED` | `OrderDelivered` | Email của đơn | Cảm ơn, link chính sách đổi trả |
| N-05 | `REFUND_SUCCEEDED` | `RefundSucceeded` | Email của đơn | Số tiền, thời gian tiền về dự kiến (5 – 10 ngày làm việc) |
| N-06 | `VERIFY_EMAIL` | `CustomerRegistered`, `EmailVerificationRequested` | Khách | Link xác thực, hạn 24 giờ |
| N-07 | `EXISTING_ACCOUNT` | `RegistrationAttemptedOnExistingEmail` | Khách | "Email này đã có tài khoản", link đăng nhập và quên mật khẩu (SRS-ADD-01) |
| N-08 | `PASSWORD_RESET` | `PasswordResetRequested` | Khách | Link đặt lại, hạn 30 phút |
| N-09 | `PASSWORD_CHANGED` | `PasswordChanged` | Khách | Thông báo, hướng dẫn nếu không phải họ đổi |
| N-10 | `STAFF_INVITED` | `StaffInvited` | Người được mời | Link nhận lời mời, hạn 72 giờ |
| N-11 | `LATE_PAYMENT_REFUNDING` | `LatePaymentRejected` | Email của đơn | Thanh toán đến sau khi đơn đã huỷ, không khôi phục được, tiền đang được hoàn (SRS-ADD-02) |
| N-12 | `DUPLICATE_PAYMENT_REFUNDING` | `DuplicatePaymentRefunding` | Email của đơn | Đơn đã được thanh toán trước đó, lần trả thêm đang được hoàn (SRS-ADD-02) |

## 2. Gửi

**SRS-NTF-01.** Mỗi mẫu là một người nghe `@ApplicationModuleListener`. Dữ liệu đơn lấy qua `OrderQueryUseCase.findForNotification(orderId)` của ordering lúc gửi (notification khai port riêng, adapter gọi use case này, SRS 12 SRS-CODE-37) (mã đơn, email, tên, dòng, tiền, địa chỉ, hãng, mã vận đơn).

**SRS-NTF-02. Chống gửi trùng** (US-21 #3, BRD 8.10):

```sql
CREATE SCHEMA notification;
CREATE TABLE notification.sent_email (
  event_id    uuid        NOT NULL,
  template    varchar(40) NOT NULL,
  recipient   varchar(254) NOT NULL,
  status      varchar(8)  NOT NULL CHECK (status IN ('SENT','FAILED')),
  provider_id varchar(100),
  error       varchar(500),
  created_at  timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (event_id, template)
);
```

Trước khi gửi, kiểm tra `(event_id, template)`. Đã có `SENT` → không gửi. Gửi xong mới ghi `SENT`.

> Vẫn có khe hở nhỏ: gửi thành công nhưng máy chết trước khi ghi `SENT` thì lần sau gửi lại. Hệ thống chấp nhận "ít nhất một lần" ở ranh giới với dịch vụ email. Muốn chặt hơn thì truyền `event_id` làm khoá idempotency cho nhà cung cấp email nếu họ hỗ trợ.

**SRS-NTF-03. Lỗi** (US-21 #2, NFR-REL-03):

| Loại lỗi | Ví dụ | Xử lý |
|---|---|---|
| Tạm thời | Mất kết nối, timeout, SMTP 4xx | Ném lỗi để sự kiện ở trạng thái chưa hoàn tất; JOB-04 gửi lại (SRS-GEN-18) |
| Vĩnh viễn | SMTP 5xx: địa chỉ không tồn tại | Ghi `FAILED`, hoàn tất sự kiện, ghi log `WARN`, tăng metric `emails_failed_total` |

Lỗi email không bao giờ làm hỏng giao dịch nghiệp vụ, vì email chạy sau commit trong giao dịch riêng.

## 3. Mẫu email

**SRS-NTF-04.** Mẫu Thymeleaf trong `backend/src/main/resources/templates/email/`, mỗi mẫu có bản HTML và bản chữ thuần. Tiếng Việt, tiền dạng `1.250.000₫`, giờ Việt Nam (NFR-LOC-01). Không có ảnh theo dõi, không có link theo dõi.

**SRS-NTF-05.** Link trong email ghép từ `STOREFRONT_BASE_URL` / `ADMIN_BASE_URL`. Link chứa token theo dạng `/xac-thuc-email?token=…`; trang đọc token rồi gọi API bằng `POST` (token không nằm trong log truy cập của backend).

**SRS-NTF-06.** Adapter gửi: port `EmailSenderPort` (hiện thực `EmailSenderSmtpAdapter`). Máy cá nhân dùng SMTP tới Mailpit. Bản demo dùng nhà cung cấp chọn sau (OPEN-5 của SAD), chỉ thay adapter.
