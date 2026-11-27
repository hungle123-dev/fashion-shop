# 01. Quy ước chung

Áp dụng cho mọi module. File module chỉ ghi phần **khác** hoặc **thêm** so với đây.

## 1. Cấu trúc repo

```text
/
├── api/
│   └── openapi.yaml           ← hợp đồng API, nguồn sự thật (ADR-011)
├── backend/                   ← Maven, một artifact Spring Boot
│   └── src/main/java/com/fashionshop/
│       ├── ShopApplication.java
│       ├── common/            ← nền dùng chung: domain (shared kernel Java thuần), id, time, web, security, messaging, revalidation, media, html
│       ├── catalog/  inventory/  cart/  ordering/  payment/
│       ├── customer/  staff/  content/  settings/  notification/
│       └── audit/  location/  ← mỗi module chia context con: <module>/<context>/{domain, application, infrastructure}
├── frontend/                  ← pnpm workspace
│   ├── apps/storefront/       ← Next.js, cửa hàng
│   ├── apps/admin/            ← Next.js, quản trị
│   ├── packages/ui/           ← design system
│   └── packages/api-client/   ← kiểu TypeScript sinh từ openapi.yaml
├── infra/
│   ├── docker-compose.yml
│   ├── nginx/
│   └── seed/                  ← dữ liệu mẫu, dữ liệu đơn vị hành chính
└── docs/
```

**SRS-GEN-01.** Cấu trúc bên trong module theo SAD mục 6.4 ([ADR-015](../02-architecture/adr/ADR-015-cau-truc-module-theo-context.md)): module chia **context con**; mỗi context có `domain/{model, valueobject, event, exception}`, `application/{port/driving, port/driven, service, dto}`, `infrastructure/{restapi, persistence, adapter, mapper, event, scheduler, config}`. Module chỉ có một mảng nghiệp vụ vẫn có một context, không có khuôn rút gọn. Gói gốc của module chỉ có `package-info.java` khai `@ApplicationModule(allowedDependencies)`; `application.port.driving`, `application.dto`, `domain.event` của mỗi context là named interface. Quy ước chi tiết ở [12-quy-uoc-code](12-quy-uoc-code.md).

**SRS-GEN-02.** Gói `common` là nền cho mọi module: `common.domain` (shared kernel Java thuần) và hạ tầng (web, bảo mật, đồng hồ, sự kiện, ảnh, lọc HTML). `common` **không được** import gói của module nghiệp vụ nào.

**SRS-GEN-27. Thư viện backend (Spring Boot 4).** Spring Boot 4 tách auto-config theo từng module, nên phải dùng đúng starter:

- Chính: `spring-boot-starter-webmvc` (thay `spring-boot-starter-web` đã deprecated), `-data-jdbc`, `-jdbc`, `-security`, `-validation`, `-actuator`, `-mail`, `-data-redis`.
- Flyway: `spring-boot-starter-flyway` + `flyway-database-postgresql`. **Chỉ thêm `flyway-core` thì Flyway không tự chạy.**
- Spring Session lưu ở Redis: dùng starter Spring Session cho Redis của Boot 4 (tên artifact kiểm khi tạo khung dự án).
- Spring Modulith qua `spring-modulith-bom`, gồm `starter-core`, `starter-jdbc` (bảng sự kiện), `starter-test`.
- ShedLock (SRS-GEN-19): `net.javacrumbs.shedlock:shedlock-spring` + `shedlock-provider-jdbc-template`, bảng `common.shedlock`.
- Test: `spring-boot-starter-test` và test starter riêng cho từng loại test slice (`-webmvc-test`, `-data-jdbc-test`, `-jdbc-test`), `spring-boot-testcontainers`.
- Kiểm tra kiến trúc: `com.tngtech.archunit:archunit-junit6` (Spring Boot 4 dùng JUnit 6).

Phiên bản chính xác chốt khi tạo khung dự án (SAD mục 4). Spring Boot và Spring Modulith phải là cặp tương thích (VD Boot 4.2 đi với Modulith 2.2).

## 2. Quy ước API

