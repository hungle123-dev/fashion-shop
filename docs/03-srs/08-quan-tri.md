# 08. Quản trị: tài khoản, phân quyền, cấu hình, nội dung, nhật ký

User story: US-41 – US-45 · Quy tắc: RULE-ADM-01 – 04, BRD mục 8.9 · Module: `staff`, `settings`, `content`, `audit`

## 1. Vai trò và quyền

**SRS-ADM-01.** Quyền theo bảng 8.9 BRD. Code kiểm tra **quyền**, không kiểm tra vai trò. Một tài khoản có thể có nhiều vai trò (RULE-ADM-01), quyền là hợp của các vai trò.

| Quyền | Quản trị viên `ADMIN` | Quản lý sản phẩm `CATALOG_MANAGER` | Nhân viên xử lý đơn `ORDER_OPERATOR` |
|---|:-:|:-:|:-:|
| `CATALOG_VIEW` | ✅ | ✅ | ✅ |
| `CATALOG_MANAGE` | ✅ | ✅ | |
| `INVENTORY_VIEW` | ✅ | ✅ | ✅ |
| `INVENTORY_ADJUST` | ✅ | ✅ | |
| `CONTENT_MANAGE` | ✅ | ✅ | |
| `ORDER_VIEW` | ✅ | ✅ | ✅ |
| `ORDER_PROCESS` | ✅ | | ✅ |
| `REFUND_MANAGE` | ✅ | | ✅ |
| `SETTINGS_MANAGE` | ✅ | | |
| `STAFF_MANAGE` | ✅ | | |
| `AUDIT_VIEW` | ✅ | | |

