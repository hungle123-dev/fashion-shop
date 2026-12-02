# SAD: Kiến trúc giải pháp (MVP)

| Mục | Nội dung |
|---|---|
| Tài liệu | Solution Architecture Document (SAD) |
| Phiên bản | 0.7 |
| Trạng thái | **Đã duyệt 27/11/2026.** Bản 0.7 (mục 6, khuôn A1A) duyệt 27/11/2026. ADR-001 đến ADR-015 đã chấp nhận (ADR-002 bị ADR-015 thay thế), xem [danh sách ADR](adr/README.md) |
| Đầu vào | [BRD](../01-ba/BRD.md), [User story](../01-ba/user-stories.md), [Discovery brief](../00-discovery/02-discovery-brief.md) |
| Quyết định | [ADR](adr/README.md) |
| Cập nhật | 27/11/2026 (0.7) |

| Bản | Thay đổi |
|---|---|
| 0.1 | Bản đầu |
| 0.7 | Cấu trúc trong module theo khuôn A1A (SRS-DEC-17, ADR-015 thay ADR-002): module chia context con, mỗi context có `domain`, `application`, `infrastructure`; `shared` + `platform` gộp thành `common`; sự kiện ngược chiều phụ thuộc do phía phát chuyển tiếp (SRS-DEC-11 sửa). Không đổi module hay phụ thuộc. Thay `CatalogContentChanged`, `ContentChanged` bằng interface `CacheTagsChanged` (listener ở `common`, SRS-GEN-30); `audit` nghe interface `AuditableEvent`; thêm bảng `allowedDependencies` (6.2) |
| 0.6 | Sửa chữ cho khớp SRS, không đổi thiết kế: thêm sự kiện nội bộ `CatalogContentChanged`, `ContentChanged` vào bảng 6.3 và luồng 7.3 (thay cho `ProductChanged`, vốn là sự kiện gửi `audit`); bảng cache 10.3 ghi đúng trang danh mục render mỗi request, chỉ cache dữ liệu API; mục 6.4 ghi domain không phụ thuộc "thư viện lưu trữ" thay cho "JPA" (ADR-014) |
| 0.5 | Khi viết quy ước code (SRS 12), đã duyệt 26/11/2026: phụ thuộc tính theo **kiểu**, kể cả kiểu sự kiện, nên bỏ hai vòng `ordering ↔ payment`, `catalog ↔ inventory` bằng interface phía nghe (mục 6.2, 6.3, SRS-DEC-11); gói `api` là named interface (mục 6.4, SRS-DEC-12) |
| 0.4 | Rà soát kỹ thuật 26/11/2026 (đối chiếu source và tài liệu chính thức): ghi khoá idempotency bằng `INSERT … ON CONFLICT DO NOTHING` (mục 7.1); JUnit 6 / `archunit-junit6` (mục 4, 10.5); cột `stock_version` (mục 8.2); Argon2 cần BouncyCastle, header Nginx `always` (mục 10.2); thêm OPEN-6 |
| 0.3 | Khi viết SRS: thêm phụ thuộc `inventory → catalog`, `inventory → settings`, `notification → ordering`; thêm sự kiện `SkuCreated`, `StockStatusChanged`; bỏ `CustomerEmailVerified` (lịch sử đơn truy vấn theo email đã xác thực); chốt OPEN-3 bằng ADR-014 |
| 0.2 | Sau rà soát: tạo thanh toán gọi đồng bộ, thêm bảng 7.2.1 xử lý `OrderCancelled`, ghi khoá idempotency trước tiên, thêm module `location`, sự kiện `OrderCreated`, `LatePaymentRejected`. COD không tạo `Payment`. Đổi `size` thành `per_page`, đổi đường làm mới cache, đổi mã mục tiêu chất lượng thành `QG-` |

Cấu trúc tài liệu dựa theo arc42, sơ đồ theo mô hình C4 (ngữ cảnh → container → thành phần).

---

## Mục lục