| Chủ đề | Quy ước |
|---|---|
| Đường dẫn | Cửa hàng `/api/v1/...`, quản trị `/api/admin/v1/...`, hệ thống ngoài `/api/webhooks/...`. Danh từ số nhiều, chữ thường, gạch nối: `/api/v1/size-charts` |
| Định danh trong URL | Công khai dùng mã nghiệp vụ (mã đơn, mã biến thể, slug). Quản trị dùng UUID |
| JSON | Tên trường `camelCase`. Trường không có giá trị thì **bỏ khỏi** response, không trả `null`, trừ khi `null` mang nghĩa |
| Tham số query | `snake_case`, ví dụ `per_page`, `price_min` |
| Thời gian | ISO 8601 UTC có `Z`: `2026-11-25T03:15:00Z`. Frontend tự đổi sang giờ Việt Nam |
| Tiền | Số nguyên đồng, kiểu `integer` (int64): `"total": 630000`. Không dùng số thực, không gửi chuỗi đã định dạng |
| Enum | `UPPER_SNAKE_CASE`, đúng tên trong BRD: `AWAITING_PAYMENT` |
| Phân trang trang công khai | `page` (bắt đầu từ 1), `per_page` (mặc định 24, tối đa 48). Response có `page`, `perPage`, `totalItems`, `totalPages`, `items` |
| Phân trang quản trị | Như trên, `per_page` tối đa 100. Danh sách biến động tồn kho và nhật ký dùng con trỏ: `cursor`, response có `nextCursor` |
| Kích thước request | Tối đa 1 MB, trừ API tải ảnh (10 MB mỗi file). Xem SRS-GEN-28 |
| Bộ mã | UTF-8. Chuỗi tiếng Việt lưu dạng chuẩn hoá Unicode NFC |

**SRS-GEN-28.** Giới hạn tải ảnh phải đặt ở cả hai nơi:
- Spring: `spring.servlet.multipart.max-file-size=10MB`, `max-request-size=10MB`. Mặc định của Spring là `max-file-size` 1 MB, nên không đặt thì ảnh trên 1 MB bị từ chối.
- Nginx: `client_max_body_size` khoảng `12m` riêng cho đường dẫn tải ảnh, để dư chỗ cho phần mở rộng của multipart (ADR-012).

**SRS-GEN-03.** Mọi response có header `X-Request-Id` (lấy từ request nếu có, không thì sinh mới). Giá trị này xuất hiện trong log và trong lỗi trả về.

**SRS-GEN-04.** API công khai không bao giờ trả thông tin nội bộ: ghi chú nội bộ, người thao tác, dữ liệu thô từ cổng thanh toán, tồn kho thực.

## 3. Lỗi

Mọi lỗi trả về theo **RFC 9457 Problem Details**, `Content-Type: application/problem+json`.

```json
{
  "type": "https://fashionshop.local/errors/insufficient-stock",
  "title": "Không đủ hàng",
  "status": 409,
  "code": "INSUFFICIENT_STOCK",
  "detail": "Một số sản phẩm không còn đủ số lượng.",
  "requestId": "01JD8Z...",
  "errors": [
    { "field": "lines[0].quantity", "code": "INSUFFICIENT_STOCK", "skuId": "…", "available": 1 }
  ]
}
```

- `code` là **mã máy đọc**, ổn định, frontend dựa vào đây để hiển thị. `title`, `detail` tiếng Việt để đọc.
- `errors` chỉ có khi lỗi gắn với trường cụ thể. `field` theo đường dẫn JSON của request.
- Lỗi 500 chỉ trả `code: INTERNAL_ERROR` và `requestId`, không trả stack trace.

### 3.1. Danh mục mã lỗi

