# 05. Ordering: checkout và đơn hàng

User story: US-14 – US-17, US-19 – US-23, US-28, US-35 – US-39, US-50, US-51 · Quy tắc: RULE-CHK-*, RULE-ORD-*, RULE-PAY-02, 03, 08 · SAD: 7.1, 7.2

## 1. Dữ liệu

```sql
CREATE SCHEMA ordering;

CREATE TABLE ordering.orders (
  id                 uuid         PRIMARY KEY,
  order_number       varchar(13)  NOT NULL UNIQUE,         -- SH + YYMMDD + 5 ký tự
  customer_id        uuid,                                  -- null nếu đặt khi chưa đăng nhập
  email              varchar(254) NOT NULL,                 -- đã chuẩn hoá chữ thường
  full_name          varchar(100) NOT NULL,
  phone              varchar(16)  NOT NULL,                 -- E.164
  province_code      varchar(10)  NOT NULL,
  province_name      varchar(100) NOT NULL,                 -- ảnh chụp tên tại lúc đặt
  ward_code          varchar(10)  NOT NULL,
  ward_name          varchar(100) NOT NULL,
  address_line       varchar(200) NOT NULL,
  payment_method     varchar(8)   NOT NULL CHECK (payment_method IN ('COD','ONLINE')),
  status             varchar(20)  NOT NULL CHECK (status IN ('AWAITING_PAYMENT','PLACED','CONFIRMED',
                       'SHIPPED','DELIVERED','DELIVERY_FAILED','RETURNED','CANCELLED')),
  subtotal           bigint       NOT NULL CHECK (subtotal > 0),
  shipping_fee       bigint       NOT NULL CHECK (shipping_fee >= 0),
  total              bigint       NOT NULL CHECK (total = subtotal + shipping_fee),
  free_ship_threshold bigint      NOT NULL,                 -- ảnh chụp cấu hình
  eta_min_days       smallint     NOT NULL,
  eta_max_days       smallint     NOT NULL,
  payment_deadline   timestamptz,                           -- chỉ với ONLINE
  paid_payment_id    uuid,                                  -- lần thanh toán được tính
  paid_at            timestamptz,
  cod_collected_at   timestamptz,
  carrier            varchar(40),
  tracking_number    varchar(60),
  cancel_reason      varchar(24),
  cancel_note        varchar(500),
  cancelled_by       varchar(8),                            -- CUSTOMER, STAFF, SYSTEM
  delivery_failed_reason varchar(24),
  restored_after_timeout boolean NOT NULL DEFAULT false,
  terms_accepted_at  timestamptz  NOT NULL,
  placed_at          timestamptz,                           -- lần vào PLACED đầu tiên
  created_at         timestamptz  NOT NULL DEFAULT now(),
  updated_at         timestamptz  NOT NULL DEFAULT now(),
  CONSTRAINT online_has_deadline CHECK (payment_method = 'COD' OR payment_deadline IS NOT NULL),
  CONSTRAINT shipped_has_tracking CHECK (status NOT IN ('SHIPPED','DELIVERED','DELIVERY_FAILED','RETURNED')
                                         OR (carrier IS NOT NULL AND tracking_number IS NOT NULL))
);
CREATE INDEX ON ordering.orders (customer_id, created_at DESC);
CREATE INDEX ON ordering.orders (email, created_at DESC);
CREATE INDEX ON ordering.orders (status, created_at DESC);
CREATE INDEX ON ordering.orders (payment_deadline) WHERE status = 'AWAITING_PAYMENT';
CREATE INDEX ON ordering.orders (phone);

CREATE TABLE ordering.order_line (
  order_id      uuid         NOT NULL REFERENCES ordering.orders(id),
  line_no       smallint     NOT NULL,
  sku_id        uuid         NOT NULL,
  sku_code      varchar(40)  NOT NULL,                      -- ảnh chụp (RULE-ORD-02)
  product_name  varchar(200) NOT NULL,
  color_name    varchar(60)  NOT NULL,
  size_label    varchar(20)  NOT NULL,
  image_url     varchar(500) NOT NULL,
  product_url   varchar(300) NOT NULL,
  unit_price    bigint       NOT NULL CHECK (unit_price > 0),
  quantity      integer      NOT NULL CHECK (quantity > 0),
  line_total    bigint       NOT NULL CHECK (line_total = unit_price * quantity),
  PRIMARY KEY (order_id, line_no)
);

CREATE TABLE ordering.order_status_history (
  id           uuid        PRIMARY KEY,
  order_id     uuid        NOT NULL REFERENCES ordering.orders(id),
  from_status  varchar(20),
  to_status    varchar(20) NOT NULL,
  reason       varchar(24),
  note         varchar(500),
  actor_type   varchar(8)  NOT NULL,                        -- CUSTOMER, STAFF, SYSTEM, GATEWAY
  actor_id     uuid,
  created_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE ordering.order_note (                          -- ghi chú nội bộ (US-35 #4)
  id         uuid          PRIMARY KEY,
  order_id   uuid          NOT NULL REFERENCES ordering.orders(id),
  body       varchar(1000) NOT NULL,
  staff_id   uuid          NOT NULL,
  created_at timestamptz   NOT NULL DEFAULT now()
);
-- cộng ordering.idempotency_record theo 01-quy-uoc-chung mục 5
```

