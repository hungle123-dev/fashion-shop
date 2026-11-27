# 07. Customer: tài khoản khách hàng

User story: US-13, US-15, US-24 – US-28 · Quy tắc: RULE-ACC-01 – 09 · ADR: [ADR-007](../02-architecture/adr/ADR-007-xac-thuc-bang-phien.md)

## 1. Dữ liệu

```sql
CREATE SCHEMA customer;

CREATE TABLE customer.customer (
  id                uuid         PRIMARY KEY,
  email             varchar(254) NOT NULL UNIQUE,       -- chữ thường (RULE-ACC-01)
  password_hash     varchar(200) NOT NULL,              -- Argon2id
  full_name         varchar(100) NOT NULL,
  phone             varchar(16),                        -- E.164
  email_verified_at timestamptz,
  created_at        timestamptz  NOT NULL DEFAULT now(),
  updated_at        timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE customer.account_token (
  id           uuid        PRIMARY KEY,
  customer_id  uuid        NOT NULL REFERENCES customer.customer(id) ON DELETE CASCADE,
  type         varchar(16) NOT NULL CHECK (type IN ('VERIFY_EMAIL','RESET_PASSWORD')),
  token_hash   char(64)    NOT NULL UNIQUE,     -- SHA-256 của token
  expires_at   timestamptz NOT NULL,
  used_at      timestamptz,
  created_at   timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE customer.address (
  id            uuid         PRIMARY KEY,
  customer_id   uuid         NOT NULL REFERENCES customer.customer(id) ON DELETE CASCADE,
  full_name     varchar(100) NOT NULL,
  phone         varchar(16)  NOT NULL,
  province_code varchar(10)  NOT NULL,
  ward_code     varchar(10)  NOT NULL,
  address_line  varchar(200) NOT NULL,
  is_default    boolean      NOT NULL DEFAULT false,
  created_at    timestamptz  NOT NULL DEFAULT now(),
  updated_at    timestamptz  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX one_default_address ON customer.address (customer_id) WHERE is_default;
```

## 2. Mật khẩu và token