| Mã | HTTP | Khi nào |
|---|:-:|---|
| `VALIDATION_FAILED` | 400 | Dữ liệu vào sai định dạng hoặc thiếu. Chi tiết ở `errors` |
| `IDEMPOTENCY_KEY_MISSING` | 400 | API bắt buộc `Idempotency-Key` mà không có |
| `UNAUTHENTICATED` | 401 | Chưa đăng nhập |
| `INVALID_CREDENTIALS` | 401 | Sai email hoặc mật khẩu (thông báo chung, RULE-ACC-06) |
| `TOTP_REQUIRED` | 401 | Quản trị đã qua bước mật khẩu, cần mã TOTP |
| `TOTP_INVALID` | 401 | Mã TOTP sai |
| `CSRF_INVALID` | 403 | Thiếu hoặc sai token CSRF |
| `FORBIDDEN` | 403 | Không có quyền |
| `NOT_FOUND` | 404 | Không có, hoặc không được phép biết là có (US-28 #4) |
| `METHOD_NOT_ALLOWED` | 405 | Gọi sai phương thức HTTP. Có header `Allow` |
| `NOT_ACCEPTABLE` | 406 | Header `Accept` đòi định dạng API không trả được |
| `PAYLOAD_TOO_LARGE` | 413 | Body hoặc tệp tải lên vượt giới hạn (SRS-GEN-28) |
| `UNSUPPORTED_MEDIA_TYPE` | 415 | `Content-Type` của request không được hỗ trợ |
| `INVALID_STATE_TRANSITION` | 409 | Đối tượng không ở trạng thái cho phép thao tác (US-23 #4) |
| `INSUFFICIENT_STOCK` | 409 | Không đủ hàng khi đặt |
| `PRICE_CHANGED` | 409 | Tổng tiền khác với số khách đang xem (RULE-CHK-07). Response có tổng mới |
| `PRODUCT_NOT_PURCHASABLE` | 409 | SKU ngừng bán hoặc không hiển thị |
| `CART_LIMIT_QTY` | 409 | Vượt `CFG-CART-MAX-QTY-PER-SKU` |
| `CART_LIMIT_LINES` | 409 | Vượt `CFG-CART-MAX-LINES` |
| `CART_QTY_EXCEEDS_AVAILABLE` | 409 | Số lượng trong giỏ vượt khả dụng |
| `COD_LIMIT_EXCEEDED` | 409 | Tổng vượt `CFG-PAY-COD-MAX` |
| `TERMS_NOT_ACCEPTED` | 400 | Chưa đồng ý điều khoản |
| `ORDER_NOT_PAYABLE` | 409 | Đơn không còn ở `AWAITING_PAYMENT` hoặc đã quá hạn |
| `SLUG_TAKEN` | 409 | Slug trùng |
| `CATEGORY_CYCLE` | 409 | Đặt danh mục làm con của chính nó hoặc con cháu nó |
| `CATEGORY_NOT_EMPTY` | 409 | Xoá danh mục còn sản phẩm hoặc danh mục con |
| `SIZE_CHART_IN_USE` | 409 | Xoá bảng size đang gắn với sản phẩm |
| `PRODUCT_MISSING_IMAGE` | 409 | Chuyển sang Đang bán khi thiếu ảnh |
| `STOCK_BELOW_RESERVED` | 409 | Đặt tồn kho thực nhỏ hơn số đang giữ |
| `ADDRESS_BOOK_FULL` | 409 | Sổ địa chỉ đủ 10 |
| `LAST_ADMIN` | 409 | Khoá hoặc bỏ vai trò của Quản trị viên cuối cùng |
| `WEAK_PASSWORD` | 400 | Mật khẩu không đạt RULE-ACC-02 |
| `TOKEN_INVALID` | 400 | Link xác thực, đặt lại mật khẩu, lời mời sai, hết hạn hoặc đã dùng |
| `PRECONDITION_FAILED` | 412 | `If-Match` không khớp phiên bản hiện tại (US-30 #5) |
| `PRECONDITION_REQUIRED` | 428 | API sửa dữ liệu quản trị mà thiếu `If-Match` |
| `IDEMPOTENCY_KEY_REUSED` | 422 | Cùng khoá nhưng nội dung request khác |
| `ACCOUNT_LOCKED` | 423 | Tài khoản bị tạm khoá do sai mật khẩu. Có header `Retry-After` |
| `RATE_LIMITED` | 429 | Vượt giới hạn tần suất. Có header `Retry-After` |
| `PAYMENT_GATEWAY_UNAVAILABLE` | 503 | Không tạo được thanh toán vì cổng lỗi. Đơn vẫn giữ nguyên |
| `INTERNAL_ERROR` | 500 | Lỗi không lường trước |

## 4. Xác thực, phiên, CSRF

| Chủ đề | Khách hàng | Quản trị |
|---|---|---|
| Tên miền | Máy dev: `shop.localhost`; demo: tên miền chính | Máy dev: `admin.localhost`; demo: tên miền con `admin.` |
| Cookie phiên | `SHOP_SESSION` | `ADMIN_SESSION` |
| Thuộc tính cookie | `HttpOnly; Secure; SameSite=Lax; Path=/` | `HttpOnly; Secure; SameSite=Strict; Path=/` |
| Lưu phiên | Redis (Spring Session) | Redis (Spring Session), namespace riêng |
| Hết hạn | 14 ngày không hoạt động (SRS-DEC-06) | 30 phút không hoạt động, tối đa 12 giờ kể từ đăng nhập |
| Đăng nhập | Email + mật khẩu | Email + mật khẩu + TOTP |

**SRS-GEN-05.** Khách vãng lai **không** có phiên cho đến khi cần: phiên chỉ được tạo khi đặt hàng (để nhớ đơn vừa đặt, xem 05-ordering) hoặc khi đăng nhập.

**SRS-GEN-06.** Đăng nhập thành công phải đổi mã phiên (chống session fixation). Dữ liệu phiên cũ cần giữ (đơn vừa đặt) được chép sang phiên mới.

**SRS-GEN-07.** CSRF: backend phát token qua cookie `XSRF-TOKEN` (đọc được bằng JavaScript), frontend gửi lại trong header `X-XSRF-TOKEN` cho mọi request `POST`, `PUT`, `PATCH`, `DELETE`. Ngoại lệ duy nhất: `/api/webhooks/**` (xác thực bằng chữ ký).

**SRS-GEN-08.** Dữ liệu lưu trong phiên khách: `customerId` (nếu đã đăng nhập), `recentOrderNumbers` (tối đa 10 mã đơn vừa đặt trong phiên). Phiên quản trị: `staffId`, `roles`, `mfaPassed`, `authenticatedAt`.

**SRS-GEN-09.** Hai realm hoàn toàn tách biệt: phiên khách không gọi được `/api/admin/**` và ngược lại, kể cả khi cùng một người.

## 5. Idempotency

**SRS-GEN-10.** API sau **bắt buộc** header `Idempotency-Key` (UUID do client sinh mỗi lần người dùng bấm, giữ nguyên khi thử lại):

| API | Module |
|---|---|
| `POST /api/v1/orders` | ordering |
| `POST /api/v1/orders/{orderNumber}/payments` | payment |

**SRS-GEN-11.** Bảng trong schema của module:

```sql
CREATE TABLE <schema>.idempotency_record (
  key           uuid        PRIMARY KEY,
  request_hash  char(64)    NOT NULL,          -- SHA-256 của body đã chuẩn hoá + người gọi
  status        varchar(16) NOT NULL CHECK (status IN ('IN_PROGRESS','COMPLETED')),
  http_status   smallint,
  response_body jsonb,
  created_at    timestamptz NOT NULL DEFAULT now()
);
```

Thuật toán (SAD 7.1):

1. Mở giao dịch. Ghi bản ghi `IN_PROGRESS` bằng `INSERT … ON CONFLICT (key) DO NOTHING RETURNING key`. Request cùng khoá đang chạy thì câu này chờ request kia commit hoặc rollback. Nếu không chèn được dòng nào, `SELECT` bản ghi đã có (READ COMMITTED thấy bản đã commit) và xử lý:
   - `request_hash` khác → 422 `IDEMPOTENCY_KEY_REUSED`.
   - `COMPLETED` → trả lại `http_status` và `response_body` đã lưu.
2. Thực hiện nghiệp vụ.
3. Thành công: cập nhật `COMPLETED` cùng response, commit. Lỗi nghiệp vụ (4xx): rollback toàn bộ, kể cả bản ghi, để khách sửa rồi thử lại với cùng khoá.
4. Tác vụ dọn dẹp xoá bản ghi cũ hơn 24 giờ.

**Không** dùng `INSERT` thường rồi bắt lỗi trùng khoá. Trong PostgreSQL, lỗi trùng khoá **huỷ cả giao dịch**: không đọc lại được kết quả cũ và khách nhận 500, đúng ca cần chống trùng. Có test: hai request cùng khoá gửi song song phải nhận cùng một đơn.

"Người gọi" trong `request_hash` là `customerId` nếu đã đăng nhập, ngược lại là chuỗi cố định `guest`. **Không** dùng mã phiên: khách vãng lai chưa có phiên ở request đầu, và phản hồi tạo phiên có thể mất cùng lúc mất mạng, nên lần gửi lại sẽ khác mã phiên và bị báo nhầm `IDEMPOTENCY_KEY_REUSED`. Khoá là UUID ngẫu nhiên 122 bit nên không đoán được; trả lại kết quả cũ cho khách vãng lai cũng thêm mã đơn vào phiên hiện tại (SRS-ORD-09).

## 6. Cập nhật đồng thời

**SRS-GEN-12.** Mọi đối tượng quản trị sửa được (danh mục, sản phẩm, bảng size, banner, trang tĩnh, tài khoản quản trị) có cột `version integer NOT NULL DEFAULT 0`.

- `GET` trả header `ETag: "<version>"`.
- `PUT`/`PATCH`/`DELETE` bắt buộc `If-Match: "<version>"`. Thiếu → 428. Không khớp → 412, kèm bản mới nhất trong body để frontend hiển thị (US-30 #5).
- Lưu thành công thì `version + 1`.

**SRS-GEN-13.** Chuyển trạng thái đơn, thanh toán, tồn kho **không** dùng `If-Match` mà dùng câu cập nhật có điều kiện theo trạng thái hiện tại (`WHERE status = :expected`). Không cập nhật được dòng nào → 409 `INVALID_STATE_TRANSITION`.

## 7. Giới hạn tần suất (NFR-SEC-03)

Bộ đếm cửa sổ trượt trên Redis, khoá theo IP (lấy từ `X-Forwarded-For` do Nginx đặt, **chỉ tin** khi request đến từ Nginx).

**SRS-GEN-29.** Cách lấy IP thật:
- Backend đặt `server.forward-headers-strategy=native`. RemoteIpValve của Tomcat mặc định chỉ tin proxy trong dải IP nội bộ, gồm cả mạng Docker.
- Nginx là lớp ngoài cùng nên **ghi đè** `X-Forwarded-For $remote_addr`, không nối thêm vào giá trị khách gửi.
- Request từ Storefront render phía máy chủ (mạng nội bộ) không tính vào giới hạn theo IP.

| ID | API | Giới hạn |
|---|---|---|
| RL-01 | Đăng nhập khách, quản trị | 10 lần / phút / IP (thêm khoá tài khoản theo RULE-ACC-05) |
| RL-02 | Đăng ký | 5 lần / giờ / IP |
| RL-03 | Quên mật khẩu, gửi lại email xác thực | 5 lần / giờ / IP và 3 lần / giờ / email |
| RL-04 | Tra cứu đơn | 10 lần / 15 phút / IP. Sau 5 lần sai liên tiếp từ một IP: chờ 15 phút (US-22 #3) |
| RL-05 | Đặt hàng | 10 lần / phút / IP |
| RL-06 | Tạo thanh toán | 10 lần / phút / đơn |
| RL-07 | Mọi API công khai khác | 300 request / phút / IP |

Vượt giới hạn → 429 `RATE_LIMITED`, header `Retry-After` tính bằng giây.

## 8. Kiểu dữ liệu

| Kiểu | Quy ước | Kiểm tra |
|---|---|---|
| Định danh | UUID v7, sinh ở ứng dụng | |
| Tiền | `bigint` đồng, kiểu `Money` ở code. Không âm trừ khi ghi rõ | |
| Thời gian | `timestamptz` UTC | |
| Ngày theo giờ Việt Nam | Tính bằng múi giờ `Asia/Ho_Chi_Minh` (ví dụ ngày trong mã đơn) | |
| Email | Lưu dạng `trim` + chữ thường | Tối đa 254 ký tự, đúng cú pháp RFC 5322 rút gọn |
| Số điện thoại | Lưu E.164 `+84912345678`. Hiển thị `0912 345 678` | Chấp nhận `0912 345 678`, `0912345678`, `+84912345678`, `84912345678` (bỏ khoảng trắng, dấu chấm, gạch). Sau chuẩn hoá phải là di động Việt Nam: `+84` + đầu số `3`, `5`, `7`, `8`, `9` + 8 chữ số (US-14 #4) |
| Họ tên | | 2 – 100 ký tự, không toàn khoảng trắng |
| Địa chỉ chi tiết | | 5 – 200 ký tự |
| Slug | Chữ thường không dấu, số, gạch nối; sinh từ tên bằng cách bỏ dấu (`đ` → `d`) | 1 – 120 ký tự, regex `^[a-z0-9]+(-[a-z0-9]+)*$` |
| Văn bản tự do | Bỏ khoảng trắng đầu cuối | Giới hạn ghi ở từng trường |

## 9. Cấu hình nghiệp vụ

Lưu trong module `settings`, module khác đọc qua `SettingQueryUseCase` của `settings.setting` (cache trong bộ nhớ 30 giây ở adapter lưu trữ của `settings`, xoá khi ghi; SRS 12 mục 15).

| Mã | Kiểu | Mặc định | Hợp lệ | Dùng ở |
|---|---|---|---|---|
| `CFG-INV-LOW-STOCK` | số nguyên | 3 | 0 – 100 | inventory |
| `CFG-CART-MAX-QTY-PER-SKU` | số nguyên | 5 | 1 – 99 | cart, ordering |
| `CFG-CART-MAX-LINES` | số nguyên | 20 | 1 – 100 | cart, ordering |
| `CFG-CART-GUEST-TTL-DAYS` | số nguyên | 30 | 1 – 365 | cart |
| `CFG-SHIP-STANDARD-FEE` | tiền | 30.000 | 0 – 10.000.000 | ordering |
| `CFG-SHIP-FREE-THRESHOLD` | tiền | 1.000.000 | 0 – 1.000.000.000 | ordering |
| `CFG-SHIP-ETA-MIN-DAYS` | số nguyên | 2 | 1 – 60 | ordering (SRS-ADD-03) |
| `CFG-SHIP-ETA-MAX-DAYS` | số nguyên | 5 | 1 – 60, ≥ MIN | ordering (SRS-ADD-03) |
| `CFG-PAY-COD-MAX` | tiền | 5.000.000 | 0 – 1.000.000.000 | ordering |
| `CFG-PAY-ONLINE-HOLD-MINUTES` | số nguyên | 15 | 5 – 120 | ordering |

**SRS-GEN-14.** Đơn lưu lại các giá trị cấu hình đã dùng (phí ship, ngưỡng miễn phí) trong ảnh chụp đơn. Đổi cấu hình không làm thay đổi đơn đã đặt (US-43 #2).

## 10. Sự kiện giữa module

**SRS-GEN-15.** Sự kiện là `record` Java bất biến trong gói `<module>.<context>.domain.event`, `implements common.domain.event.DomainEvent`, tên ở thì quá khứ (`OrderPlaced`). Mọi sự kiện có:

| Trường | Ý nghĩa |
|---|---|
| `eventId` | UUID v7, dùng để chống xử lý trùng |
| `occurredAt` | Thời điểm |
| `actor` | `{ type: CUSTOMER \| STAFF \| SYSTEM \| GATEWAY, id? }`. Bắt buộc với mọi sự kiện (`DomainEvent.actor()`, SRS 12 mục 2.5) |

Nếu module nghe nằm **phía được phụ thuộc** (module phát đã phụ thuộc nó), module nghe không được import sự kiện của module phát (vòng phụ thuộc kiểu). Module phát **tự chuyển tiếp**: nghe chính sự kiện của mình rồi gọi use case của module kia (SRS-DEC-11, [SRS 12 mục 10.2](12-quy-uoc-code.md#102-sự-kiện-ngược-chiều-phụ-thuộc-srs-code-31)). Áp dụng cho `PaymentSucceeded` và `StockStatusChanged`.

**SRS-GEN-16.** Aggregate ghi sự kiện (`registerEvent`), service phát bằng `DomainEventPublisher` (hiện thực bằng `ApplicationEventPublisher`) **bên trong** giao dịch của use case. Người nghe dùng `@ApplicationModuleListener` (chạy bất đồng bộ, sau commit, trong giao dịch riêng), trừ ngoại lệ cùng giao dịch trong một module ở SRS 12 SRS-CODE-21.

**SRS-GEN-17.** Người nghe phải idempotent: chạy lại cùng `eventId` không đổi kết quả. Cách làm: kiểm tra trạng thái trước khi đổi (máy trạng thái), hoặc ràng buộc duy nhất theo `eventId`.

**SRS-GEN-18.** Gửi lại sự kiện dùng mô hình trạng thái của Spring Modulith 2.x (ADR-005):

- `spring.modulith.events.republish-outstanding-events-on-restart=false` (mặc định; không bật khi chạy nhiều bản backend).
- `spring.modulith.events.staleness.published=2m`, `.processing=10m`, `.resubmitted=10m`. Sự kiện kẹt quá thời hạn bị đánh dấu `FAILED`, kể cả sự kiện mất khỏi hàng đợi khi tắt máy. Thêm `spring.task.execution.shutdown.await-termination=true`.
- Tác vụ `EventRepublishJob` (JOB-04) chạy mỗi 1 phút, gọi `FailedEventPublications.resubmit(ResubmissionOptions…withMinAge(2 phút))`. Chỉ gửi lại sự kiện **đã thất bại**, không gửi lại sự kiện đang chờ trong hàng đợi.
- `spring.modulith.events.resubmission.abandon-after-attempts=10`: sau 10 lần thất bại thì thôi gửi, ghi log `ERROR`, tăng metric `events_stuck_total`, chờ người vận hành xử lý.
- Sự kiện đã hoàn tất: `spring.modulith.events.completion-mode=ARCHIVE` (chuyển sang bảng `event_publication_archive`), JOB-08 xoá dòng của bảng archive cũ hơn 7 ngày.

Đã kiểm với Spring Modulith 2.2: các property trên có trong `spring-modulith-events-core` (`ResubmissionProperties` cho `resubmission.*`, không có trong metadata nên IDE có thể gạch vàng). Modulith **không** tự gửi lại: chỉ JOB-04 gửi lại. Bảng `event_publication`, `event_publication_archive` do Flyway tạo trong schema `common` (`spring.modulith.events.jdbc.schema-initialization.enabled=false`, `spring.modulith.events.jdbc.schema=common`), DDL chép từ `org/springframework/modulith/events/jdbc/schemas/v2/schema-postgresql.sql` và `schema-postgresql-archive.sql` trong jar `spring-modulith-events-jdbc` 2.2. Cấu hình đầy đủ ở `backend/src/main/resources/application.yml`.

## 11. Tác vụ nền

| ID | Tác vụ | Module | Lịch | Cách khoá |
|---|---|---|---|---|
| JOB-01 | Huỷ đơn quá hạn thanh toán | ordering | Mỗi 20 giây | `FOR UPDATE SKIP LOCKED` theo dòng |
| JOB-02 | Đối soát thanh toán `PENDING`, `EXPIRED` | payment | Mỗi 2 phút | `FOR UPDATE SKIP LOCKED` |
| JOB-03 | Gửi yêu cầu hoàn tiền `REFUND_PENDING` | payment | Mỗi 1 phút | `FOR UPDATE SKIP LOCKED` |
| JOB-04 | Gửi lại sự kiện chưa hoàn tất | common (`common.messaging`) | Mỗi 1 phút | ShedLock |
| JOB-05 | Xoá giỏ khách vãng lai hết hạn | cart | 03:00 hằng ngày | ShedLock |
| JOB-06 | Xoá bản ghi idempotency > 24 giờ, token hết hạn | ordering, payment, customer, staff | 03:30 hằng ngày | ShedLock |
| JOB-07 | Xoá ảnh tải lên chưa gắn > 24 giờ (SRS-GEN-25) | common (`common.media`) | 04:00 hằng ngày | ShedLock |
| JOB-08 | Xoá sự kiện đã lưu trữ > 7 ngày (SRS-GEN-18) | common (`common.messaging`) | 04:30 hằng ngày | ShedLock |

**SRS-GEN-19.** Tác vụ phải chạy đúng khi có nhiều bản backend cùng chạy. Tác vụ xử lý từng dòng dùng `SKIP LOCKED`; tác vụ dọn dẹp dùng ShedLock (bảng `common.shedlock`).

## 12. Log và quan sát (tối thiểu cho MVP)

**SRS-GEN-20.** Log dạng JSON một dòng, có `timestamp`, `level`, `logger`, `message`, `requestId`, `traceId`, và nếu có: `orderNumber`, `paymentId`, `customerId`, `staffId`.

**SRS-GEN-21.** **Không** ghi vào log: mật khẩu, token, mã TOTP, cookie, header `Authorization`, số điện thoại và địa chỉ đầy đủ. Email chỉ ghi dạng che `a***@mail.com`.

**SRS-GEN-22.** Actuator chỉ mở `health` và `prometheus` trong mạng nội bộ, không qua Nginx.

## 13. Header bảo mật

Nginx đặt cho mọi response HTML, **kể cả trang lỗi**: mỗi dòng dùng `add_header … always;`, đặt trong một file `include` dùng chung và include ở mọi `location`. `add_header` khai trong một `location` sẽ xoá hết khai báo ở cấp trên (ADR-012).

| Header | Giá trị |
|---|---|
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains` |
| `Content-Security-Policy` | `default-src 'self'; img-src 'self' data: <cdn ảnh>; script-src 'self' 'nonce-…' <analytics khi đã đồng ý>; frame-ancestors 'none'; base-uri 'self'; form-action 'self' <cổng thanh toán>` |
| `X-Content-Type-Options` | `nosniff` |
| `Referrer-Policy` | `strict-origin-when-cross-origin` |
| `Permissions-Policy` | `camera=(), microphone=(), geolocation=()` |

## 14. Ảnh tải lên, lọc HTML, làm mới cache Storefront

**SRS-GEN-25.** Tải ảnh là năng lực hạ tầng dùng chung, nằm ở `common.media` (không phải module nghiệp vụ):

- `POST /api/admin/v1/uploads/images` (phiên quản trị có `CATALOG_MANAGE` hoặc `CONTENT_MANAGE`): kiểm tra và xử lý ảnh theo 02-catalog SRS-CAT-17, ghi bảng `common.media_upload (id, storage_key, width, height, attached_at, created_at)`, trả `uploadId`.
- Module nghiệp vụ (catalog, content) gọi `MediaStore.attach(uploadId)` trong giao dịch lưu dữ liệu của mình, từ `infrastructure.adapter` (qua port `driven` của context). `common.media` định nghĩa interface và hiện thực.
- JOB-07 xoá ảnh có `attached_at IS NULL` cũ hơn 24 giờ.

**SRS-GEN-26.** Lọc HTML (mô tả sản phẩm, trang tĩnh) dùng chung `common.html.HtmlSanitizer` với chính sách ở 08-quan-tri SRS-ADM-12, để catalog không phụ thuộc content.

**SRS-GEN-30.** Làm mới cache Storefront (10-frontend SRS-FE-05) là năng lực hạ tầng dùng chung:

- `common.domain.event.CacheTagsChanged` là interface `Set<String> cacheTags()`. Sự kiện nào làm trang Storefront cũ thì `implements` nó (VD `CategoryChanged`, `ProductChanged`, `BannerChanged`).
- `common.revalidation` nghe `CacheTagsChanged` bằng `@ApplicationModuleListener` (sau commit, có gửi lại) và gọi `POST /internal/revalidate` của Storefront. Lỗi mạng thì ném lỗi để được gửi lại (SRS-GEN-18).
- Nhờ vậy `common` chỉ biết interface của chính nó, không phụ thuộc module nghiệp vụ (SRS-GEN-02), và không context nào phải dùng sự kiện của context khác để báo làm mới cache.

## 15. Migration

**SRS-GEN-23.** Flyway, mỗi module một thư mục `db/migration/<module>`, tên file `V<yyyyMMddHHmm>__<mô_tả>.sql`. Migration đã chạy không được sửa. Mỗi module một schema database cùng tên module. Migration đầu tiên của mỗi module tạo schema của nó (`CREATE SCHEMA IF NOT EXISTS <module>`). Riêng schema `common` do Flyway tự tạo (`spring.flyway.default-schema=common`, `create-schemas` mặc định `true`) và chứa bảng lịch sử Flyway, `event_publication`, `event_publication_archive`, `shedlock` (DDL của ShedLock cho PostgreSQL), `media_upload` (thêm khi làm lát ảnh). (Toàn bộ migration đã được xoá ngày 27/11/2026 để làm lại cùng code. Migration cũ đã chạy trên volume Docker local và CI, nên lần làm lại **không dùng lại số phiên bản cũ** (`202611271445`, `202611271800`, …): mọi migration mới có thời điểm sau ngày xoá, và trước khi chạy bản mới phải xoá volume database local (`docker compose down -v`, người dùng tự chạy). Luật "không sửa" áp từ migration đầu tiên của lần làm lại.)

**SRS-GEN-24.** Ứng dụng dùng role database `app` có quyền trên schema của mọi module, **trừ** `audit` chỉ có `INSERT`, `SELECT` (RULE-ADM-04). Migration chạy bằng role `migrator` riêng. **MVP trên máy dev** dùng chung một user (`DB_USER` trong `infra/.env`) cho cả hai việc; tách role khi chuẩn bị bản demo, lúc đó thêm `spring.flyway.user`, `spring.flyway.password` và migration `GRANT`.