## 2. Máy trạng thái

Khớp mục 6.3 BRD. Mọi chuyển trạng thái chỉ đi qua phương thức của aggregate `Order`, ghi một dòng `order_status_history` (RULE-ORD-03).

| # | Từ | Sang | Ai | Điều kiện | Tác dụng phụ (cùng giao dịch) | Sự kiện |
|---|---|---|---|---|---|---|
| T1 | (mới) | `PLACED` | Khách | COD | `inventory.reserve` | `OrderCreated`, `OrderPlaced` |
| T2 | (mới) | `AWAITING_PAYMENT` | Khách | Online. `payment_deadline = now + CFG-PAY-ONLINE-HOLD-MINUTES` | `inventory.reserve` | `OrderCreated` |
| T3 | `AWAITING_PAYMENT` | `PLACED` | Cổng | Nhận `PaymentSucceeded` | Ghi `paid_payment_id`, `paid_at` | `OrderPlaced` |
| T4 | `AWAITING_PAYMENT` | `CANCELLED` | Hệ thống | Quá hạn (JOB-01). Lý do `PAYMENT_TIMEOUT` | `inventory.release` | `OrderCancelled` |
| T5 | `AWAITING_PAYMENT` | `CANCELLED` | Khách | RULE-ORD-04 | `inventory.release` | `OrderCancelled` |
| T6 | `PLACED` | `CONFIRMED` | Nhân viên | | | `OrderConfirmed` |
| T7 | `PLACED` | `CANCELLED` | Khách, nhân viên | RULE-ORD-04, 05 | `inventory.release` | `OrderCancelled` |
| T8 | `CONFIRMED` | `CANCELLED` | Nhân viên | RULE-ORD-05 | `inventory.release` | `OrderCancelled` |
| T9 | `CONFIRMED` | `SHIPPED` | Nhân viên | Có hãng và mã vận đơn (RULE-ORD-07) | `inventory.ship` | `OrderShipped` |
| T10 | `SHIPPED` | `DELIVERED` | Nhân viên | COD: ghi `cod_collected_at` (RULE-ORD-09) | | `OrderDelivered` |
| T11 | `SHIPPED` | `DELIVERY_FAILED` | Nhân viên | Có lý do | | `OrderDeliveryFailed` |
| T12 | `DELIVERY_FAILED` | `RETURNED` | Nhân viên | | `inventory.receiveReturn` | `OrderReturned` |
| T13 | `CANCELLED` | `PLACED` | Cổng | Thanh toán đến muộn, lý do huỷ `PAYMENT_TIMEOUT`, `inventory.reserve` thành công (RULE-PAY-08) | `inventory.reserve`, ghi `paid_payment_id`, `paid_at`, `restored_after_timeout = true` | `OrderPlaced` |

