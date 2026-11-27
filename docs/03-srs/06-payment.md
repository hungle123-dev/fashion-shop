# 06. Payment: thanh toán online và hoàn tiền

User story: US-18, US-23 #2 #5, US-38 #2, US-39 #3, US-40, US-50, US-51 · Quy tắc: RULE-PAY-01 – 10, RULE-ORD-06 · SAD: 7.2, 7.2.1 · ADR: [ADR-006](../02-architecture/adr/ADR-006-idempotency.md), [ADR-009](../02-architecture/adr/ADR-009-cong-thanh-toan.md)

COD **không** đi qua module này (SAD 6.1).

## 1. Dữ liệu

```sql
CREATE SCHEMA payment;

CREATE TABLE payment.payment (
  id               uuid        PRIMARY KEY,
  order_id         uuid        NOT NULL,
  order_number     varchar(13) NOT NULL,
  provider         varchar(8)  NOT NULL CHECK (provider IN ('VNPAY','FAKE')),
  txn_ref          varchar(20) NOT NULL UNIQUE,      -- mã gửi cho cổng: <order_number>P<số lần>
  amount           bigint      NOT NULL CHECK (amount > 0),
  status           varchar(16) NOT NULL CHECK (status IN ('PENDING','SUCCEEDED','FAILED','EXPIRED',
                     'REFUND_PENDING','REFUNDED','REFUND_FAILED')),
  counted          boolean     NOT NULL DEFAULT false,  -- lần thành công được tính cho đơn
  provider_txn_no  varchar(40),                         -- mã giao dịch phía cổng
  bank_code        varchar(20),
  paid_at          timestamptz,
  expires_at       timestamptz NOT NULL,                -- = hạn thanh toán của đơn
  needs_review     boolean     NOT NULL DEFAULT false,
  review_reason    varchar(24),                         -- AMOUNT_MISMATCH, ...
  last_query_at    timestamptz,
  query_count      smallint    NOT NULL DEFAULT 0,
  created_at       timestamptz NOT NULL DEFAULT now(),
  updated_at       timestamptz NOT NULL DEFAULT now(),
  UNIQUE (provider, provider_txn_no)
);
CREATE UNIQUE INDEX one_counted_payment_per_order ON payment.payment (order_id) WHERE counted;
CREATE INDEX ON payment.payment (order_id);
CREATE INDEX ON payment.payment (status, created_at);

CREATE TABLE payment.refund (
  id              uuid        PRIMARY KEY,
  payment_id      uuid        NOT NULL UNIQUE REFERENCES payment.payment(id),  -- một lần hoàn mỗi thanh toán (US-40 #4)
  amount          bigint      NOT NULL CHECK (amount > 0),
  reason          varchar(24) NOT NULL,     -- ORDER_CANCELLED, ORDER_RETURNED, LATE_PAYMENT, DUPLICATE_PAYMENT
  status          varchar(12) NOT NULL CHECK (status IN ('PENDING','SUCCEEDED','FAILED')),
  attempts        smallint    NOT NULL DEFAULT 0,
  next_attempt_at timestamptz NOT NULL DEFAULT now(),
  last_error      varchar(500),
  provider_ref    varchar(60),
  manual          boolean     NOT NULL DEFAULT false,
  manual_note     varchar(500),
  staff_id        uuid,
  created_at      timestamptz NOT NULL DEFAULT now(),
  completed_at    timestamptz
);

CREATE TABLE payment.gateway_message (        -- mọi thông báo, kết quả truy vấn nhận từ cổng
  id               uuid        PRIMARY KEY,
  payment_id       uuid,
  source           varchar(8)  NOT NULL CHECK (source IN ('IPN','RETURN','QUERY','REFUND')),
  params           jsonb       NOT NULL,     -- không chứa bí mật
  signature_valid  boolean     NOT NULL,
  outcome          varchar(24) NOT NULL,     -- APPLIED, DUPLICATE, IGNORED, REJECTED_SIGNATURE, ...
  received_at      timestamptz NOT NULL DEFAULT now()
);
-- cộng payment.idempotency_record theo 01-quy-uoc-chung mục 5
```

`Refund` thuộc aggregate `Payment`: chỉ được tạo và đổi qua `Payment`.

## 2. Máy trạng thái

