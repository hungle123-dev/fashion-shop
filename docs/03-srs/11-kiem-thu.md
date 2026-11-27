# 11. Kiểm thử

SAD mục 10.5 nêu chiến lược. File này nói cụ thể cần test gì và test thế nào.

## 1. Tầng test và công cụ

| Tầng | Công cụ | Chạy ở | Môi trường |
|---|---|---|---|
| Domain | JUnit 6 (Jupiter, theo Spring Boot 4), AssertJ | Mỗi commit | Không Spring, không database |
| Module | Spring Modulith `@ApplicationModuleTest`, Testcontainers | Mỗi commit | PostgreSQL, Redis thật trong container |
| API | MockMvc hoặc `RestClient` + Testcontainers, kiểm tra khớp OpenAPI | Mỗi commit | Ứng dụng đầy đủ, `PaymentGatewayFakeAdapter`, SMTP giả |
| Kiến trúc | `ApplicationModules.verify()`, ArchUnit (`archunit-junit6`) | Mỗi commit | |
| Secret, định dạng | gitleaks, Spotless qua git hook lefthook; chạy lại trong CI (HOOK-01, SCAN-01) | Mỗi commit trên máy dev, và CI | |
| Frontend | Vitest, Testing Library | Mỗi commit | |
| E2E | Playwright + axe | Mỗi pull request | Docker Compose đầy đủ, Mailpit, `PaymentGatewayFakeAdapter` |
| Hiệu năng | Lighthouse CI | Mỗi pull request có đổi Storefront | Bản build production |

**SRS-TST-01.** Tên test chứa mã tiêu chí chấp nhận: `US19_AC3_khong_ban_qua_khi_1000_nguoi_mua_10_mon`. Một tiêu chí có thể có nhiều test ở nhiều tầng. CI có bước liệt kê tiêu chí chưa có test nào (đọc mã `US-xx #y` trong user story, so với tên test).

**SRS-TST-02.** Không mock database trong test module và API. Mỗi test tự tạo dữ liệu bằng builder (`aProduct().withVariant(...)`), không phụ thuộc thứ tự chạy.

**SRS-TST-03.** Thời gian trong code lấy qua `java.time.Clock` được inject, để test điều khiển được (hạn thanh toán, token hết hạn, khoá tạm).

## 2. Test kiến trúc

| ID | Quy tắc |
|---|---|
| ARCH-01 | Không có vòng phụ thuộc giữa module, tính theo kiểu kể cả kiểu sự kiện (SRS-DEC-11); module chỉ dùng named interface của module khác (`<context>-driving`, `<context>-dto`, `<context>-event`) và chỉ phụ thuộc module đã khai trong `allowedDependencies` (Spring Modulith `verify()`) |
| ARCH-02 | `domain` chỉ dùng JDK, `org.jspecify..`, `common.domain..` và `domain` của chính context; không dùng `application`, `infrastructure` (luật 1, 6). Không tính `package-info` |
| ARCH-03 | `application` chỉ dùng JDK, `org.jspecify..`, `org.slf4j..`, `common.domain..`, `domain` và `application` của chính context, `org.springframework.stereotype..`, `org.springframework.transaction..`, `org.springframework.security.access.prepost..` (luật 2) |
| ARCH-04 | `common` không phụ thuộc module nghiệp vụ (luật 7, SRS-GEN-02) |
| ARCH-05 | Service hiện thực use case mà `Admin…Controller` dùng: mọi public method có `@PreAuthorize` (SRS-ADM-02). Test đi từ phụ thuộc của controller tới interface use case rồi tới class hiện thực |
| ARCH-06 | Chỉ `ordering` dùng `ReserveStockUseCase`, `ReleaseStockUseCase`, `ShipStockUseCase`, `ReceiveReturnUseCase` của `inventory.stock` (SRS-ORD-20) |
| ARCH-07 | Chỉ `ApplyGatewayResultService` gọi các phương thức của `Payment` đổi trạng thái theo kết quả cổng (SRS-PAY-07) |