**SRS-ADM-02.** Kiểm tra quyền ở **use case** phía backend (`@PreAuthorize("hasAuthority('ORDER_PROCESS')")` trên phương thức của service trong `application`), không dựa vào việc ẩn nút (US-44 #2, NFR-SEC-05). Test kiến trúc (ArchUnit) bắt buộc mọi use case quản trị có chú thích quyền. Thiếu quyền → 403 `FORBIDDEN`.

**SRS-ADM-03.** Vai trò của người đang đăng nhập được đọc lại từ database mỗi request (cache 10 giây), nên bỏ vai trò có hiệu lực gần như ngay.

## 2. Tài khoản quản trị (`staff`)

```sql
CREATE SCHEMA staff;

CREATE TABLE staff.staff_user (
  id                uuid         PRIMARY KEY,
  email             varchar(254) NOT NULL UNIQUE,
  full_name         varchar(100) NOT NULL,
  password_hash     varchar(200),                    -- null đến khi nhận lời mời
  totp_secret_enc   bytea,                           -- AES-256-GCM, khoá từ biến môi trường
  totp_enabled_at   timestamptz,
  totp_last_step    bigint,                          -- chống dùng lại mã vừa dùng
  status            varchar(8)   NOT NULL CHECK (status IN ('INVITED','ACTIVE','LOCKED')),
  last_login_at     timestamptz,
  version           integer      NOT NULL DEFAULT 0,
  created_at        timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE staff.staff_role (
  staff_id uuid        NOT NULL REFERENCES staff.staff_user(id),
  role     varchar(16) NOT NULL CHECK (role IN ('ADMIN','CATALOG_MANAGER','ORDER_OPERATOR')),
  PRIMARY KEY (staff_id, role)
);

CREATE TABLE staff.invitation (
  token_hash char(64)    PRIMARY KEY,
  staff_id   uuid        NOT NULL REFERENCES staff.staff_user(id),
  expires_at timestamptz NOT NULL,                   -- 72 giờ
  used_at    timestamptz
);

CREATE TABLE staff.recovery_code (
  staff_id  uuid     NOT NULL REFERENCES staff.staff_user(id),
  code_hash char(64) NOT NULL,
  used_at   timestamptz,
  PRIMARY KEY (staff_id, code_hash)
);
```

### 2.1. Đăng nhập (RULE-ADM-02)

| Bước | API | Kết quả |
|---|---|---|
| 1 | `POST /api/admin/v1/auth/login` `{ email, password }` | Đúng → 401 `TOTP_REQUIRED`, phiên ở trạng thái `mfaPassed = false` (chỉ gọi được bước 2) |
| 2 | `POST /api/admin/v1/auth/totp` `{ code }` hoặc `{ recoveryCode }` | Đúng → đổi mã phiên, `mfaPassed = true`, trả thông tin người dùng và quyền |
| | `GET /api/admin/v1/me` | Thông tin người đang đăng nhập và danh sách quyền (cho frontend ẩn hiện menu) |
| | `POST /api/admin/v1/auth/logout` | Huỷ phiên |

**SRS-ADM-04.** TOTP theo RFC 6238: SHA-1, 6 chữ số, bước 30 giây, chấp nhận lệch ±1 bước. Mã của bước đã dùng (`totp_last_step`) không dùng lại được. Sai mật khẩu hoặc sai TOTP đều tính vào khoá tạm như khách (5 lần / 15 phút, SRS-ACC-06, khoá Redis riêng `admin_login_fail:`). Tài khoản `INVITED`, `LOCKED` → 401 `INVALID_CREDENTIALS`.

**SRS-ADM-05.** Mã khôi phục: 10 mã, mỗi mã 10 ký tự, hiện **một lần** khi cài TOTP, lưu SHA-256, dùng một lần.

### 2.2. Mời và kích hoạt (US-44 #1)

| API | Quyền | Mô tả |
|---|---|---|
| `GET /api/admin/v1/staff` | `STAFF_MANAGE` | Danh sách: email, tên, vai trò, trạng thái, lần đăng nhập cuối |
| `POST /api/admin/v1/staff` | `STAFF_MANAGE` | `{ email, fullName, roles }` → tạo `INVITED`, token mời 72 giờ, phát `StaffInvited` |
| `POST /api/admin/v1/staff/{id}/invitation` | `STAFF_MANAGE` | Gửi lại lời mời (vô hiệu token cũ) |
| `PUT /api/admin/v1/staff/{id}/roles` | `STAFF_MANAGE` | `{ roles }`, `If-Match` |
| `PUT /api/admin/v1/staff/{id}/status` | `STAFF_MANAGE` | `{ "status": "LOCKED" \| "ACTIVE" }`, `If-Match` |
| `POST /api/admin/v1/auth/invitations/accept` | công khai | `{ token, password }` → đặt mật khẩu, mở phiên tạm chỉ cho bước cài TOTP |
| `POST /api/admin/v1/auth/totp-enrollment` | phiên tạm | Trả `otpauthUri` (frontend vẽ mã QR) |
| `POST /api/admin/v1/auth/totp-enrollment/confirm` | phiên tạm | `{ code }` đúng → `ACTIVE`, trả 10 mã khôi phục, mở phiên đầy đủ |

**SRS-ADM-06.** Chưa cài TOTP thì không làm được gì khác (bắt buộc, US-44 #1). Mật khẩu theo SRS-ACC-01.

**SRS-ADM-07. Quản trị viên cuối cùng** (RULE-ADM-03, US-44 #3): trước khi khoá một tài khoản hoặc bỏ vai trò `ADMIN`, khoá các dòng `staff_role` có `role = 'ADMIN'` (`FOR UPDATE`) và đếm số tài khoản `ACTIVE` có `ADMIN` sau thay đổi. Bằng 0 → 409 `LAST_ADMIN`.

**SRS-ADM-08.** Khoá tài khoản → huỷ mọi phiên của người đó ngay (US-44 #4), theo cách ở SRS-ACC-12.

**SRS-ADM-09. Quản trị viên đầu tiên.** Khi khởi động mà chưa có tài khoản quản trị nào và có biến `ADMIN_BOOTSTRAP_EMAIL`: tạo tài khoản `INVITED` vai trò `ADMIN`, ghi link mời vào log **một lần** (chỉ khi chạy cục bộ) hoặc gửi email.

## 3. Cấu hình (`settings`, US-43)

```sql
CREATE SCHEMA settings;
CREATE TABLE settings.setting (
  code        varchar(40)  PRIMARY KEY,
  value       varchar(40)  NOT NULL,
  updated_by  uuid,
  updated_at  timestamptz  NOT NULL DEFAULT now(),
  version     integer      NOT NULL DEFAULT 0
);
```

Định nghĩa (kiểu, mặc định, khoảng hợp lệ, mô tả tiếng Việt) nằm trong code, theo bảng ở 01-quy-uoc-chung mục 9. Migration đầu tiên chèn giá trị mặc định.

| API | Quyền | Mô tả |
|---|---|---|
| `GET /api/admin/v1/settings` | `SETTINGS_MANAGE` | Mọi `CFG-`: mã, mô tả, kiểu, giá trị, mặc định, khoảng hợp lệ, người sửa cuối (US-43 #1) |
| `PUT /api/admin/v1/settings/{code}` | `SETTINGS_MANAGE` | `{ "value": 800000 }`, `If-Match` |

**SRS-ADM-10.** Sai kiểu, ngoài khoảng, âm → 400 `VALIDATION_FAILED` (US-43 #3). Lưu thành công phát `SettingChanged(code, oldValue, newValue)` → `audit` (US-43 #4) và xoá cache cấu hình (SRS-GEN-14 đảm bảo đơn cũ không đổi, US-43 #2).

## 4. Nội dung (`content`)

```sql
CREATE SCHEMA content;

CREATE TABLE content.banner (
  id                uuid         PRIMARY KEY,
  title             varchar(80)  NOT NULL,
  description       varchar(200),
  desktop_image_key varchar(300) NOT NULL,     -- tỉ lệ 16:6, cạnh dài ≥ 1920 px
  mobile_image_key  varchar(300) NOT NULL,     -- tỉ lệ 4:5, cạnh ngắn ≥ 800 px
  image_alt         varchar(200) NOT NULL,
  link_url          varchar(300) NOT NULL,     -- đường dẫn nội bộ bắt đầu bằng "/" hoặc URL https
  sort_order        integer      NOT NULL,
  starts_at         timestamptz  NOT NULL,
  ends_at           timestamptz,
  active            boolean      NOT NULL DEFAULT true,
  version           integer      NOT NULL DEFAULT 0,
  CONSTRAINT window_ok CHECK (ends_at IS NULL OR ends_at > starts_at)
);

CREATE TABLE content.page (
  id              uuid         PRIMARY KEY,
  title           varchar(120) NOT NULL,
  slug            varchar(120) NOT NULL UNIQUE,
  content_html    text         NOT NULL,       -- đã lọc theo SRS-ADM-12
  seo_description varchar(160),
  status          varchar(10)  NOT NULL CHECK (status IN ('DRAFT','PUBLISHED')),
  published_at    timestamptz,
  version         integer      NOT NULL DEFAULT 0,
  updated_at      timestamptz  NOT NULL DEFAULT now()
);
```

| API | Quyền | Mô tả |
|---|---|---|
| `GET /api/v1/banners` | công khai | Banner `active` và `starts_at ≤ now < ends_at` (hoặc không có `ends_at`), theo `sort_order` (US-41 #1) |
| `GET /api/v1/pages/{slug}` | công khai | Chỉ `PUBLISHED`; còn lại 404 (US-42 #3) |
| `GET/POST /api/admin/v1/banners`, `PUT/DELETE /api/admin/v1/banners/{id}` | `CONTENT_MANAGE` | CRUD |
| `PUT /api/admin/v1/banners/order` | `CONTENT_MANAGE` | `{ "ids": [ … ] }` theo thứ tự mới (US-41 #2) |
| `GET/POST /api/admin/v1/pages`, `PUT/DELETE /api/admin/v1/pages/{id}` | `CONTENT_MANAGE` | CRUD, đổi trạng thái qua trường `status` |

**SRS-ADM-11.** Lưu banner gọi `MediaStore.attach` cho hai ảnh (SRS-GEN-25). Lưu banner, trang tĩnh → phát `BannerChanged`, `PageChanged` (implements `CacheTagsChanged`, 01 SRS-GEN-30) để làm mới cache Storefront (`home`, `page:<id>`, `sitemap`). Trang chủ còn có thời hạn cache 60 giây để banner tự hiện, tự ẩn theo lịch. Cả hai đảm bảo thay đổi hiện trong 1 phút (US-41 #3).

**SRS-ADM-12. Lọc HTML** (US-42 #2, NFR-SEC-04). Hiện thực ở `common.html.HtmlSanitizer` (SRS-GEN-26), dùng cho cả trang tĩnh và mô tả sản phẩm. Dùng OWASP Java HTML Sanitizer, lọc **khi lưu**. Chỉ giữ:

| Thẻ | Thuộc tính |
|---|---|
| `p`, `br`, `h2`, `h3`, `h4`, `strong`, `em`, `u`, `s`, `blockquote`, `ul`, `ol`, `li`, `hr` | không |
| `a` | `href` (chỉ `https:`, `mailto:`, đường dẫn bắt đầu bằng `/`); tự thêm `rel="noopener nofollow"` cho link ngoài |
| `img` | `src` (chỉ ảnh trên lưu trữ của hệ thống), `alt` (bắt buộc), `width`, `height` |
| `table`, `thead`, `tbody`, `tr`, `th`, `td` | không |

Mọi thứ khác bị bỏ: `script`, `style`, `iframe`, thuộc tính `on*`, `style`, `javascript:`. Trang quản trị dùng trình soạn thảo (Tiptap) chỉ cho tạo các thẻ trên.

## 5. Nhật ký thao tác (`audit`, US-45)

```sql
CREATE SCHEMA audit;
CREATE TABLE audit.audit_entry (
  id           uuid         PRIMARY KEY,
  occurred_at  timestamptz  NOT NULL,
  actor_type   varchar(8)   NOT NULL,
  actor_id     uuid,
  actor_name   varchar(100),
  action       varchar(40)  NOT NULL,      -- PRODUCT_UPDATED, ORDER_CANCELLED, SETTING_CHANGED, ...
  entity_type  varchar(30)  NOT NULL,
  entity_id    varchar(60)  NOT NULL,
  entity_label varchar(200),               -- tên sản phẩm, mã đơn... để đọc nhanh
  changes      jsonb,                      -- { "field": { "before": …, "after": … } }
  request_id   varchar(40),
  source_event_id uuid UNIQUE              -- chống ghi trùng khi sự kiện được gửi lại
);
CREATE INDEX ON audit.audit_entry (occurred_at DESC);
CREATE INDEX ON audit.audit_entry (actor_id, occurred_at DESC);
CREATE INDEX ON audit.audit_entry (entity_type, entity_id);
```

**SRS-ADM-13.** Sự kiện cần ghi nhật ký hiện thực interface `AuditableEvent` (trong `common.domain.event`): `actor`, `action`, `entityType`, `entityId`, `entityLabel`, `changes`. `audit` nghe interface này, ghi một dòng, bỏ qua nếu `source_event_id` đã có (US-45 #1). **Chỉ ghi khi `actor.type = STAFF`** (thao tác của nhân viên, kể cả đăng nhập thất bại với `actor.id` rỗng); sự kiện cùng loại do khách, hệ thống, cổng thanh toán gây ra thì bỏ qua. Nhờ vậy một sự kiện như `OrderCancelled` implements `AuditableEvent` một lần, không phải tách loại theo người làm.

**SRS-ADM-14.** Phải ghi: mọi thao tác sửa dữ liệu trên trang quản trị ở các module catalog, inventory, ordering (thao tác của nhân viên), payment (hoàn thủ công, xử lý cần kiểm tra), content, settings, staff; cộng đăng nhập quản trị thành công và thất bại (sự kiện `StaffSignedIn`, `StaffSignInFailed` của `staff`, implements `AuditableEvent`). `changes` chỉ gồm trường thay đổi; **che** trường nhạy cảm (`passwordHash`, `totpSecret`, token).

**SRS-ADM-15.** `GET /api/admin/v1/audit?actor_id=&entity_type=&from=&to=&cursor=` (quyền `AUDIT_VIEW`, US-45 #2). Không có API sửa, xoá; role database của ứng dụng không có quyền `UPDATE`, `DELETE` trên schema `audit` (US-45 #3, SRS-GEN-24).

## 6. Sự kiện phát ra

| Sự kiện | Module | Người nghe |
|---|---|---|
| `StaffInvited` | staff | notification (email mời) |
| `StaffInvited`, `StaffInvitationAccepted`, `StaffRolesChanged`, `StaffLocked`, `StaffUnlocked`, `StaffTotpReset`, `StaffSignedIn`, `StaffSignInFailed` (implements `AuditableEvent`) | staff | audit |
| `SettingChanged(code, oldValue, newValue)` (implements `AuditableEvent`) | settings | audit |
| `BannerChanged`, `PageChanged` (implements `AuditableEvent`, `CacheTagsChanged`) | content | audit, `common.revalidation` |