1. [Mục tiêu chất lượng](#1-mục-tiêu-chất-lượng)
2. [Ràng buộc](#2-ràng-buộc)
3. [Ngữ cảnh hệ thống](#3-ngữ-cảnh-hệ-thống)
4. [Chiến lược giải pháp](#4-chiến-lược-giải-pháp)
5. [Container](#5-container)
6. [Module backend](#6-module-backend)
7. [Các luồng chạy chính](#7-các-luồng-chạy-chính)
8. [Dữ liệu](#8-dữ-liệu)
9. [Triển khai](#9-triển-khai)
10. [Vấn đề xuyên suốt](#10-vấn-đề-xuyên-suốt)
11. [Kịch bản chất lượng](#11-kịch-bản-chất-lượng)
12. [Rủi ro và nợ kỹ thuật](#12-rủi-ro-và-nợ-kỹ-thuật)
13. [Truy vết](#13-truy-vết)
14. [Việc còn mở](#14-việc-còn-mở)

---

## 1. Mục tiêu chất lượng

Xếp theo thứ tự ưu tiên. Khi hai mục tiêu xung đột, mục tiêu đứng trước thắng. Mã `QG-` (quality goal) khác với câu hỏi `Q1`–`Q7` của Discovery brief.

| # | Mục tiêu | Ý nghĩa cụ thể | Yêu cầu nguồn |
|---|---|---|---|
| QG-1 | **Đúng đắn của tiền và hàng** | Không bán quá tồn kho, không mất hay trùng đơn, không mất tiền của khách | NFR-REL-01, NFR-REL-02, RULE-PAY-05 – 10 |
| QG-2 | **Dễ thay đổi** | Thêm module, thay nhà cung cấp mà không sửa lõi. Ranh giới được kiểm tra tự động | NFR-MNT-01, NFR-MNT-02 |
| QG-3 | **Bảo mật** | Bảo vệ tài khoản, dữ liệu khách, trang quản trị | NFR-SEC-01 – 05, NFR-PRI-01, 02 |
| QG-4 | **Hiệu năng và scale** | Trang đọc nhanh, chịu tải cao, mở rộng theo chiều ngang | NFR-PERF-01 – 04 |
| QG-5 | **SEO và trải nghiệm** | HTML đầy đủ từ máy chủ, Core Web Vitals tốt, truy cập được | NFR-SEO-01, NFR-PERF-03, NFR-A11Y-01 |
| QG-6 | **Vận hành được bởi một người** | Chạy bằng một lệnh, ít thành phần, chi phí thấp | NFR-OPS-01, CON-01 |

QG-6 là lý do kiến trúc **không** bắt đầu bằng microservices hay Kubernetes.

---

## 2. Ràng buộc

| ID | Ràng buộc | Nguồn |
|---|---|---|
| TC-01 | Frontend dùng Next.js vì SEO | Discovery K6 |
| TC-02 | Backend dùng Java theo DDD, Hexagonal, Clean Architecture | Discovery K6 |
| TC-03 | Một người phát triển và vận hành | CON-01 |
| TC-04 | Chỉ dùng môi trường thử của cổng thanh toán | CON-02 |
| TC-05 | Toàn bộ hệ thống chạy được trên một máy cá nhân | NFR-OPS-01 |
| TC-06 | Ưu tiên công nghệ mã nguồn mở, chạy được bằng Docker | Chi phí thấp |

---

## 3. Ngữ cảnh hệ thống

```mermaid
flowchart LR
    KH([Khách hàng<br/>trình duyệt])
    QT([Nhân viên quản trị<br/>trình duyệt])
    BOT([Bot công cụ tìm kiếm])

    SYS[[Hệ thống Shop]]

    PAY[(Cổng thanh toán<br/>môi trường thử)]
    MAIL[(Dịch vụ email)]
    AN[(Dịch vụ đo lường<br/>web analytics)]

    KH -->|Xem, mua, tra cứu| SYS
    QT -->|Quản lý sản phẩm, đơn, nội dung| SYS
    BOT -->|Đọc trang, sitemap| SYS
    SYS -->|Tạo thanh toán, hoàn tiền, truy vấn| PAY
    PAY -->|Thông báo kết quả, có chữ ký| SYS
    KH -->|Nhập thông tin thanh toán| PAY
    SYS -->|Gửi email giao dịch| MAIL
    KH -.->|Sự kiện, khi đã đồng ý cookie| AN
```

| Hệ thống ngoài | Giao tiếp | Ghi chú |
|---|---|---|
| Cổng thanh toán | HTTPS, chuyển hướng trình duyệt + thông báo từ máy chủ (IPN/webhook) | Đề xuất VNPay sandbox, xem [ADR-009](adr/ADR-009-cong-thanh-toan.md) |
| Dịch vụ email | SMTP hoặc API | Máy cá nhân dùng Mailpit để xem email |
| Web analytics | Script trên trình duyệt | Chỉ nạp sau khi khách đồng ý (US-48) |

---

## 4. Chiến lược giải pháp

| Vấn đề | Lựa chọn | ADR |
|---|---|---|
| Cách chia hệ thống | **Modular monolith**: một ứng dụng backend, chia module theo bounded context | [ADR-001](adr/ADR-001-modular-monolith.md) |
| Cấu trúc trong module | **Hexagonal**: domain không phụ thuộc framework. Ranh giới kiểm tra bằng Spring Modulith và ArchUnit | [ADR-015](adr/ADR-015-cau-truc-module-theo-context.md) |
| Lưu trữ | **PostgreSQL**, mỗi module một schema riêng | [ADR-003](adr/ADR-003-postgresql-schema-theo-module.md) |
| Chống bán quá | **Cập nhật có điều kiện** trong một giao dịch database | [ADR-004](adr/ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md) |
| Sự kiện giữa module, email không mất | **Transactional outbox** bằng bảng lưu sự kiện của Spring Modulith. Chưa dùng message broker | [ADR-005](adr/ADR-005-outbox-chua-dung-broker.md) |
| Chống tạo trùng | **Idempotency key** cho thao tác tạo đơn và xử lý thông báo thanh toán | [ADR-006](adr/ADR-006-idempotency.md) |
| Xác thực | **Phiên phía máy chủ** lưu ở Redis, cookie HttpOnly. Khách và quản trị tách biệt, quản trị bắt buộc TOTP | [ADR-007](adr/ADR-007-xac-thuc-bang-phien.md) |
| Frontend | **Hai ứng dụng Next.js** (cửa hàng, quản trị) dùng chung design system. Trang danh mục, sản phẩm render phía máy chủ có cache | [ADR-008](adr/ADR-008-frontend-nextjs.md) |
| Thanh toán | **Port thanh toán** với adapter VNPay sandbox và adapter giả lập để test | [ADR-009](adr/ADR-009-cong-thanh-toan.md) |
| Tìm kiếm | MVP dùng **PostgreSQL** (bỏ dấu, trigram). Chặng 3 chuyển sang **OpenSearch** | [ADR-010](adr/ADR-010-tim-kiem.md) |
| Giao tiếp FE – BE | **REST + OpenAPI viết trước** | [ADR-011](adr/ADR-011-rest-openapi.md) |
| Điểm vào | **Nginx** làm reverse proxy, cửa hàng và API **cùng origin** | [ADR-012](adr/ADR-012-nginx-cung-origin.md) |
| Triển khai | Máy cá nhân: Docker Compose. Demo: một máy chủ ảo chạy Docker Compose | [ADR-013](adr/ADR-013-trien-khai.md) |

### Công nghệ dự kiến

Phiên bản chính xác được chốt khi tạo khung dự án, chọn bản ổn định mới nhất tại thời điểm đó.

| Lớp | Công nghệ |
|---|---|
| Backend | Java 25 (LTS), Spring Boot 4, Spring Modulith, Spring Security, Spring Session, Spring Data JDBC (ADR-014), Flyway, Maven |
| Frontend | Next.js (App Router), React, TypeScript, Tailwind CSS, TanStack Query cho phần chạy trên trình duyệt |
| Dữ liệu | PostgreSQL, Redis |
| Lưu ảnh | Lưu trữ tương thích S3 (MinIO ở máy cá nhân) |
| Hạ tầng | Docker, Docker Compose, Nginx |
| Test | JUnit 6 (Jupiter, theo Spring Boot 4), Testcontainers, ArchUnit (`archunit-junit6`), Spring Modulith test, Vitest, Playwright, k6 |
| CI | GitHub Actions |
| Quan sát (chặng 3) | OpenTelemetry, Prometheus, Grafana, Loki, Tempo |

---

## 5. Container

```mermaid
flowchart TB
    subgraph Client[Trình duyệt]
        B1[Khách hàng]
        B2[Nhân viên quản trị]
    end

    NGX[Nginx<br/>reverse proxy, TLS, nén, cache tĩnh]

    subgraph Apps[Ứng dụng]
        SF[Storefront<br/>Next.js<br/>SSR, ISR]
        AD[Admin<br/>Next.js<br/>chạy chủ yếu trên trình duyệt]
        API[Backend API<br/>Spring Boot<br/>modular monolith]
    end

    subgraph Data[Dữ liệu]
        PG[(PostgreSQL)]
        RD[(Redis<br/>phiên, giới hạn tần suất, cache)]
        S3[(Lưu trữ ảnh<br/>S3 / MinIO)]
    end

    PAY[(Cổng thanh toán)]
    MAIL[(Email)]

    B1 -->|shop.local/*| NGX
    B2 -->|admin.shop.local/*| NGX
    NGX -->|/ trang| SF
    NGX -->|/api/*| API
    NGX -->|admin: trang| AD
    NGX -->|admin: /api/admin/*| API
    SF -->|Gọi API công khai khi render phía máy chủ| API
    API --> PG
    API --> RD
    API --> S3
    SF -->|Tối ưu ảnh| S3
    API -->|Báo làm mới cache trang<br/>mạng nội bộ| SF
    API <--> PAY
    API --> MAIL
```

| Container | Trách nhiệm | Không làm |
|---|---|---|
| **Nginx** | TLS, định tuyến theo đường dẫn và tên miền, nén, cache file tĩnh, giới hạn kích thước request | Logic nghiệp vụ |
| **Storefront** | Render trang công khai (trang chủ, danh mục, sản phẩm, trang tĩnh) phía máy chủ cho SEO. Giỏ, checkout, tài khoản chạy trên trình duyệt và gọi `/api` trực tiếp | Không giữ dữ liệu nghiệp vụ, không tính tiền |
| **Admin** | Giao diện quản trị, gọi `/api/admin` | Không cần SEO |
| **Backend API** | Mọi logic nghiệp vụ, xác thực, phân quyền, tác vụ hẹn giờ, gọi hệ thống ngoài | |
| **PostgreSQL** | Nguồn dữ liệu chính, bảng sự kiện outbox | |
| **Redis** | Phiên đăng nhập, bộ đếm giới hạn tần suất, cache đọc (chặng 3) | Không là nguồn dữ liệu chính |
| **S3 / MinIO** | Ảnh gốc sản phẩm và banner | |

**Vì sao Storefront không tự gọi database:** mọi quy tắc nằm một chỗ ở backend, frontend chỉ hiển thị. Thêm kênh mới (ví dụ app di động) chỉ cần dùng lại cùng API.

---

## 6. Module backend

### 6.1. Danh sách module

| Module | Trách nhiệm | Aggregate chính | Mức DDD |
|---|---|---|---|
| `catalog` | Danh mục, mẫu, biến thể màu, SKU (thông tin), bảng size, giá, slug, chuyển hướng URL, tìm kiếm | `Category`, `Product` | Vừa phải |
| `inventory` | Tồn kho thực, đang giữ, giữ và nhả hàng, biến động tồn kho | `StockItem` (theo SKU) | **Đầy đủ** |
| `cart` | Giỏ hàng khách vãng lai và tài khoản, gộp giỏ | `Cart` | Vừa phải |
| `ordering` | Đặt hàng, vòng đời đơn, ảnh chụp đơn, tính phí ship, mã đơn, tình trạng thu tiền COD | `Order` | **Đầy đủ** |
| `payment` | Thanh toán online, hoàn tiền, xử lý thông báo từ cổng, đối soát | `Payment` (chứa `Refund`) | **Đầy đủ** |
| `location` | Danh mục đơn vị hành chính 2 cấp (tỉnh → phường/xã), chỉ đọc, nạp từ file dữ liệu có phiên bản | `Province`, `Ward` | Dữ liệu tham chiếu |
| `customer` | Tài khoản khách, xác thực email, mật khẩu, sổ địa chỉ | `Customer` | Vừa phải |
| `staff` | Tài khoản quản trị, vai trò, TOTP | `StaffUser` | Vừa phải |
| `content` | Banner, trang tĩnh | `Banner`, `Page` | CRUD đơn giản |
| `settings` | Giá trị cấu hình `CFG-` | `Setting` | CRUD đơn giản |
| `notification` | Dựng và gửi email theo sự kiện, chống gửi trùng | `EmailMessage` | Đơn giản |
| `audit` | Ghi nhật ký thao tác quản trị, chỉ thêm, không sửa | `AuditEntry` | Đơn giản |
| `common` | Nền dùng chung. `common.domain` là shared kernel Java thuần: `Money` (VND), `Email`, `PhoneNumber`, `Actor`, khuôn aggregate, sự kiện, lỗi. Các gói còn lại là hạ tầng: web, bảo mật, đồng hồ, sự kiện, ảnh, lọc HTML | | Không phải module nghiệp vụ. `common.domain` giữ thật nhỏ |

"Mức DDD" theo nguyên tắc ở Discovery R8: chỉ dùng mô hình domain đầy đủ ở nơi có nghiệp vụ phức tạp.

Hai quyết định mô hình hoá cần ghi rõ:

- **COD không tạo `Payment`.** Theo glossary BRD, `Payment` là một lần khách trả tiền qua cổng. Với COD, `Order` tự giữ tình trạng thu tiền và chuyển sang "đã thu" khi đơn `DELIVERED` (RULE-ORD-09).
- **`Refund` nằm trong aggregate `Payment`.** Trạng thái hoàn tiền trên `Payment` (`REFUND_PENDING`, `REFUNDED`, `REFUND_FAILED`, mục 6.4 BRD) được suy ra từ `Refund` mới nhất. Mọi thay đổi đi qua `Payment` nên không thể hoàn hai lần (US-40 #4).

### 6.2. Phụ thuộc giữa các module

```mermaid
flowchart LR
    cart --> catalog
    cart --> inventory
    cart --> settings
    inventory --> catalog
    inventory --> settings
    notification --> ordering
    ordering --> catalog
    ordering --> inventory
    ordering --> settings
    ordering --> location
    customer --> location
    customer --> cart
    payment --> ordering

    catalog -. sự kiện .-> inventory
    inventory -. sự kiện .-> catalog
    ordering -. sự kiện .-> cart
    ordering -. sự kiện .-> payment
    payment -. sự kiện .-> ordering
    ordering -. sự kiện .-> notification
    payment -. sự kiện .-> notification
    customer -. sự kiện .-> notification
    staff -. sự kiện .-> notification
```

- **Mũi tên liền:** gọi đồng bộ qua use case công khai của module (interface trong `application.port.driving` của một context, mục 6.4).
- **Mũi tên đứt:** sự kiện domain qua outbox, xử lý sau khi giao dịch gốc đã commit.
- **Không có vòng phụ thuộc đồng bộ.** `payment` gọi đồng bộ `ordering` để đọc đơn (trạng thái, tổng tiền, hạn thanh toán) khi tạo thanh toán. Chiều ngược lại, `ordering` chỉ nói với `payment` bằng sự kiện.
- **Không có vòng phụ thuộc kiểu, kể cả qua sự kiện** (SRS-DEC-11). Spring Modulith tính phụ thuộc theo kiểu: listener nhận sự kiện của module `X` là phụ thuộc `X`, và `ApplicationModules.verify()` báo vòng (maintainer xác nhận ở [issue #1981](https://github.com/spring-projects/spring-modulith/issues/1981)). Hai mũi tên đứt đi ngược chiều mũi tên liền (`payment → ordering`, `inventory → catalog`) vì vậy do **phía phát chuyển tiếp**: `payment` nghe chính `PaymentSucceeded` rồi gọi use case của `ordering`; `inventory` nghe chính `StockStatusChanged` rồi gọi use case của `catalog`. Vẫn chạy sau commit, giao dịch riêng, có gửi lại; phụ thuộc kiểu chỉ còn `payment → ordering` và `inventory → catalog`. Cách làm ở [SRS 12 mục 10.2](../03-srs/12-quy-uoc-code.md#102-sự-kiện-ngược-chiều-phụ-thuộc-srs-code-31).
- `customer --> cart`: khi đăng nhập, `customer` gọi `cart` để gộp giỏ (RULE-CART-06).
- Thông tin khách (địa chỉ đã lưu) do frontend lấy từ `customer` rồi gửi kèm lệnh đặt hàng, nên `ordering` không phụ thuộc `customer`. Đơn lưu ảnh chụp địa chỉ (RULE-ORD-08).
- `audit` không vẽ trên sơ đồ: **mọi module có thao tác quản trị** (catalog, inventory, ordering, payment, content, settings, staff) phát sự kiện `implements AuditableEvent` (interface ở `common.domain.event`). `audit` chỉ nghe interface đó, nên không phụ thuộc module nào. Làm mới cache Storefront cũng theo cách này (`CacheTagsChanged`, listener ở `common`).

**Khai báo `allowedDependencies`** (SRS 12 SRS-CODE-04). Modulith tính phụ thuộc theo kiểu, nên module **nghe** sự kiện của module khác cũng phụ thuộc module đó: mũi tên đứt `X -.-> Y` nghĩa là `Y` khai `X`, trừ hai sự kiện do phía phát chuyển tiếp. Bảng này là nguồn cho `package-info.java` và tham số `--deps` của script:

| Module | Gọi đồng bộ | Nghe sự kiện của | `allowedDependencies` |
|---|---|---|---|
| `catalog` | | | `common` |
| `inventory` | catalog, settings | catalog (`SkuCreated`) | `common`, `catalog :: *`, `settings :: *` |
| `cart` | catalog, inventory, settings | ordering (`OrderCreated`) | `common`, `catalog :: *`, `inventory :: *`, `settings :: *`, `ordering :: *` |
| `ordering` | catalog, inventory, settings, location | | `common`, `catalog :: *`, `inventory :: *`, `settings :: *`, `location :: *` |
| `payment` | ordering | ordering (`OrderCancelled`, `OrderReturned`, `LatePaymentRejected`) | `common`, `ordering :: *` |
| `location` | | | `common` |
| `customer` | location, cart | | `common`, `location :: *`, `cart :: *` |
| `staff` | | | `common` |
| `content` | | | `common` |
| `settings` | | | `common` |
| `notification` | ordering | ordering, payment, customer, staff | `common`, `ordering :: *`, `payment :: *`, `customer :: *`, `staff :: *` |
| `audit` | | `AuditableEvent` (ở `common`) | `common` |

Đã kiểm: bảng không có vòng (`cart → ordering` không vòng vì `ordering` không phụ thuộc `cart`).

### 6.3. Sự kiện domain

| Sự kiện | Phát bởi | Ai nghe | Để làm gì |
|---|---|---|---|
| `OrderCreated` | ordering | cart | Xoá các món đã đặt khỏi giỏ (US-20 #3) |
| `OrderPlaced` | ordering | notification | Phát mỗi khi đơn **vào** `PLACED`: đặt COD, thanh toán online thành công, hoặc khôi phục do thanh toán muộn. Email xác nhận đơn (mục 8.10 BRD) |
| `OrderCancelled` | ordering | payment, notification | Kèm trạng thái trước khi huỷ và lý do. Payment xử lý theo bảng 7.2.1. Email huỷ đơn |
| `OrderShipped`, `OrderDelivered` | ordering | notification | Email |
| `OrderReturned` | ordering | payment | Hoàn tiền nếu đã trả online (RULE-ORD-06) |
| `LatePaymentRejected` | ordering | payment, notification | Thanh toán đến muộn nhưng không khôi phục được đơn. Payment hoàn tiền (RULE-PAY-08); email báo khách (N-11) |
| `PaymentSucceeded` | payment | ordering | Chuyển đơn sang `PLACED`, hoặc thử khôi phục đơn đã huỷ (RULE-PAY-08). **Không** phát cho thanh toán trùng: payment tự hoàn tiền (RULE-PAY-10). Payment tự nghe rồi gọi use case của ordering (phía phát chuyển tiếp, SRS-DEC-11) |
| `DuplicatePaymentRefunding` | payment | notification | Email báo thanh toán trùng đang được hoàn |
| `RefundSucceeded` | payment | notification | Email hoàn tiền |
| `CustomerRegistered`, `RegistrationAttemptedOnExistingEmail`, `EmailVerificationRequested`, `PasswordResetRequested`, `PasswordChanged` | customer | notification | Email tài khoản |
| `SkuCreated` | catalog | inventory | Tạo dòng tồn kho 0 cho SKU mới |
| `StockStatusChanged` | inventory | catalog | SKU chuyển giữa còn hàng và hết hàng: cập nhật bảng đọc lọc size, làm mới cache trang. Inventory tự nghe rồi gọi use case của catalog (phía phát chuyển tiếp, SRS-DEC-11) |
| `StaffInvited` | staff | notification | Email mời quản trị |
| Mọi sự kiện `implements CacheTagsChanged` (VD `CategoryChanged`, `ProductChanged`, `ListingStockChanged`, `BannerChanged`, `PageChanged`) | catalog, content | `common` | Sau commit, gọi Storefront làm mới cache theo tag (luồng 7.3, SRS-FE-05, SRS-GEN-30). Listener chỉ biết interface ở `common.domain.event`, nên `common` không phụ thuộc module nào |
| Mọi sự kiện `implements AuditableEvent` (thao tác quản trị, kèm người thực hiện; VD `CategoryChanged`, `ProductChanged`, `OrderConfirmed`, `StockAdjusted`, `ManualRefundRecorded`, `StaffSignedIn`) | catalog, inventory, ordering, payment, content, settings, staff | audit | Ghi nhật ký (SRS-ADM-13, 14). Danh sách đầy đủ ở mục "Sự kiện phát ra" của từng SRS module |

### 6.4. Cấu trúc bên trong một module (Hexagonal)

Theo khuôn của dự án tham khảo A1A (SRS-DEC-17, [ADR-015](adr/ADR-015-cau-truc-module-theo-context.md)). Module chia thành **context con**, mỗi context là một hình lục giác đủ ba tầng:

```text
ordering/                     ← module (bounded context ở mục 6.1)
├── package-info.java             (khai báo module, phụ thuộc cho phép)
└── order/                    ← context con, quanh aggregate Order
    ├── domain/               ← Java thuần, không phụ thuộc Spring, thư viện lưu trữ
    │   ├── model/                (Order: aggregate root, giữ luật chuyển trạng thái; OrderStatus; ShippingFeePolicy)
    │   ├── valueobject/          (OrderId, OrderNumber, Viewer)
    │   ├── event/                (OrderPlaced, OrderCancelled, ...)  ← context khác được nghe
    │   └── exception/            (OrderNotFoundException, InvalidOrderTransitionException, ...)
    ├── application/
    │   ├── port/driving/     ← use case: PlaceOrder, CancelOrder, ConfirmOrderPayment, ...  ← context khác được gọi
    │   ├── port/driven/      ← OrderRepositoryPort, OrderReadPort, StockPort, ProductPort, ShippingSettingsPort
    │   ├── service/          ← hiện thực use case, quản lý giao dịch
    │   └── dto/              ← lệnh, kết quả  ← context khác được dùng
    └── infrastructure/
        ├── restapi/          ← REST controller, DTO request/response
        ├── persistence/      ← bản ghi bảng, Spring Data repository
        ├── adapter/          ← hiện thực port driven: lưu trữ, gọi catalog, inventory, settings
        ├── mapper/           ← bản ghi ↔ domain
        ├── event/            ← listener: nghe sự kiện của context khác, hoặc chuyển tiếp sự kiện của chính mình (SRS-DEC-11)
        ├── scheduler/        ← tác vụ huỷ đơn quá hạn
        └── config/           ← @ConfigurationProperties của adapter
```

`common` là nền dùng chung cho mọi module: `common.domain` (shared kernel Java thuần) và các khối hạ tầng `id`, `time`, `web`, `security`, `messaging`, `revalidation`, `media`, `html` (SRS 12 mục 2.4).

**Quy tắc phụ thuộc** (được test tự động, [ADR-015](adr/ADR-015-cau-truc-module-theo-context.md)):

1. `domain` không phụ thuộc `application`, `infrastructure`.
2. `application` không phụ thuộc `infrastructure`.
3. `domain` của một context không dùng gì của context khác.
4. Gọi sang context khác (cùng hay khác module) chỉ qua `application.port.driving` và `application.dto` của bên kia, từ `infrastructure` của bên gọi.
5. Ngoài luật 4, `infrastructure` chỉ được nghe `domain.event` của context khác.
6. `domain` chỉ dùng thư viện chuẩn Java, `org.jspecify` và `common.domain`.
7. `common` không phụ thuộc module nghiệp vụ; `common.domain` là Java thuần.

Spring Modulith mặc định chỉ cho module khác dùng **gói gốc** của module. Vì vậy ba gói `application.port.driving`, `application.dto`, `domain.event` của mỗi context được đánh dấu `@NamedInterface`, và mỗi module khai phụ thuộc tường minh dạng `"inventory :: *"` trong `@ApplicationModule(allowedDependencies)`. `common` là module mở (`OPEN`). Modulith kiểm cấp module, ArchUnit kiểm cấp context. Quy ước code chi tiết cho từng tầng ở [SRS 12](../03-srs/12-quy-uoc-code.md).

---

## 7. Các luồng chạy chính

### 7.1. Đặt hàng COD (US-17, US-19)

```mermaid
sequenceDiagram
    autonumber
    participant B as Trình duyệt
    participant API as ordering (web adapter)
    participant UC as PlaceOrder use case
    participant CAT as catalog (use case SkuQuery)
    participant INV as inventory (use case ReserveStock)
    participant DB as PostgreSQL

    B->>API: POST /api/v1/orders<br/>Idempotency-Key: k1<br/>các dòng giỏ, địa chỉ, COD, tổng khách đang thấy
    API->>UC: placeOrder(lệnh)
    Note over UC,DB: Một giao dịch database
    UC->>DB: INSERT idempotency (k1, hash nội dung, ĐANG XỬ LÝ)<br/>ON CONFLICT (key) DO NOTHING RETURNING key
    alt Không chèn được (k1 đã tồn tại)
        DB-->>UC: 0 dòng (request cùng khoá đang chạy thì câu INSERT chờ nó commit trước)
        UC->>DB: SELECT bản ghi k1 (thấy bản đã commit)
        UC-->>B: Cùng nội dung: 201 kèm đơn cũ. Khác nội dung: 422
    else k1 mới
        UC->>CAT: Lấy giá, tên, ảnh, trạng thái bán hiện tại của các SKU
        UC->>UC: Kiểm tra quy tắc checkout: thông tin bắt buộc, đồng ý điều khoản,<br/>SKU còn bán, hạn mức COD (RULE-CHK-01, 09, RULE-CART-05, RULE-PAY-02)
        UC->>UC: Tính tạm tính, phí ship, tổng<br/>So với tổng khách gửi (RULE-CHK-06, 07)
        UC->>INV: reserve(các dòng, sắp theo mã SKU)
        INV->>DB: Với từng dòng: UPDATE ... SET reserved = reserved + n<br/>WHERE sku = ? AND on_hand - reserved >= n
        alt Có dòng không đủ
            INV-->>UC: Thiếu hàng (đã chạy hết các dòng, trả đủ danh sách SKU thiếu)
            UC->>DB: ROLLBACK (bản ghi k1 cũng bị huỷ, khách thử lại được)
            UC-->>B: 409 INSUFFICIENT_STOCK kèm SKU thiếu
        else Đủ hết
            UC->>DB: INSERT order, order_lines, lịch sử trạng thái, biến động tồn kho
            UC->>DB: Ghi sự kiện OrderCreated, OrderPlaced vào outbox
            UC->>DB: Cập nhật k1: ĐÃ XONG + kết quả
            UC->>DB: COMMIT
            UC-->>B: 201 đơn mới
        end
    end
```

Điểm then chốt:

- **Ghi khoá idempotency trước tiên**, trong cùng giao dịch. Hai request cùng khoá đến cùng lúc thì request sau bị khoá chính chặn lại đến khi request trước commit, rồi nhận kết quả cũ. Nếu chỉ "đọc xem có chưa rồi mới làm", cả hai đều thấy "chưa có" và tạo hai đơn.
- Câu ghi khoá **phải** là `INSERT … ON CONFLICT (key) DO NOTHING`. Nếu dùng `INSERT` thường, request chờ sẽ nhận lỗi trùng khoá sau khi request kia commit, và trong PostgreSQL lỗi này **huỷ cả giao dịch**: không đọc lại được kết quả cũ, khách nhận 500 đúng vào ca cần chống trùng.
- Giữ hàng, tạo đơn, ghi outbox, lưu khoá idempotency nằm **trong cùng một giao dịch**. Hoặc tất cả thành công, hoặc không có gì xảy ra (RULE-INV-03).
- Đơn online đi cùng đường này nhưng vào trạng thái `AWAITING_PAYMENT` với hạn thanh toán, và không phát `OrderPlaced` (chỉ phát khi đơn vào `PLACED`).
- Câu `UPDATE` có điều kiện là **nguyên tử** ở mức database. Hai người tranh nhau món cuối thì chỉ một câu cập nhật được 1 dòng (RULE-INV-04). Chi tiết ở [ADR-004](adr/ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md).
- Khoá các SKU **theo thứ tự cố định** để tránh deadlock khi hai đơn có cùng nhiều SKU.
- Email không gửi trong giao dịch. Sự kiện `OrderPlaced` được xử lý **sau commit** ([ADR-005](adr/ADR-005-outbox-chua-dung-broker.md)).

### 7.2. Thanh toán online và các ca khó (US-18, US-50, US-51)

```mermaid
sequenceDiagram
    autonumber
    participant B as Trình duyệt
    participant ORD as ordering
    participant PAY as payment
    participant G as Cổng thanh toán
    participant JOB as Tác vụ hẹn giờ

    B->>ORD: Đặt hàng, chọn online
    ORD->>ORD: Giữ hàng, đơn AWAITING_PAYMENT, hạn = +15 phút
    B->>PAY: POST /api/v1/orders/{id}/payments (Idempotency-Key)
    PAY->>ORD: Đọc đơn qua use case của ordering: trạng thái, tổng, hạn
    PAY->>PAY: Đơn còn AWAITING_PAYMENT và chưa quá hạn?<br/>Tạo Payment PENDING, mã tham chiếu duy nhất
    PAY-->>B: URL trang thanh toán (đã ký, hết hạn đúng lúc đơn hết hạn)
    B->>G: Thanh toán
    G->>PAY: Thông báo máy chủ (IPN), có chữ ký
    PAY->>PAY: Kiểm tra chữ ký, số tiền<br/>Ghi nhận theo mã giao dịch (idempotent)
    PAY-->>ORD: sự kiện PaymentSucceeded
    ORD->>ORD: AWAITING_PAYMENT → PLACED
    G-->>B: Chuyển hướng về trang kết quả
    B->>ORD: Hỏi trạng thái đơn (tự cập nhật)

    Note over JOB,ORD: Nếu quá 15 phút chưa thanh toán
    JOB->>ORD: Lấy đơn quá hạn (FOR UPDATE SKIP LOCKED)
    ORD->>ORD: CANCELLED (quá hạn), nhả hàng
    ORD-->>PAY: OrderCancelled → Payment EXPIRED

    Note over G,ORD: Nếu IPN thành công đến SAU khi đã huỷ
    G->>PAY: IPN thành công
    PAY-->>ORD: PaymentSucceeded
    alt Đơn huỷ vì quá hạn và còn đủ hàng
        ORD->>ORD: Giữ lại hàng, CANCELLED → PLACED
    else Hết hàng, hoặc huỷ vì lý do khác
        ORD-->>PAY: LatePaymentRejected → hoàn tiền tự động
    end
```

- **Tạo thanh toán là gọi đồng bộ**, không chờ sự kiện. Nếu `payment` chỉ biết đơn qua sự kiện xử lý sau commit, trình duyệt có thể gọi tạo thanh toán trước khi sự kiện tới và nhận lỗi vô lý.
- **Thanh toán lại** trong thời gian giữ hàng (RULE-PAY-04): mỗi lần là một `Payment` mới. Khi một lần thành công, các lần còn `PENDING` chuyển `EXPIRED`. Nếu sau đó một lần khác cũng báo thành công thì là thanh toán trùng: `payment` tự hoàn tiền (RULE-PAY-10).
- **Số tiền không khớp** (RULE-PAY-07): không ghi nhận thành công, `Payment` được gắn cờ "cần kiểm tra" và hiện trong trang quản trị.

#### 7.2.1. Payment phản ứng thế nào với `OrderCancelled`

| Trạng thái đơn trước khi huỷ | Payment hiện tại | Payment làm gì |
|---|---|---|
| `AWAITING_PAYMENT` | `PENDING` | Chuyển `EXPIRED` |
| `AWAITING_PAYMENT` | `SUCCEEDED` (IPN vừa đến cùng lúc với lệnh huỷ) | **Không làm gì.** `ordering` sẽ nhận `PaymentSucceeded` và quyết định khôi phục đơn hoặc phát `LatePaymentRejected` |
| `PLACED`, `CONFIRMED` (đơn online đã trả) | `SUCCEEDED` | Chuyển `REFUND_PENDING`, gửi yêu cầu hoàn tiền (RULE-ORD-06) |
| Đơn COD | Không có `Payment` | Không làm gì |

Bảng này tránh hai lỗi: hoàn tiền cho đơn sắp được khôi phục, và quên hoàn tiền cho đơn đã trả bị nhân viên huỷ.

Bổ sung để không phụ thuộc hoàn toàn vào IPN:

- **Đối soát:** tác vụ hẹn giờ hỏi cổng trạng thái các `Payment` còn `PENDING` quá vài phút. Kết quả đi qua **cùng một đường xử lý** như IPN, nên vẫn idempotent.
- **Trang trình duyệt quay về** chỉ hiển thị, không đổi trạng thái (RULE-PAY-05).
- **Tranh chấp giữa tác vụ huỷ và IPN:** cả hai đều khoá dòng `Order` trước khi đổi trạng thái. Ai đến sau thấy trạng thái mới và đi theo nhánh tương ứng.

### 7.3. Trang sản phẩm và cập nhật nội dung (US-06, US-41)

```mermaid
sequenceDiagram
    autonumber
    participant U as Khách / Bot
    participant N as Nginx
    participant SF as Storefront
    participant API as Backend
    participant AD as Admin

    U->>N: GET /san-pham/ao-thun-...-den-X1
    N->>SF: chuyển tiếp
    alt Trang đã có trong cache của Next.js
        SF-->>U: HTML có sẵn
    else Chưa có hoặc đã bị đánh dấu cũ
        SF->>API: GET /api/v1/variants/{code}
        API-->>SF: JSON
        SF-->>U: HTML đầy đủ + JSON-LD
    end
    Note over SF,U: Tình trạng còn hàng theo size được tải thêm trên trình duyệt<br/>để trang HTML không bị cũ về tồn kho

    AD->>API: Sửa giá sản phẩm
    API->>API: Commit, phát ProductChanged (implements CacheTagsChanged)
    API->>SF: POST /internal/revalidate qua mạng nội bộ (bí mật chung)<br/>tag: variant:<code>, listing, sitemap
    SF->>SF: Đánh dấu cache của trang đó là cũ
```

- Thông tin ít thay đổi (tên, ảnh, mô tả, giá) nằm trong HTML được cache để nhanh và tốt cho SEO.
- Tồn kho thay đổi liên tục nên **không** nằm trong HTML cache, mà được tải riêng. Ngoại lệ duy nhất: cờ `anySizeInStock` trong JSON-LD, làm mới qua `ListingStockChanged` (tag `variant:<code>`).
- Khi admin sửa, backend báo Storefront làm mới đúng các trang liên quan (on-demand revalidation). Đáp ứng US-41 #3 (thay đổi hiện trong 1 phút).
- Đường dẫn làm mới **không** nằm dưới `/api` vì Nginx chuyển mọi `/api/*` sang backend. Nginx cũng không mở `/internal/*` ra ngoài.
- Việc gọi làm mới chạy trong một người nghe sự kiện sau commit, nên Storefront lỗi tạm thời thì sẽ được gọi lại.

### 7.4. Email qua outbox (US-21)

```mermaid
sequenceDiagram
    autonumber
    participant UC as Use case
    participant DB as PostgreSQL
    participant EP as Bộ xử lý sự kiện
    participant NT as notification
    participant M as Dịch vụ email

    UC->>DB: Giao dịch: lưu thay đổi + ghi sự kiện vào bảng outbox
    DB-->>EP: Sau commit: sự kiện được giao cho người nghe
    EP->>NT: OrderPlaced
    NT->>DB: Đã gửi email cho (sự kiện, loại email) này chưa?
    alt Chưa
        NT->>M: Gửi email
        M-->>NT: OK
        NT->>DB: Ghi đã gửi + đánh dấu sự kiện hoàn tất
    else Đã gửi
        NT->>DB: Đánh dấu sự kiện hoàn tất, không gửi lại
    end
    Note over EP,DB: Nếu dịch vụ email lỗi: sự kiện vẫn ở trạng thái chưa hoàn tất<br/>Tác vụ định kỳ gửi lại, có giãn cách tăng dần
```

---

## 8. Dữ liệu

### 8.1. Nguyên tắc

| Nguyên tắc | Chi tiết |
|---|---|
| Một database, nhiều schema | Mỗi module một schema PostgreSQL (`catalog`, `inventory`, `ordering`...). Module **không đọc bảng của module khác**. Không có khoá ngoại xuyên schema |
| Tiền | Kiểu số nguyên `bigint`, đơn vị đồng (VND không có phần lẻ). Bọc trong kiểu `Money` ở code |
| Định danh | UUID v7 (có thứ tự theo thời gian, tốt cho chỉ mục) cho khoá chính. Mã hiển thị riêng: mã đơn, mã SKU |
| Thời gian | Lưu `timestamptz` theo UTC. Hiển thị theo giờ Việt Nam ở frontend |
| Khoá lạc quan | Cột `version` cho dữ liệu quản trị hay sửa đồng thời (US-30 #5) |
| Ràng buộc ở database | Luật quan trọng nhất được khoá thêm bằng `CHECK`, `UNIQUE` để code sai cũng không phá được dữ liệu |
| Thay đổi schema | Flyway, mỗi module một thư mục migration |

### 8.2. Bảng chính (mức khái niệm)

```mermaid
erDiagram
    CATEGORY ||--o{ CATEGORY : "cha của"
    PRODUCT }o--|| CATEGORY : "danh mục chính"
    PRODUCT ||--|{ VARIANT : "có màu"
    VARIANT ||--|{ SKU : "có size"
    VARIANT ||--o{ VARIANT_IMAGE : "có ảnh"

    STOCK_ITEM {
        uuid sku_id PK
        int on_hand
        int reserved
        bigint stock_version
    }
    STOCK_MOVEMENT {
        uuid id PK
        uuid sku_id
        string type
        int quantity
        uuid order_id
        string reason
    }


    ORDER ||--|{ ORDER_LINE : "gồm"
    ORDER ||--|{ ORDER_STATUS_HISTORY : "có lịch sử"
    PAYMENT }o--|| ORDER : "thanh toán cho (tham chiếu theo id)"
    PAYMENT ||--o{ REFUND : "có hoàn tiền"
    IDEMPOTENCY_RECORD {
        uuid key PK
        string request_hash
        string status
        string response
    }
```

`STOCK_ITEM`, `ORDER`, `PAYMENT` nằm ở các schema khác nhau và liên kết bằng **giá trị định danh**, không bằng khoá ngoại.

### 8.3. Ràng buộc quan trọng

| Bảng | Ràng buộc | Bảo vệ quy tắc |
|---|---|---|
| `inventory.stock_item` | `CHECK (reserved >= 0 AND on_hand >= reserved)` | RULE-INV-01, 04, 06 |
| `catalog.sku` | `UNIQUE (code)` | RULE-CAT-08 |
| `catalog.variant` | `CHECK (compare_at_price IS NULL OR compare_at_price > price)` | RULE-CAT-04 |
| `ordering.order` | `UNIQUE (order_number)` | RULE-ORD-01 |
| `payment.payment` | `UNIQUE (provider, provider_txn_ref)` | RULE-PAY-06 |
| `payment.payment` | Chỉ mục duy nhất một phần: tối đa một `SUCCEEDED` **được tính** cho mỗi đơn | RULE-PAY-10 |
| `ordering.idempotency_record`, `payment.idempotency_record` | `PRIMARY KEY (key)`, mỗi module một bảng trong schema của mình | RULE-CHK-08 |
| `notification.sent_email` | `UNIQUE (event_id, template)` | Mục 8.10 BRD: một sự kiện một email |
| `audit.audit_entry` | Quyền database chỉ `INSERT`, `SELECT` | RULE-ADM-04 |

---

## 9. Triển khai

### 9.1. Máy cá nhân (chặng 1–2)

```mermaid
flowchart LR
    subgraph Docker Compose
        NGX[nginx :443]
        SF[storefront]
        AD[admin]
        API[backend]
        PG[(postgres)]
        RD[(redis)]
        MIO[(minio)]
        MP[mailpit<br/>xem email ở :8025]
    end
    NGX --> SF & AD & API
    API --> PG & RD & MIO & MP
```

- `docker compose up` chạy toàn bộ (NFR-OPS-01). Có script sinh dữ liệu mẫu.
- TLS cục bộ bằng chứng chỉ tự ký (ví dụ mkcert) để cookie `Secure` hoạt động giống môi trường thật.
- Cổng thanh toán: mặc định dùng **adapter giả lập** chạy trong backend. Muốn thử VNPay sandbox thì bật cấu hình và dùng đường hầm (tunnel) để cổng gọi được IPN về máy.

### 9.2. Bản demo trên cloud (chặng 3)

Đề xuất mặc định, chờ trả lời Q5 ([ADR-013](adr/ADR-013-trien-khai.md)):

- Một máy chủ ảo nhỏ chạy cùng bộ Docker Compose, thêm Nginx có chứng chỉ thật.
- CDN phía trước cho ảnh và file tĩnh.
- Sao lưu PostgreSQL định kỳ và lưu WAL ra lưu trữ ngoài để đạt RPO ≤ 5 phút (S12).
- Bộ quan sát (Prometheus, Grafana, Loki, Tempo) chạy cùng hoặc dùng gói miễn phí của dịch vụ có sẵn.

**Giới hạn đã biết:** một máy chủ ảo là **điểm hỏng duy nhất**, khó đảm bảo 99,9% (S11). Báo cáo sẽ ghi số đo thật và cách mở rộng (nhiều bản backend sau load balancer, database được quản lý có bản sao).

### 9.3. Đường mở rộng khi tải tăng

| Thứ tự | Bước | Khi nào |
|---|---|---|
| 1 | Cache HTML ở Next.js và CDN, cache đọc ở Redis | Trang đọc chậm |
| 2 | Chạy nhiều bản Storefront và Backend (backend không giữ trạng thái, phiên ở Redis) | CPU ứng dụng là nút thắt |
| 3 | Bản sao đọc của PostgreSQL cho truy vấn danh mục | Database là nút thắt khi đọc |
| 4 | OpenSearch cho tìm kiếm và lọc | Truy vấn lọc, tìm kiếm chậm |
| 5 | Tách module `inventory` hoặc `catalog` thành dịch vụ riêng, thêm message broker | Một module cần scale hay phát hành độc lập |

---

## 10. Vấn đề xuyên suốt

### 10.1. API

| Chủ đề | Quy ước |
|---|---|
| Kiểu | REST, JSON, đường dẫn có phiên bản `/api/v1/...` |
| Phân vùng | `/api/v1/*` cho cửa hàng, `/api/admin/v1/*` cho quản trị, `/api/webhooks/*` cho hệ thống ngoài |
| Hợp đồng | File OpenAPI viết trước, sinh kiểu TypeScript cho frontend ([ADR-011](adr/ADR-011-rest-openapi.md)) |
| Lỗi | Định dạng Problem Details (RFC 9457), có mã lỗi nghiệp vụ ổn định, ví dụ `INSUFFICIENT_STOCK`, `PRICE_CHANGED` |
| Phân trang | Danh sách công khai dùng `page` và `per_page` (cần URL ổn định cho SEO). **Không dùng tên `size`** vì đã là tham số lọc size quần áo. Danh sách quản trị lớn dùng con trỏ |
| Idempotency | Header `Idempotency-Key` bắt buộc cho tạo đơn, tạo thanh toán |
| Đồng thời | Sửa dữ liệu quản trị gửi kèm `If-Match` (phiên bản), sai thì trả 412 |

### 10.2. Bảo mật

| Chủ đề | Cách làm |
|---|---|
| Phiên | Cookie `HttpOnly`, `Secure`, `SameSite=Lax`. Dữ liệu phiên ở Redis. Đổi mã phiên khi đăng nhập |
| CSRF | Token CSRF cho mọi request thay đổi dữ liệu có dùng cookie |
| Mật khẩu | Băm bằng Argon2id (`Argon2PasswordEncoder` của Spring Security 7, cần thêm thư viện BouncyCastle) hoặc bcrypt. Kiểm tra danh sách mật khẩu phổ biến (RULE-ACC-02) |
| Quản trị | Realm riêng, TOTP bắt buộc, tên miền riêng, thời gian phiên ngắn hơn |
| Phân quyền | Kiểm tra ở use case phía backend, không dựa vào việc ẩn nút trên giao diện (US-44 #2) |
| Giới hạn tần suất | Bộ đếm trên Redis theo IP và theo tài khoản (NFR-SEC-03, RULE-ACC-05) |
| Webhook | Kiểm tra chữ ký, chỉ nhận từ đường dẫn riêng, không cần phiên |
| Header | CSP, HSTS, `X-Content-Type-Options`, `Referrer-Policy`, `frame-ancestors`. Nginx dùng `add_header … always` để có cả trên trang lỗi (SRS 01 mục 13) |
| Nội dung trang tĩnh | Lọc HTML theo danh sách cho phép trước khi lưu (US-42 #2) |
| Bí mật | Biến môi trường, không commit. Có file mẫu `.env.example` |
| CI | Quét phụ thuộc có lỗ hổng, quét bí mật, phân tích mã tĩnh |

### 10.3. Cache

| Lớp | Nội dung | Làm mới |
|---|---|---|
| Trình duyệt | File JS, CSS, ảnh có hash | Đổi tên file khi build |
| CDN (chặng 3) | Ảnh, file tĩnh | Theo hash, theo thời hạn |
| Next.js | HTML trang sản phẩm, trang chủ, trang tĩnh | Theo tag, khi backend báo thay đổi |
| Next.js | Dữ liệu API của trang danh mục (HTML render mỗi request vì phụ thuộc tham số lọc) | Theo tag và hết hạn sau 60 giây, vì bộ lọc size phụ thuộc tồn kho ([SRS 10 mục 2](../03-srs/10-frontend.md#2-route-của-storefront)) |
| Redis (chặng 3) | Kết quả đọc danh mục, cấu hình | Xoá khi có sự kiện thay đổi |
| Không cache | Tồn kho, giỏ, checkout, tài khoản, API quản trị | |

### 10.4. Quan sát

- Mỗi request có `traceparent` (W3C), đi xuyên Nginx → Storefront → Backend → sự kiện outbox.
- Log có cấu trúc JSON, luôn kèm trace id và, nếu có, mã đơn. Không ghi mật khẩu, token, số điện thoại đầy đủ.
- Metrics nghiệp vụ: số đơn theo trạng thái, số lần thiếu hàng khi đặt, thanh toán thành công và thất bại, độ trễ xử lý outbox, số sự kiện tồn đọng.

### 10.5. Chiến lược test

| Tầng | Công cụ | Kiểm tra |
|---|---|---|
| Domain | JUnit | Luật chuyển trạng thái `Order`, `Payment`, tính phí ship, `Money` |
| Module | Spring Modulith test, Testcontainers (PostgreSQL, Redis thật) | Use case, repository, sự kiện |
| Kiến trúc | Spring Modulith `verify()`, ArchUnit | Ranh giới module, quy tắc phụ thuộc Hexagonal |
| Đồng thời | JUnit + nhiều luồng + Testcontainers | US-19 #3: 1.000 yêu cầu, 10 món, đúng 10 đơn |
| Hợp đồng | Kiểm tra API khớp OpenAPI | FE và BE không lệch nhau |
| Thanh toán | Adapter giả lập điều khiển được | IPN lặp, sai thứ tự, sai chữ ký, đến muộn, trùng (US-18, US-51) |
| Frontend | Vitest, Testing Library | Component, hook |
| E2E | Playwright | Luồng mua COD và online từ đầu đến cuối, kiểm tra truy cập bằng axe |
| Hiệu năng | k6, Lighthouse CI | NFR-PERF-01 – 03 (chặng 3) |

Mỗi tiêu chí chấp nhận trong user story có mã test tương ứng, ví dụ `US19_AC3_khong_ban_qua_khi_1000_nguoi_mua_10_mon`.

---

## 11. Kịch bản chất lượng

| ID | Mục tiêu | Kích thích | Phản ứng mong muốn | Cách đạt | Kiểm chứng |
|---|---|---|---|---|---|
| QS-1 | QG-1 | 1.000 yêu cầu đặt món cuối cùng lúc, còn 10 | Đúng 10 đơn, tồn kho không âm | ADR-004, `CHECK` ở database | Test đồng thời |
| QS-2 | QG-1 | Mạng mất sau khi đơn đã tạo, trình duyệt gửi lại | Trả đúng đơn cũ | ADR-006 | Test tích hợp |
| QS-3 | QG-1 | Cổng gửi IPN 3 lần, có lần sai thứ tự | Một kết quả, không đổi sau lần đầu | ADR-006, ràng buộc duy nhất | Adapter giả lập |
| QS-4 | QG-1 | Dịch vụ email sập 10 phút | Đặt hàng vẫn chạy, email gửi bù sau | ADR-005 | Test tắt Mailpit |
| QS-5 | QG-2 | Thêm module Wishlist | Không sửa `ordering` | ADR-001, 002 | Diff, test kiến trúc |
| QS-6 | QG-2 | Thay VNPay bằng cổng khác | Chỉ thêm adapter mới | ADR-009 | Adapter giả lập dùng cùng port |
| QS-7 | QG-3 | Nhân viên xử lý đơn gọi API sửa sản phẩm | 403 | Phân quyền ở use case | Test API |
| QS-8 | QG-4 | 1.000 request/giây vào trang sản phẩm | p95 API ≤ 300 ms | Cache Next.js, CDN, cache Redis | k6 |
| QS-9 | QG-5 | Bot đọc trang sản phẩm | HTML đủ nội dung, JSON-LD hợp lệ | ADR-008 | Kiểm tra HTML, công cụ của Google |
| QS-10 | QG-6 | Người mới clone repo | Chạy được bằng một lệnh | Docker Compose, dữ liệu mẫu | Làm thử trên máy sạch |

---

## 12. Rủi ro và nợ kỹ thuật

| ID | Rủi ro | Mức | Xử lý |
|---|---|:-:|---|
| AR-1 | Giao dịch chung giữa `ordering` và `inventory` làm hai module dính nhau | Vừa | Chấp nhận có chủ đích trong monolith ([ADR-004](adr/ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md)). Chỉ đi qua use case của `inventory.stock`. Khi tách dịch vụ thì chuyển sang saga |
| AR-2 | Một dòng `stock_item` bị tranh chấp mạnh khi flash sale | Vừa | Đủ cho MVP. Chặng 4 thử giữ hàng trên Redis hoặc hàng đợi, có ADR riêng |
| AR-3 | IPN không đến (cổng lỗi, mạng) | Cao | Tác vụ đối soát hỏi cổng định kỳ |
| AR-4 | Cache HTML hiển thị giá cũ | Thấp | Làm mới theo tag. Checkout luôn tính lại giá (RULE-CHK-06, 07) |
| AR-5 | Spring Modulith, Spring Boot bản mới có thay đổi lớn | Thấp | Chốt phiên bản khi tạo khung, cập nhật có kế hoạch |
| AR-6 | Một máy chủ demo là điểm hỏng duy nhất | Vừa | Ghi rõ trong báo cáo S11, nêu đường mở rộng ở 9.3 |
| AR-7 | Một người phải vận hành nhiều thành phần | Vừa | Giữ số container ít nhất có thể, mọi thứ trong Docker Compose |
| AR-8 | Dữ liệu địa chỉ hành chính 2025 có thể còn thay đổi sau sắp xếp | Thấp | Module `location` nạp từ file dữ liệu có phiên bản, dễ thay (DEP-03). Nguồn đã chốt ở OPEN-4 |

---

## 13. Truy vết

| Yêu cầu | Module | ADR | Luồng |
|---|---|---|---|
| BR-CAT-01 – 05, BR-PDP-01 – 04 | catalog, inventory (tồn theo size) | ADR-008, ADR-010 | 7.3 |
| BR-CART-01 – 04 | cart | | |
| BR-CHK-01 – 07 | ordering, settings, location | ADR-006 | 7.1 |
| BR-CHK-05, BR-ORD-02, BR-ORD-03 | ordering, payment | ADR-005, ADR-006, ADR-009 | 7.2 |
| BR-ORD-01 | ordering, inventory | ADR-004 | 7.1 |
| BR-ORD-04 | notification | ADR-005 | 7.4 |
| BR-ORD-05, 06 | ordering | | |
| BR-ACC-01 – 05 | customer, cart (gộp giỏ), ordering (lịch sử, gồm đơn đặt bằng email đã xác thực) | ADR-007 | |
| BR-ADM-01 – 04 | catalog | | 7.3 |
| BR-ADM-05 | inventory | ADR-004 | |
| BR-ADM-06, 07 | ordering, payment | ADR-009 | 7.2.1 |
| BR-ADM-08 | content | ADR-008 | 7.3 |
| BR-ADM-09 | settings | | |
| BR-ADM-10 | staff | ADR-007 | |
| BR-ADM-11 | audit | ADR-005 | |
| BR-SEO-01, 02 | catalog (slug, chuyển hướng), Storefront | ADR-008 | 7.3 |
| BR-CMP-01, 02 | Storefront | | |
| NFR-PERF-* | Storefront, catalog, Nginx | ADR-008, ADR-010, ADR-012 | 7.3 |
| NFR-REL-* | ordering, inventory, payment, notification | ADR-004, 005, 006 | 7.1, 7.2, 7.4 |
| NFR-SEC-*, NFR-PRI-* | customer, staff, Nginx | ADR-007, ADR-012 | |
| NFR-MNT-* | Toàn bộ | ADR-001, ADR-015 | |
| NFR-OPS-*, NFR-AVL-01, NFR-DR-01 | Hạ tầng | ADR-013 | |

---

## 14. Việc còn mở

| ID | Việc | Mặc định đang dùng | Ảnh hưởng nếu đổi |
|---|---|---|---|
| OPEN-1 | Q5: có demo công khai không, chi phí bao nhiêu | Một máy chủ ảo nhỏ ở chặng 3 | Chỉ ảnh hưởng mục 9.2 và ADR-013 |
| OPEN-2 | Q7: công nghệ đã quen, muốn học mới | Stack ở mục 4 | Có thể đổi thư viện, không đổi kiến trúc |
| ~~OPEN-3~~ | Spring Data JDBC hay JPA cho lớp lưu trữ | **Đã chốt:** Spring Data JDBC ([ADR-014](adr/ADR-014-spring-data-jdbc.md)) | |
| ~~OPEN-4~~ | Nguồn dữ liệu đơn vị hành chính 2025 | **Đã chốt (FS-20):** Quyết định 19/2025/QĐ-TTg (34 tỉnh, 3.321 xã) và các nghị quyết sửa đổi, lấy qua github.com/ThangLeQuoc/vietnamese-provinces-database (MIT) ở commit cố định, chuyển bằng `scripts/convert-locations.py` | Chỉ file dữ liệu của module `location` (DEP-03) |
| OPEN-5 | Dịch vụ email cho bản demo | Chưa chọn | Chỉ adapter email |
| OPEN-6 | Một backend phục vụ hai realm với hai cookie phiên (`SHOP_SESSION`, `ADMIN_SESSION`) trên hai tên miền (SRS 01 mục 4). Spring Session mặc định chỉ có một cấu hình cookie | Kiểm chứng khi tạo khung dự án; có thể cần `HttpSessionIdResolver` tự viết chọn cookie theo tên miền | Chỉ cấu hình bảo mật ở `common.security` |