Khớp mục 6.4 BRD, cộng P6 (SRS-ADD-05).

| # | Từ | Sang | Khi |
|---|---|---|---|
| P1 | (mới) | `PENDING` | Khách bấm thanh toán (SRS-PAY-03) |
| P2 | `PENDING` | `SUCCEEDED` | Cổng báo thành công, đúng số tiền |
| P3 | `PENDING` | `FAILED` | Cổng báo thất bại, khách huỷ trên cổng |
| P4 | `PENDING` | `EXPIRED` | Đơn bị huỷ khi đang `AWAITING_PAYMENT`; hoặc lần thanh toán khác của cùng đơn đã thành công |
| P5 | `EXPIRED` | `SUCCEEDED` | Thành công đến muộn |
| P6 | `FAILED` | `SUCCEEDED` | Cổng báo thành công sau khi đã báo thất bại (SRS-DEC-07) |
| P7 | `SUCCEEDED` | `REFUND_PENDING` | Xem SRS-PAY-10 |
| P8 | `REFUND_PENDING` | `REFUNDED` | Cổng xác nhận hoàn |
| P9 | `REFUND_PENDING` | `REFUND_FAILED` | Cổng từ chối, hoặc thử lại hết số lần |
| P10 | `REFUND_FAILED` | `REFUNDED` | Nhân viên ghi nhận hoàn thủ công (US-40 #3) |

**SRS-PAY-01.** Thông báo "thất bại" cho thanh toán đã `SUCCEEDED` (hoặc sau đó) bị bỏ qua, ghi `outcome = IGNORED` (US-51 #4). Thông báo lặp cho trạng thái đã đạt thì `outcome = DUPLICATE`, không đổi gì (US-51 #3).

**SRS-PAY-02.** Mọi thay đổi trên các thanh toán của **một đơn** chạy sau khi khoá tất cả dòng `payment` của đơn đó (`SELECT ... WHERE order_id = ? ORDER BY id FOR UPDATE`). Chỉ mục duy nhất `one_counted_payment_per_order` là lưới an toàn cuối.

## 3. Tạo thanh toán

`POST /api/v1/orders/{orderNumber}/payments` · Header `Idempotency-Key` · Giới hạn RL-06

**SRS-PAY-03.**

1. `OrderQueryUseCase.canAccess(orderNumber, requester)` của ordering sai → 404.
2. `OrderQueryUseCase.findForPayment`: đơn phải `AWAITING_PAYMENT` và `now < paymentDeadline`. Sai → 409 `ORDER_NOT_PAYABLE`.
3. Đơn đã có thanh toán `counted` → 409 `ORDER_NOT_PAYABLE` (đã trả, đang chờ cập nhật đơn).
4. Tạo `Payment` `PENDING`: `amount = total`, `expires_at = paymentDeadline`, `txn_ref = <orderNumber>P<n>` với `n` là số lần thứ mấy của đơn (RULE-PAY-04 cho thử lại không giới hạn trong thời gian giữ hàng).
5. Gọi `PaymentGatewayPort.createCheckout(...)` lấy URL. Đây chỉ là tạo URL có ký, không gọi mạng với VNPay.

Response `201`: `{ "paymentId": "…", "redirectUrl": "https://sandbox.vnpayment.vn/...", "expiresAt": "…" }`.

## 4. Port và adapter

```java
// payment.payment.application.port.driven; hiện thực: PaymentGatewayVnpayAdapter, PaymentGatewayFakeAdapter
public interface PaymentGatewayPort {
  CheckoutRedirect createCheckout(CheckoutRequest r);        // URL thanh toán
  GatewayResult parseNotification(Map<String,String> params); // kiểm chữ ký + đọc kết quả
  GatewayResult query(PaymentRef p);                          // đối soát
  RefundResult refund(RefundRequest r);
}
```

`GatewayResult`: `signatureValid`, `txnRef`, `amount`, `outcome` (`SUCCESS`, `FAILURE`, `PENDING`, `NOT_FOUND`), `providerTxnNo`, `bankCode`, `paidAt`.

### 4.1. Adapter VNPay sandbox

Theo tài liệu VNPay phiên bản 2.1.0. **Phải đối chiếu lại tài liệu sandbox chính thức khi code**; tên tham số dưới đây là để định hướng.

| Việc | Chi tiết |
|---|---|
| Cấu hình | `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`, `VNPAY_PAY_URL`, `VNPAY_API_URL`, `VNPAY_RETURN_URL` qua biến môi trường. Không commit |
| URL thanh toán | `vnp_Version=2.1.0`, `vnp_Command=pay`, `vnp_TmnCode`, `vnp_Amount = amount × 100`, `vnp_CurrCode=VND`, `vnp_TxnRef = txn_ref`, `vnp_OrderInfo = "Thanh toan don <orderNumber>"` (không dấu), `vnp_OrderType=other`, `vnp_Locale=vn`, `vnp_ReturnUrl`, `vnp_IpAddr`, `vnp_CreateDate` và `vnp_ExpireDate = expires_at` (định dạng `yyyyMMddHHmmss`, giờ Việt Nam) |
| Chữ ký | Sắp tham số `vnp_*` theo tên tăng dần, mã hoá URL, nối `k=v&…`, ký HMAC-SHA512 bằng `VNPAY_HASH_SECRET`, gắn `vnp_SecureHash` |
| Kiểm chữ ký | Bỏ `vnp_SecureHash`, `vnp_SecureHashType`, tính lại như trên, so sánh **thời gian hằng** |
| Thành công | `vnp_ResponseCode = 00` **và** `vnp_TransactionStatus = 00` |
| Đối soát | `vnp_Command=querydr` gọi `VNPAY_API_URL` |
| Hoàn tiền | `vnp_Command=refund`, hoàn toàn phần (`vnp_TransactionType=02`) |
| Timeout gọi API | Kết nối 3 giây, đọc 10 giây |

### 4.2. Adapter giả lập (`FAKE`)

**SRS-PAY-04.** Chỉ bật ở profile `dev` và `test`. `redirectUrl` trỏ tới trang `/dev/cong-thanh-toan-gia?ref=<txnRef>` của storefront, có các nút: Thành công, Thất bại, Huỷ. Trang gọi `POST /api/webhooks/fake/notify` với tham số ký bằng HMAC khoá thử. Test dùng trực tiếp API này để tạo ca: gửi lặp, gửi sai thứ tự, sai chữ ký, sai số tiền, đến muộn, thanh toán hai lần (US-51).

## 5. Nhận thông báo từ cổng (IPN)

`GET /api/webhooks/vnpay/ipn?vnp_...` (VNPay gọi bằng GET). Không cần phiên, không CSRF. Phải trả lời trong 5 giây.

**SRS-PAY-05.** Các bước, mỗi bước lưu `gateway_message` cùng `outcome`:

| # | Kiểm tra | Không đạt → trả cho VNPay |
|---|---|---|
| 1 | Chữ ký hợp lệ | `{"RspCode":"97","Message":"Invalid signature"}`, không đổi gì (US-18 #6) |
| 2 | Tìm thấy `payment` theo `vnp_TxnRef` | `{"RspCode":"01","Message":"Order not found"}` |
| 3 | `vnp_Amount / 100 = payment.amount` | Đặt `needs_review = true`, `review_reason = AMOUNT_MISMATCH`, phát `PaymentNeedsReview`. Trả `{"RspCode":"04","Message":"Invalid amount"}` (RULE-PAY-07, US-18 #5) |
| 4 | Áp kết quả qua `ApplyGatewayResultUseCase` (SRS-PAY-07) | |

Áp lần đầu: `{"RspCode":"00","Message":"Confirm Success"}`. Đã áp trước đó: `{"RspCode":"02","Message":"Order already confirmed"}`. Lỗi không lường trước: `{"RspCode":"99","Message":"Unknown error"}` để VNPay gửi lại.

## 6. Trang trình duyệt quay về

`GET /api/v1/payments/vnpay-return?vnp_...`

**SRS-PAY-06.** Chỉ để hiển thị (RULE-PAY-05): kiểm chữ ký, tìm thanh toán, trả `{ "orderNumber": "…", "display": "PROCESSING" | "FAILED" | "INVALID" }`. **Không** đổi trạng thái nào, kể cả khi tham số nói thành công (US-18 #4). `PROCESSING` khi tham số báo thành công; frontend hiện "Đang xác nhận thanh toán" và hỏi `GET /api/v1/orders/{orderNumber}/status` mỗi 3 giây, tối đa 2 phút. `FAILED` khi tham số báo thất bại hoặc huỷ: frontend hiện nút "Thử lại" và thời gian còn lại (US-18 #3).

## 7. Áp kết quả thanh toán

**SRS-PAY-07.** `ApplyGatewayResultUseCase` (hiện thực `ApplyGatewayResultService`; luật áp từng trường hợp nằm trong phương thức của aggregate `Payment`) là **đường duy nhất** đổi trạng thái thanh toán theo kết quả của cổng. IPN, trang giả lập, đối soát đều gọi nó. Chạy trong một giao dịch, sau khi khoá theo SRS-PAY-02:

| `result.outcome` | Trạng thái hiện tại | Làm gì |
|---|---|---|
| `SUCCESS` | `PENDING`, `EXPIRED`, `FAILED` | P2 / P5 / P6, ghi `provider_txn_no`, `paid_at`, rồi SRS-PAY-08 |
| `SUCCESS` | `SUCCEEDED` hoặc sau đó | `DUPLICATE` |
| `FAILURE` | `PENDING` | P3 |
| `FAILURE` | khác | `IGNORED` |
| `PENDING`, `NOT_FOUND` | bất kỳ | Không đổi |

**SRS-PAY-08. Lần thành công được tính.**

- Đơn chưa có thanh toán `counted`: đặt `counted = true`; các thanh toán `PENDING` khác của đơn → `EXPIRED` (P4); phát `PaymentSucceeded(paymentId, orderId, amount)`. Listener của payment nghe chính sự kiện này và gọi `ConfirmOrderPaymentUseCase` của ordering (SRS-DEC-11, 05-ordering SRS-ORD-16).
- Đơn đã có thanh toán `counted` (khách trả ở 2 tab): thanh toán này là **trùng**, giữ `counted = false`, chạy ngay P7 với lý do `DUPLICATE_PAYMENT`, phát `DuplicatePaymentRefunding` (RULE-PAY-10, US-51 #5). **Không** phát `PaymentSucceeded`.

## 8. Đối soát (JOB-02)

**SRS-PAY-09.** Mỗi 2 phút, tối đa 50 thanh toán mỗi lần, `FOR UPDATE SKIP LOCKED`:

- `PENDING` tạo cách đây hơn 5 phút, hoặc
- `EXPIRED` cập nhật trong 24 giờ qua, `query_count < 5`

Gọi `PaymentGatewayPort.query`, rồi `ApplyGatewayResultUseCase`. Cập nhật `last_query_at`, `query_count`. Khi thanh toán chuyển sang `EXPIRED` (vì bất cứ lý do gì) thì đặt lại `query_count = 0`, để thanh toán từng bị hỏi nhiều lần lúc còn `PENDING` vẫn được đối soát sau khi hết hạn. `PENDING` đã quá `expires_at` 30 phút mà cổng báo `NOT_FOUND` hoặc chưa thanh toán → `EXPIRED` (P4). Mục đích: bắt thanh toán thành công mà IPN không đến (SAD AR-3).

## 9. Hoàn tiền

**SRS-PAY-10. Khi nào chuyển `REFUND_PENDING`** (P7, tạo `refund` `PENDING` cùng giao dịch):

| Nguồn | Điều kiện | `refund.reason` |
|---|---|---|
| `OrderCancelled` | `previousStatus ∈ {PLACED, CONFIRMED}`, `paidPaymentId` có, thanh toán đó `SUCCEEDED` | `ORDER_CANCELLED` (US-23 #2, US-38 #2) |
| `OrderReturned` | Đơn có thanh toán `counted` ở `SUCCEEDED` | `ORDER_RETURNED` (US-39 #3) |
| `LatePaymentRejected` | Thanh toán đó `SUCCEEDED` | `LATE_PAYMENT` (US-51 #2, US-23 #5) |
| SRS-PAY-08 | Thanh toán trùng | `DUPLICATE_PAYMENT` (US-51 #5) |

**SRS-PAY-11. Phản ứng với `OrderCancelled` khi `previousStatus = AWAITING_PAYMENT`**: các thanh toán `PENDING` của đơn → `EXPIRED` (P4, US-50 #1). Thanh toán đã `SUCCEEDED` thì **không làm gì**: ordering sẽ nhận `PaymentSucceeded` và quyết định (SAD 7.2.1).

**SRS-PAY-12. Gửi hoàn tiền (JOB-03).** Mỗi 1 phút, lấy `refund` `PENDING` có `next_attempt_at ≤ now`, `FOR UPDATE SKIP LOCKED`:

1. Nếu `attempts > 0`: **trước khi gửi lại**, hỏi cổng xem lần trước đã hoàn chưa (`query`). Đã hoàn → coi như thành công. Điều này cộng với `UNIQUE (payment_id)` đảm bảo chỉ hoàn một lần (US-40 #4).
2. Gọi `PaymentGatewayPort.refund`.
3. Kết quả:

| Kết quả | Refund | Payment | Sự kiện |
|---|---|---|---|
| Cổng chấp nhận | `SUCCEEDED`, `completed_at` | `REFUNDED` (P8) | `RefundSucceeded` → email (US-40 #1) |
| Cổng từ chối rõ ràng | `FAILED`, `last_error` | `REFUND_FAILED` (P9) | `RefundFailed` → danh sách cần xử lý (US-40 #2) |
| Lỗi tạm (timeout, 5xx) | `attempts + 1`, `next_attempt_at` lùi 1, 2, 4, 8, 16, 32, 60, 60 phút | giữ nguyên | |
| Lỗi tạm lần thứ 8 | `FAILED` | `REFUND_FAILED` | `RefundFailed` |

**SRS-PAY-13. Hoàn thủ công** (US-40 #3). `POST /api/admin/v1/payments/{id}/manual-refund` · quyền `REFUND_MANAGE`

Request `{ "externalRef": "FT2611…", "note": "Chuyển khoản ngày 26/11" }`, cả hai bắt buộc. Chỉ khi `REFUND_FAILED`. Kết quả: refund `SUCCEEDED`, `manual = true`, `staff_id`; payment `REFUNDED` (P10); phát `RefundSucceeded` và `ManualRefundRecorded` (audit).

## 10. API đọc

| API | Quyền | Mô tả |
|---|---|---|
| `GET /api/v1/orders/{orderNumber}/payment-summary` | Quyền xem đơn (SRS-ORD-11) | SRS-PAY-14 |
| `GET /api/admin/v1/orders/{orderId}/payments` | `ORDER_VIEW` | Mọi lần thanh toán của đơn, kèm hoàn tiền và các `gateway_message` (US-35 #3) |
| `GET /api/admin/v1/payments?attention=true&page=` | `ORDER_VIEW` | Thanh toán `REFUND_FAILED` hoặc `needs_review` (US-40 #2) |
| `POST /api/admin/v1/payments/{id}/review-resolution` | `REFUND_MANAGE` | `{ "note": "…" }`: đánh dấu đã kiểm tra thanh toán lệch số tiền, bỏ `needs_review` |

**SRS-PAY-14.** Tóm tắt cho khách:

```json
{ "state": "REFUND_PENDING", "amount": 630000, "paidAt": "…", "refundReason": "ORDER_CANCELLED" }
```

`state` lấy từ thanh toán `counted`: `UNPAID` (chưa có), `PAID`, `REFUND_PENDING`, `REFUNDED`. `REFUND_FAILED` hiển thị cho khách là `REFUND_PENDING` (đang được nhân viên xử lý).

## 11. Sự kiện phát ra

| Sự kiện | Người nghe |
|---|---|
| `PaymentSucceeded` | ordering (payment tự chuyển tiếp sang `ConfirmOrderPaymentUseCase`, SRS-DEC-11) |
| `DuplicatePaymentRefunding(orderId, paymentId, amount)` | notification (SRS-ADD-02) |
| `RefundSucceeded(orderId, paymentId, refundId, amount)` | notification (không gửi audit: hoàn tiền tự động là việc của hệ thống; hoàn thủ công đã có `ManualRefundRecorded`) |
| `RefundFailed`, `PaymentNeedsReview` | Không ai nghe ở MVP: trạng thái đã lưu trên `Payment` và hiện ở danh sách cần xử lý (US-40 #2). Không implements `AuditableEvent` vì luôn do cổng hoặc hệ thống gây ra |
| `ManualRefundRecorded`, `PaymentReviewResolved` (implements `AuditableEvent`) | audit: nhân viên hoàn thủ công, xử lý thanh toán cần kiểm tra |