ARCH-08 trở đi và phạm vi chung của luật ArchUnit (cách xác định context, tầng; không tính `package-info`) định nghĩa ở [SRS 12 mục 13](12-quy-uoc-code.md#13-kiểm-tra-tự-động), không chép lại ở đây để khỏi lệch.

"Luật" là 7 luật ở [SRS 12 mục 3.1](12-quy-uoc-code.md#31-ai-được-dùng-ai), lấy từ test kiến trúc của dự án tham khảo A1A (SRS-DEC-17). Kiểm tra ngoài ArchUnit (FMT-01, HOOK-01, SCAN-01, BLD-01) cũng ở SRS 12 mục 13.

## 3. Kịch bản bắt buộc

### 3.1. Chống bán quá (US-19 #3, S3, NFR-REL-02)

**SRS-TST-04.**

- Dữ liệu: 1 SKU, `on_hand = 10`.
- 1.000 luồng, mỗi luồng gọi use case đặt 1 món với `Idempotency-Key` riêng, bắt đầu cùng lúc (`CountDownLatch`). Pool kết nối database đủ lớn để có tranh chấp thật (ít nhất 50).
- Kỳ vọng: đúng 10 đơn; 990 lỗi `INSUFFICIENT_STOCK`; `reserved = 10`, `available = 0`; 10 dòng `RESERVE`; không lỗi nào khác (không deadlock, không timeout).
- Biến thể: 2 SKU, mỗi đơn mua cả 2 theo thứ tự ngẫu nhiên → không deadlock (SRS-INV-01 bước 1).
- Biến thể: chạy song song với điều chỉnh tồn kho của admin (US-33 #4) → không mất cập nhật, ràng buộc `CHECK` không bị vi phạm.

### 3.2. Idempotency (US-19 #1, #2)

| # | Kịch bản | Kỳ vọng |
|---|---|---|
| 1 | Gửi 2 request cùng khoá, cùng nội dung, song song | 1 đơn; cả hai nhận cùng `orderNumber` |
| 2 | Gửi lại sau khi request đầu đã xong | Trả đúng response cũ, không giữ thêm hàng |
| 3 | Cùng khoá, nội dung khác | 422 `IDEMPOTENCY_KEY_REUSED` |
| 4 | Request đầu lỗi `PRICE_CHANGED`, gửi lại cùng khoá với `expectedTotal` mới | Tạo đơn thành công |
| 5 | Khoá của người A, người B dùng lại | Không trả đơn của A |

### 3.3. Thanh toán (US-18, US-50, US-51, US-23 #5)

Dùng `PaymentGatewayFakeAdapter` và `Clock` điều khiển được.

| # | Kịch bản | Kỳ vọng |
|---|---|---|
| P-01 | IPN thành công | Payment `SUCCEEDED`, đơn `PLACED`, 1 email N-01 |
| P-02 | IPN thất bại | Payment `FAILED`, đơn vẫn `AWAITING_PAYMENT`, tạo được lần thanh toán mới |
| P-03 | Trang quay về báo thành công, chưa có IPN | Đơn vẫn `AWAITING_PAYMENT` (US-18 #4) |
| P-04 | IPN sai chữ ký | `RspCode 97`, không đổi gì, có `gateway_message` |
| P-05 | IPN sai số tiền | `RspCode 04`, `needs_review`, không `SUCCEEDED` |
| P-06 | IPN thành công gửi 3 lần | Xử lý một lần, lần 2 – 3 trả `02` (US-51 #3) |
| P-07 | "Thất bại" đến sau "thành công" | Vẫn `SUCCEEDED` (US-51 #4) |
| P-08 | Quá hạn, JOB-01 chạy | Đơn `CANCELLED (PAYMENT_TIMEOUT)`, hàng nhả, payment `EXPIRED` (US-50 #1) |
| P-09 | JOB-01 chạy 2 lần | Nhả hàng một lần (US-50 #3) |
| P-10 | JOB-01 và IPN thành công cùng lúc (lặp 100 lần với độ trễ ngẫu nhiên) | Kết quả cuối luôn là một trong: đơn `PLACED` + payment được tính; hoặc theo P-11/P-12. Không bao giờ: tiền đã trả mà đơn huỷ và không hoàn (US-50 #2) |
| P-11 | IPN đến sau khi huỷ quá hạn, còn hàng | Đơn `PLACED`, `restored_after_timeout`, email N-01 (US-51 #1) |
| P-12 | IPN đến sau khi huỷ quá hạn, hết hàng | Đơn `CANCELLED`, payment `REFUND_PENDING` → `REFUNDED`, email N-11 (US-51 #2) |
| P-13 | Khách huỷ đơn `AWAITING_PAYMENT`, rồi IPN thành công | Không khôi phục, hoàn tiền (US-23 #5) |
| P-14 | Hai lần thanh toán cùng đơn đều thành công | Lần 1 được tính, lần 2 hoàn tiền, email N-12 (US-51 #5) |
| P-15 | Không có IPN, JOB-02 đối soát thấy thành công | Như P-01 |
| P-16 | Hoàn tiền: cổng lỗi tạm 2 lần rồi thành công | Một lần hoàn, `REFUNDED` (US-40 #4) |
| P-17 | Hoàn tiền: cổng từ chối | `REFUND_FAILED`, hiện trong danh sách cần xử lý; hoàn thủ công → `REFUNDED` (US-40 #2, #3) |
| P-18 | Nhân viên huỷ đơn online đã trả ở `CONFIRMED` | `REFUND_PENDING` (US-38 #2) |
| P-19 | Đơn online `RETURNED` | `REFUND_PENDING` (US-39 #3) |

### 3.4. Email (US-21)

| # | Kịch bản | Kỳ vọng |
|---|---|---|
| E-01 | Dịch vụ email tắt khi đặt hàng | Đặt hàng thành công; bật lại thì email được gửi (US-21 #2) |
| E-02 | Sự kiện `OrderPlaced` được gửi lại 2 lần | 1 email (US-21 #3) |
| E-03 | Giao dịch đặt hàng rollback | Không có email |

### 3.5. Bảo mật

| # | Kịch bản | Kỳ vọng |
|---|---|---|
| S-01 | Mọi API quản trị gọi bằng phiên có quyền thiếu | 403 (sinh tự động từ danh sách API và bảng quyền, US-44 #2) |
| S-02 | Request sửa dữ liệu thiếu CSRF | 403 `CSRF_INVALID` |
| S-03 | Xem đơn người khác bằng mã đơn | 404 (US-28 #4, US-20 #4) |
| S-04 | Đăng ký, quên mật khẩu, tra cứu với email có và không có tài khoản | Response giống hệt (status, body) (RULE-ACC-06) |
| S-05 | Đăng nhập sai 5 lần | Lần 6 bị khoá kể cả đúng mật khẩu (US-25 #3) |
| S-06 | Trang tĩnh chứa `<script>`, `onerror=` | Bị loại khi lưu (US-42 #2) |
| S-07 | Khoá tài khoản quản trị đang đăng nhập | Request tiếp theo của người đó 401 (US-44 #4) |
| S-08 | Tham số `tiep=https://evil.com` | Bị bỏ qua (SRS-FE-14) |

## 4. E2E (Playwright)

| Luồng | Bao gồm |
|---|---|
| E2E-01 Mua COD | Vào danh mục → lọc → sản phẩm → chọn size → giỏ → checkout khách vãng lai → xác nhận → email trong Mailpit → tra cứu đơn |
| E2E-02 Mua online | Như trên, thanh toán qua trang cổng giả, quay về, chờ xác nhận |
| E2E-03 Thanh toán thất bại rồi thử lại | US-18 #3 |
| E2E-04 Tài khoản | Đăng ký → xác thực bằng link trong Mailpit → đăng nhập → gộp giỏ → đặt hàng bằng địa chỉ đã lưu → lịch sử → huỷ |
| E2E-05 Quản trị | Đăng nhập có TOTP → tạo sản phẩm → đang bán → nhập tồn → khách mua → xác nhận → gửi hàng → giao xong |
| E2E-06 Truy cập | Chạy axe trên mọi trang của E2E-01 – 05; không có lỗi mức `serious`, `critical` |

## 5. Ngân sách hiệu năng (Lighthouse CI, NFR-PERF-03)

Đo trang chủ, một trang danh mục, một trang sản phẩm, chế độ điện thoại:

| Chỉ số | Ngưỡng |
|---|---|
| Performance | ≥ 90 |
| Accessibility, SEO, Best Practices | ≥ 95 |
| LCP | ≤ 2,5 s |
| CLS | ≤ 0,1 |
| Tổng JavaScript tải lần đầu | ≤ 170 KB (đã nén) |

Load test bằng k6 (NFR-PERF-01, 02) thuộc GĐ3, đặc tả khi tới chặng đó.