**SRS-ACC-01. Mật khẩu** (RULE-ACC-02, NFR-SEC-02): 8 – 128 ký tự (đếm theo ký tự Unicode), không nằm trong danh sách mật khẩu phổ biến (so sánh không phân biệt hoa thường). Danh sách: 10.000 mật khẩu phổ biến nhất của bộ SecLists, cộng danh sách tiếng Việt tự soạn (`matkhau`, `123456789a`…), nằm ở `backend/src/main/resources/security/common-passwords.txt`. Không đạt → 400 `WEAK_PASSWORD`, `detail` nói lý do (US-24 #3). Băm bằng Argon2id (`Argon2PasswordEncoder` của Spring Security 7, tham số mặc định). Encoder này cần thư viện **BouncyCastle** (`org.bouncycastle:bcprov-jdk18on`); thiếu thì lỗi khi chạy. Bọc trong `DelegatingPasswordEncoder` để sau này đổi thuật toán mà không phải bắt khách đặt lại mật khẩu.

**SRS-ACC-02. Token** (RULE-ACC-04): 32 byte ngẫu nhiên, base64url, gửi trong link email. Database chỉ lưu SHA-256. Xác thực email hết hạn sau 24 giờ; đặt lại mật khẩu sau 30 phút. Dùng xong đặt `used_at`, không dùng lại được. Tạo token mới cùng loại thì vô hiệu các token cũ chưa dùng.

> Token gốc nằm trong sự kiện gửi cho `notification`, nên cũng nằm trong bảng sự kiện của Spring Modulith đến khi bị dọn (tối đa 7 ngày, SRS-GEN-18). Chấp nhận được vì token hết hạn sau 30 phút hoặc 24 giờ.

## 3. API

| API | Cần đăng nhập | Giới hạn | US |
|---|:-:|---|---|
| `POST /api/v1/auth/register` | | RL-02 | 24 |
| `POST /api/v1/auth/email-verifications` | | RL-07 | 24 #4, #5 |
| `POST /api/v1/auth/email-verification-requests` | | RL-03 | 24 #5 |
| `POST /api/v1/auth/login` | | RL-01 | 25 |
| `POST /api/v1/auth/logout` | ✅ | | 25 #4 |
| `POST /api/v1/auth/password-reset-requests` | | RL-03 | 26 #1 |
| `POST /api/v1/auth/password-resets` | | RL-07 | 26 #2, #3 |
| `GET /api/v1/me`, `PUT /api/v1/me` | ✅ | | 27 #1 |
| `PUT /api/v1/me/password` | ✅ | RL-01 | 27 #5 |
| `GET/POST /api/v1/me/addresses`, `PUT/DELETE /api/v1/me/addresses/{id}`, `PUT /api/v1/me/addresses/{id}/default` | ✅ | | 15, 27 |

### 3.1. Đăng ký

Request `{ "email": "…", "password": "…", "fullName": "…" }`.

**SRS-ACC-03.** Luôn trả **202** với cùng nội dung "Vui lòng kiểm tra email để hoàn tất đăng ký", dù email đã có tài khoản hay chưa (RULE-ACC-06, US-24 #2). Lỗi định dạng và `WEAK_PASSWORD` vẫn trả 400 vì không lộ thông tin tài khoản.

- Email chưa có: tạo tài khoản, tạo token `VERIFY_EMAIL`, phát `CustomerRegistered` (email xác thực).
- Email đã có: không đổi gì, phát `RegistrationAttemptedOnExistingEmail` (email "Email này đã có tài khoản", SRS-ADD-01).
- Kiểm tra mật khẩu **trước** khi tra email, và luôn băm mật khẩu kể cả khi email đã có, để thời gian phản hồi hai trường hợp như nhau.

**SRS-ACC-04 (SRS-DEC-09).** Đăng ký **không** tự đăng nhập. Lý do: US-24 #1 muốn tự đăng nhập, nhưng nếu chỉ email mới được đăng nhập thì kẻ dò email nhìn trạng thái đăng nhập là biết email nào đã có tài khoản, trái RULE-ACC-06 và US-24 #2. Khách đăng nhập ngay sau đó được (RULE-ACC-03 cho đăng nhập khi chưa xác thực). Cần sửa US-24 #1 khi duyệt SRS.

### 3.2. Xác thực email

`POST /api/v1/auth/email-verifications` `{ "token": "…" }`

**SRS-ACC-05.** Token hợp lệ: đặt `email_verified_at`, `used_at` → 200 (US-24 #4). Hết hạn → 400 `TOKEN_INVALID` với `"reason": "EXPIRED"` để frontend hiện nút gửi lại (US-24 #5). Sai hoặc đã dùng → 400 `TOKEN_INVALID`, `"reason": "INVALID"`. Đã xác thực từ trước → 200.

`POST /api/v1/auth/email-verification-requests` `{ "email": "…" }`: luôn 202. Có tài khoản chưa xác thực thì tạo token mới và gửi lại.

### 3.3. Đăng nhập, đăng xuất

Request `{ "email": "…", "password": "…" }`.

**SRS-ACC-06. Khoá tạm** (RULE-ACC-05, US-25 #3): bộ đếm Redis theo email đã chuẩn hoá, khoá `login_fail:<email>`, hết hạn 15 phút kể từ lần sai **đầu tiên** trong cửa sổ. Đạt 5 lần sai → đặt `login_lock:<email>` 15 phút. Trong thời gian khoá, mọi lần đăng nhập (kể cả đúng mật khẩu) → 423 `ACCOUNT_LOCKED`, `Retry-After` = số giây còn lại. Áp dụng cho **mọi** email, có tài khoản hay không, để không lộ tài khoản.

**SRS-ACC-07.** Sai email hoặc sai mật khẩu → cùng 401 `INVALID_CREDENTIALS` (US-25 #2). Email không tồn tại vẫn chạy so sánh băm với một hash giả để thời gian phản hồi như nhau.

**SRS-ACC-08. Đăng nhập thành công:**

1. Xoá bộ đếm sai.
2. Đổi mã phiên, giữ `recentOrderNumbers` (SRS-GEN-06); lưu `customerId`.
3. Gọi `MergeGuestCartUseCase` của cart (04-cart SRS-CART-07), xoá cookie `cart_token`.
4. Trả `{ "customer": { "email", "fullName", "emailVerified" }, "cartNotices": [ … ] }`. Frontend tự quay về trang trước đó (US-25 #1).

**SRS-ACC-09. Đăng xuất:** huỷ phiên, xoá cookie phiên và `cart_token` (US-25 #4, US-13 #3).

### 3.4. Quên và đặt lại mật khẩu

**SRS-ACC-10.** `password-reset-requests` `{ "email": "…" }`: luôn 202, "Nếu email tồn tại, bạn sẽ nhận được hướng dẫn" (US-26 #1). Có tài khoản → token `RESET_PASSWORD`, phát `PasswordResetRequested`.

**SRS-ACC-11.** `password-resets` `{ "token": "…", "newPassword": "…" }`: token hợp lệ → đổi mật khẩu, đánh dấu token đã dùng, **huỷ mọi phiên** của khách (RULE-ACC-08), xoá khoá tạm đăng nhập, phát `PasswordChanged` (US-26 #2). Token sai, hết hạn, đã dùng → 400 `TOKEN_INVALID` (US-26 #3).

**SRS-ACC-12.** Huỷ phiên theo khách: dùng chỉ mục theo tên người dùng của Spring Session (`FindByIndexNameSessionRepository`), tên người dùng = `customerId`.

### 3.5. Hồ sơ

`GET /api/v1/me` → `{ "email", "fullName", "phone", "emailVerified" }`. `PUT /api/v1/me` `{ "fullName", "phone" }` (US-27 #1). Email không đổi được trong MVP.

**SRS-ACC-13. Đổi mật khẩu** `PUT /api/v1/me/password` `{ "currentPassword", "newPassword" }`: mật khẩu cũ sai → **400** `VALIDATION_FAILED` ở trường `currentPassword` (không dùng 401 vì frontend hiểu 401 là phiên đã hết), có tính vào bộ đếm SRS-ACC-06. Thành công: huỷ mọi phiên **khác** phiên hiện tại, phát `PasswordChanged` (US-27 #5, RULE-ACC-08).

### 3.6. Sổ địa chỉ

Địa chỉ: `{ "fullName", "phone", "provinceCode", "wardCode", "addressLine" }`, kiểm tra như checkout (01-quy-uoc-chung mục 8; phường thuộc tỉnh qua `DivisionQueryUseCase` của `location.division`). Response có thêm `provinceName`, `wardName`, `isDefault`.

**SRS-ACC-14.**

- Tối đa 10 địa chỉ. Thêm cái thứ 11 → 409 `ADDRESS_BOOK_FULL` (US-27 #2, RULE-ACC-09).
- Địa chỉ đầu tiên tự là mặc định. Đặt mặc định mới thì bỏ mặc định cũ trong cùng giao dịch (US-27 #3).
- Xoá địa chỉ mặc định: địa chỉ cập nhật gần nhất còn lại thành mặc định.
- Sửa, xoá địa chỉ không ảnh hưởng đơn cũ vì đơn lưu ảnh chụp (US-27 #4).
- Lưu địa chỉ từ checkout (US-15 #2): frontend gọi `POST /api/v1/me/addresses` sau khi đặt hàng thành công (SRS-DEC-08). Sổ đầy thì bỏ qua, không báo lỗi lên trang xác nhận.

## 4. Use case cho module khác

Không có. `ordering` lấy `customerId`, email và trạng thái xác thực email từ `SessionPrincipal` của request hiện tại.

**SRS-ACC-15.** `common.security` định nghĩa interface `CustomerPrincipalLoader`; `customer` hiện thực nó trong `customer.account.infrastructure.adapter` (đọc từ bảng `customer`, cache trong request). Nhờ đảo phụ thuộc, `common` không import `customer`. `emailVerified` luôn đọc mới mỗi request, nên xác thực email ở tab khác có hiệu lực ngay.

## 5. Sự kiện phát ra

| Sự kiện | Dữ liệu | Người nghe |
|---|---|---|
| `CustomerRegistered` | email, fullName, verifyToken | notification |
| `RegistrationAttemptedOnExistingEmail` | email | notification (SRS-ADD-01) |
| `EmailVerificationRequested` | email, verifyToken | notification |
| `PasswordResetRequested` | email, resetToken | notification |
| `PasswordChanged` | email | notification |