**SRS-ORD-01.** Mọi chuyển trạng thái chạy trong một giao dịch, khoá dòng đơn trước (`SELECT ... FOR UPDATE`), kiểm tra trạng thái hiện tại thuộc cột "Từ". Không đúng → 409 `INVALID_STATE_TRANSITION` với API, hoặc bỏ qua có ghi log với người nghe sự kiện. Nhờ khoá dòng, thao tác thứ hai chạy sau thấy trạng thái mới (US-23 #4, US-50 #2).

**SRS-ORD-02.** Lý do huỷ:

| Ai | Mã lý do |
|---|---|
| Khách | `CHANGED_MIND`, `WRONG_ITEM`, `WANT_TO_CHANGE_ORDER`, `OTHER` |
| Nhân viên | `CUSTOMER_REQUEST`, `OUT_OF_STOCK`, `UNREACHABLE`, `SUSPECTED_FRAUD`, `OTHER` |
| Hệ thống | `PAYMENT_TIMEOUT` |

`OTHER` bắt buộc `note`. Lý do giao thất bại: `CUSTOMER_UNREACHABLE`, `CUSTOMER_REFUSED`, `WRONG_ADDRESS`, `OTHER`.

**SRS-ORD-03.** `OrderCancelled` mang: `orderId`, `orderNumber`, `previousStatus`, `reason`, `cancelledBy`, `paidPaymentId` (nếu có). Payment xử lý theo SAD bảng 7.2.1.

## 3. Checkout

### 3.1. Báo giá

`POST /api/v1/checkout/quote` — dùng cho trang checkout và tóm tắt đơn (US-16).

Request: `{ "lines": [ { "skuId": "…", "quantity": 2 } ] }`

Response:

```json
{
  "lines": [ { "skuId": "…", "productName": "…", "colorName": "Đen", "size": "M",
               "imageUrl": "…", "unitPrice": 300000, "quantity": 2, "lineTotal": 600000,
               "issues": [] } ],
  "subtotal": 600000,
  "shippingFee": 30000,
  "total": 630000,
  "freeShippingThreshold": 1000000,
  "amountToFreeShipping": 400000,
  "codAvailable": true,
  "codLimit": 5000000,
  "etaMinDays": 2, "etaMaxDays": 5,
  "checkoutBlocked": false
}
```

**SRS-ORD-04. Tính tiền** (RULE-CHK-04 – 06):

- `subtotal = Σ unitPrice × quantity`, `unitPrice` là giá hiện tại của biến thể.
- `shippingFee = 0` nếu `subtotal ≥ CFG-SHIP-FREE-THRESHOLD`, ngược lại `CFG-SHIP-STANDARD-FEE`.
- `amountToFreeShipping = max(0, threshold − subtotal)`, frontend hiện gợi ý khi > 0 (US-16 #3).
- `codAvailable = total ≤ CFG-PAY-COD-MAX` (US-17 #2).

Báo giá không giữ hàng, không lưu gì.

### 3.2. Đặt hàng

`POST /api/v1/orders` · Header `Idempotency-Key` bắt buộc · Giới hạn RL-05

```json
{
  "lines": [ { "skuId": "…", "quantity": 2 } ],
  "contact": { "fullName": "Nguyễn Văn A", "email": "a@mail.com", "phone": "0912 345 678" },
  "shippingAddress": { "provinceCode": "79", "wardCode": "26734", "addressLine": "12 Lê Lợi" },
  "paymentMethod": "COD",
  "expectedTotal": 630000,
  "termsAccepted": true
}
```

**SRS-ORD-05. Thứ tự kiểm tra**, gặp lỗi đầu tiên thì dừng, chưa giữ hàng ở các bước 1 – 6:

| # | Kiểm tra | Lỗi |
|---|---|---|
| 1 | Định dạng các trường (01-quy-uoc-chung mục 8), `lines` 1 – `CFG-CART-MAX-LINES` dòng, không trùng SKU, `quantity` 1 – `CFG-CART-MAX-QTY-PER-SKU` (RULE-CHK-01) | 400 `VALIDATION_FAILED`, lỗi theo trường (US-14 #3) |
| 2 | `termsAccepted = true` (RULE-CHK-09) | 400 `TERMS_NOT_ACCEPTED` (US-14 #5) |
| 3 | `wardCode` thuộc `provinceCode` (`DivisionQueryUseCase` của `location.division`) | 400 `VALIDATION_FAILED` |
| 4 | Mọi SKU tồn tại và đang bán (`SkuQueryUseCase` của `catalog.product`) | 409 `PRODUCT_NOT_PURCHASABLE`, kèm SKU |
| 5 | Tính tiền theo SRS-ORD-04. `total ≠ expectedTotal` | 409 `PRICE_CHANGED`, body có báo giá mới đầy đủ (US-16 #4) |
| 6 | COD và `total > CFG-PAY-COD-MAX` | 409 `COD_LIMIT_EXCEEDED` |
| 7 | `inventory.reserve` | `ReserveStockUseCase` trả `Insufficient` → ordering ném `InsufficientStockException` của mình → 409 `INSUFFICIENT_STOCK`, `errors` liệt kê từng SKU thiếu và số còn (US-17 #3) |

**SRS-ORD-06.** Khách đã đăng nhập: `customer_id` lấy từ phiên, `email` **lấy từ tài khoản** (bỏ qua email gửi lên, US-15 #1).

**SRS-ORD-07. Giao dịch đặt hàng** theo SAD 7.1: ghi idempotency → kiểm tra → giữ hàng → sinh mã đơn → lưu đơn, dòng, lịch sử → phát sự kiện → cập nhật idempotency → commit.

**SRS-ORD-08. Mã đơn** (RULE-ORD-01): `SH` + `yyMMdd` theo giờ Việt Nam + 5 ký tự ngẫu nhiên từ bảng 32 ký tự `23456789ABCDEFGHJKLMNPQRSTUVWXYZ` (bỏ `0 O 1 I` cho dễ đọc), dùng `SecureRandom`. Trùng `UNIQUE` thì sinh lại, tối đa 5 lần (dùng savepoint để không huỷ cả giao dịch; cách đặt savepoint: SRS 12 SRS-CODE-18).

**SRS-ORD-09.** Sau commit: thêm `orderNumber` vào `recentOrderNumbers` của phiên (tạo phiên nếu chưa có, SRS-GEN-05). Response `201`:

```json
{ "orderNumber": "SH2511257K3QX", "status": "PLACED", "paymentMethod": "COD", "total": 630000,
  "next": "CONFIRMATION" }
```

Với online: `"status": "AWAITING_PAYMENT", "next": "PAYMENT", "paymentDeadline": "…"`. Frontend gọi tiếp API tạo thanh toán (06-payment).

**SRS-ORD-10.** `OrderCreated` mang `customerId` hoặc `guestCartTokenHash` (từ cookie `cart_token` nếu có) và các dòng, để `cart` trừ món đã đặt (04-cart SRS-CART-09).

## 4. Xem đơn phía khách

**SRS-ORD-11. Quyền xem một đơn.** Được xem nếu **một** trong các điều kiện:

1. `orderNumber` nằm trong `recentOrderNumbers` của phiên (vừa đặt, hoặc vừa tra cứu thành công).
2. Đã đăng nhập và `order.customer_id = customerId`.
3. Đã đăng nhập, email tài khoản **đã xác thực** và bằng `order.email` (RULE-ACC-07).

Không thoả → 404 `NOT_FOUND`, không phân biệt "không có" và "không được xem" (US-20 #4, US-28 #4).

`GET /api/v1/orders/{orderNumber}`

```json
{
  "orderNumber": "SH2511257K3QX", "status": "SHIPPED", "createdAt": "…",
  "paymentMethod": "ONLINE", "paymentDeadline": "…",
  "lines": [ { "productName": "…", "colorName": "…", "size": "M", "imageUrl": "…",
               "productUrl": "…", "unitPrice": 300000, "quantity": 2, "lineTotal": 600000 } ],
  "subtotal": 600000, "shippingFee": 30000, "total": 630000,
  "contact": { "fullName": "…", "email": "…", "phone": "…" },
  "shippingAddress": { "provinceName": "…", "wardName": "…", "addressLine": "…" },
  "etaMinDays": 2, "etaMaxDays": 5,
  "carrier": "GHN", "trackingNumber": "…",
  "cancelReason": "CHANGED_MIND",
  "history": [ { "status": "PLACED", "at": "…" }, { "status": "SHIPPED", "at": "…" } ],
  "canCancel": false
}
```

`history` không có người thực hiện, lý do nội bộ. `canCancel = status ∈ {AWAITING_PAYMENT, PLACED}`. Tình trạng thanh toán và hoàn tiền lấy từ API của payment (06-payment SRS-PAY-14).

`GET /api/v1/orders/{orderNumber}/status` → `{ "status": "…" }`. Bản nhẹ để trang kết quả thanh toán hỏi lại (US-18 #4).

### 4.1. Tra cứu đơn (US-22)

`POST /api/v1/order-lookups` · Giới hạn RL-04

Request `{ "orderNumber": "sh2511257k3qx", "email": "ABC@Mail.com" }`.

**SRS-ORD-12.** Chuẩn hoá: mã đơn viết hoa, email chữ thường (US-22 #4). Tìm đơn có **cả hai** khớp. Không thấy → 404 với thông báo chung "Không tìm thấy đơn hàng" (RULE-ORD-10, US-22 #2) và tăng bộ đếm sai của IP. Thấy → thêm vào `recentOrderNumbers` của phiên, trả đơn như `GET` ở trên.

So sánh phải chạy trong thời gian gần như nhau dù sai mã hay sai email (luôn truy vấn theo cả hai cột), để không lộ trường nào sai qua thời gian phản hồi.

### 4.2. Lịch sử đơn (US-28)

`GET /api/v1/me/orders?page=` · Cần đăng nhập

**SRS-ORD-13.** Trả đơn có `customer_id = :me`, **cộng thêm** đơn có `customer_id IS NULL AND email = :email` **chỉ khi** email đã xác thực (SRS-DEC-04, US-28 #2, #3). Sắp mới nhất trước. Mỗi đơn: mã, ngày, tổng, trạng thái, ảnh dòng đầu, số món. Response có `emailVerified` để frontend nhắc xác thực.

### 4.3. Khách tự huỷ (US-23)

`POST /api/v1/orders/{orderNumber}/cancellation` · Cần quyền xem đơn (SRS-ORD-11)

Request `{ "reason": "CHANGED_MIND", "note": "…" }`.

**SRS-ORD-14.** Cho phép khi `status ∈ {AWAITING_PAYMENT, PLACED}` (T5, T7). Trạng thái khác → 409 `INVALID_STATE_TRANSITION` (US-23 #3, #4). Response là đơn sau khi huỷ.

## 5. Huỷ đơn quá hạn thanh toán (JOB-01, US-50)

**SRS-ORD-15.** Mỗi 20 giây:

```sql
SELECT id FROM ordering.orders
 WHERE status = 'AWAITING_PAYMENT' AND payment_deadline < now()
 ORDER BY payment_deadline
 LIMIT 100
 FOR UPDATE SKIP LOCKED;
```

Mỗi đơn một giao dịch riêng: khoá lại, kiểm tra vẫn `AWAITING_PAYMENT` và đã quá hạn, chạy T4. Chạy lại không nhả hàng hai lần vì đơn đã không còn `AWAITING_PAYMENT` (US-50 #3). Với lịch 20 giây, đơn bị huỷ trong vòng 1 phút sau hạn (US-50 #1).

## 6. Phản ứng với thanh toán (US-18, US-51)

**SRS-ORD-16.** Nhận `PaymentSucceeded(paymentId, orderId, amount)` qua use case `ConfirmOrderPaymentUseCase` với `ConfirmOrderPaymentCommand(eventId, orderId, paymentId, amount)`. Payment nghe chính sự kiện của mình rồi gọi use case này (phía phát chuyển tiếp), nên ordering không phụ thuộc kiểu của payment (SRS-DEC-11). Use case idempotent theo `eventId` (SRS-GEN-17). Khoá dòng đơn, rồi:

| Trạng thái đơn | Làm gì |
|---|---|
| `AWAITING_PAYMENT` | T3 (kể cả khi đã quá hạn nhưng JOB-01 chưa chạy: tiền đã trả thì nhận) |
| `CANCELLED`, lý do `PAYMENT_TIMEOUT`, `restored_after_timeout = false` | Thử T13. Gọi `inventory.reserve` bên trong một **savepoint** (SRS 12 SRS-CODE-18); thiếu hàng → quay về savepoint (bỏ các dòng đã giữ), giữ `CANCELLED`, phát `LatePaymentRejected(paymentId, orderId, reason = OUT_OF_STOCK)`, rồi commit (US-51 #1, #2) |
| `CANCELLED`, lý do khác | Phát `LatePaymentRejected(reason = ORDER_CANCELLED)` (US-23 #5) |
| `PLACED` trở đi, `paid_payment_id = paymentId` | Đã xử lý rồi, bỏ qua (sự kiện lặp) |
| `PLACED` trở đi, `paid_payment_id` khác | Không xảy ra vì payment tự xử lý thanh toán trùng (06-payment SRS-PAY-09). Ghi log `ERROR` |

`LatePaymentRejected` làm payment hoàn tiền và notification gửi email giải thích (SRS-ADD-02).

## 7. Use case cho module khác (`ordering.order`)

| Use case | Gọi bởi | Trả về |
|---|---|---|
| `OrderQueryUseCase.findForPayment(String orderNumber)` → `Optional<OrderForPaymentView>` | payment | `orderId`, `orderNumber`, `status`, `total`, `paymentDeadline`, `email`, `fullName` |
| `OrderQueryUseCase.canAccess(String orderNumber, OrderRequester requester)` → `boolean` | payment | SRS-ORD-11. `OrderRequester` là dto dữ liệu thô từ phiên (SRS 12 mục 14) |
| `OrderQueryUseCase.findForNotification(UUID orderId)` → `OrderForNotificationView` | notification | Mã đơn, email, tên, các dòng, tiền, địa chỉ, hãng, mã vận đơn, lý do huỷ, `paidOnline` |
| `ConfirmOrderPaymentUseCase` | payment (chuyển tiếp `PaymentSucceeded`, SRS-ORD-16) | |

## 8. Quản trị đơn hàng

Quyền: `ORDER_VIEW` (Quản trị viên, Nhân viên xử lý đơn, Quản lý sản phẩm), `ORDER_PROCESS` (Quản trị viên, Nhân viên xử lý đơn). Mọi thao tác ghi người thực hiện vào lịch sử và phát sự kiện cho `audit`.

| API | Quyền | Mô tả |
|---|---|---|
| `GET /api/admin/v1/orders` | VIEW | SRS-ORD-17 |
| `GET /api/admin/v1/orders/{id}` | VIEW | Đầy đủ: khách, địa chỉ, dòng, tiền, lịch sử có người thực hiện và lý do, ghi chú nội bộ (US-35 #3). Các lần thanh toán lấy từ API quản trị của payment |
| `POST /api/admin/v1/orders/{id}/confirm` | PROCESS | T6 (US-36 #1) |
| `POST /api/admin/v1/orders/confirmations` | PROCESS | SRS-ORD-18 |
| `POST /api/admin/v1/orders/{id}/shipment` | PROCESS | T9. `{ "carrier": "GHN", "trackingNumber": "…" }` (US-37 #1, #2) |
| `POST /api/admin/v1/orders/{id}/delivery` | PROCESS | T10 (US-37 #3) |
| `POST /api/admin/v1/orders/{id}/delivery-failure` | PROCESS | T11. `{ "reason": "…", "note": "…" }` (US-39 #1) |
| `POST /api/admin/v1/orders/{id}/return-receipt` | PROCESS | T12 (US-39 #2) |
| `POST /api/admin/v1/orders/{id}/cancellation` | PROCESS | T7, T8. `{ "reason": "…", "note": "…" }` (US-38) |
| `POST /api/admin/v1/orders/{id}/notes` | PROCESS | `{ "body": "…" }` (US-35 #4) |

**SRS-ORD-17. Danh sách** (US-35 #1, #2): lọc `status` (nhiều giá trị), `payment_method`, `created_from`, `created_to` (ngày theo giờ Việt Nam, tính cả hai đầu), `q`. `q` tìm theo: mã đơn (khớp đầy đủ hoặc tiền tố, không phân biệt hoa thường), email (khớp đầy đủ sau chuẩn hoá), số điện thoại (chuẩn hoá về E.164 rồi khớp đầy đủ). Sắp mới nhất trước. Response có `totalItems`.

**SRS-ORD-18. Xác nhận hàng loạt** (US-36 #3): `{ "orderIds": [ … ] }`, tối đa 100. Mỗi đơn một giao dịch riêng. Response:

```json
{ "results": [ { "orderId": "…", "ok": true },
               { "orderId": "…", "ok": false, "code": "INVALID_STATE_TRANSITION", "currentStatus": "CANCELLED" } ] }
```

**SRS-ORD-19.** Hãng vận chuyển (`carrier`): `GHN`, `GHTK`, `VIETTEL_POST`, `VNPOST`, `JT_EXPRESS`, `OTHER`. `OTHER` bắt buộc ghi tên trong `carrierName`. Mã vận đơn 4 – 60 ký tự chữ, số, gạch nối.

**SRS-ORD-20.** Chỉ `ordering` gọi các phương thức đổi tồn kho, và chỉ từ chuyển trạng thái có khoá dòng. Đây là thứ đảm bảo không giữ, nhả, xuất kho hai lần.

## 9. Sự kiện phát ra

| Sự kiện | Khi | Người nghe |
|---|---|---|
| `OrderCreated` | T1, T2 | cart |
| `OrderPlaced` | T1, T3, T13 | notification |
| `OrderConfirmed`, `OrderDeliveryFailed`, `OrderNoteAdded` | T6, T11, thêm ghi chú | audit |
| `OrderShipped`, `OrderDelivered` | T9, T10 | notification, audit |
| `OrderCancelled` | T4, T5, T7, T8 | payment, notification, audit (chỉ ghi khi do nhân viên, SRS-ADM-13) |
| `OrderReturned` | T12 | payment, audit |
| `LatePaymentRejected` | SRS-ORD-16 | payment, notification |

Mọi sự kiện có cột audit ở trên `implements AuditableEvent` (`common.domain.event`); `audit` tự bỏ qua sự kiện không do nhân viên làm (08-quan-tri SRS-ADM-13).
