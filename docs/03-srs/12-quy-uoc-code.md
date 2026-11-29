# 12. Quy ước code backend

| Mục | Nội dung |
|---|---|
| Phiên bản | 2.0. **Viết lại theo khuôn cấu trúc A1A (SRS-DEC-17), duyệt 27/11/2026.** Bản 1.0 (duyệt 27/11/2026) dùng khuôn `api` / `port.in` / `port.out` / `adapter`; lịch sử các điểm đã duyệt giữ ở [mục 1](#1-lịch-sử-quyết-định). Khi code thấy chỗ vướng thì sửa file này kèm lý do |
| Phạm vi | Backend Java (Spring Boot 4.2, Spring Modulith 2.2). Quy ước frontend viết ở file riêng khi tới chặng frontend |
| Đầu vào | [SAD](../02-architecture/SAD.md) mục 6.2 – 6.4, [ADR-015](../02-architecture/adr/ADR-015-cau-truc-module-theo-context.md), [ADR-005](../02-architecture/adr/ADR-005-outbox-chua-dung-broker.md), [ADR-014](../02-architecture/adr/ADR-014-spring-data-jdbc.md), [01-quy-uoc-chung](01-quy-uoc-chung.md), [11-kiem-thu](11-kiem-thu.md) |
| Cập nhật | 27/11/2026: sửa theo ba vòng rà soát (bỏ `<module>.shared`; hợp đồng `common` mục 2.4, 2.5, walking skeleton, `SecurityConfig`; phạm vi ArchUnit và ARCH-21 – 23 mục 13; tên bean; savepoint; version chỉ cho aggregate có cột `version`; `CacheTagsChanged`) |

SAD 6.4 nói một module chia thành những tầng nào. File này quy định **viết gì vào tầng nào, đặt tên ra sao, theo khuôn nào**, để hai người code cùng một use case ra cùng một cấu trúc. Phần nào có mã `SRS-CODE-` là bắt buộc. Phần nào máy kiểm được đều có test kiến trúc hoặc công cụ ở [mục 13](#13-kiểm-tra-tự-động).

## Mục lục

1. [Lịch sử quyết định](#1-lịch-sử-quyết-định)
2. [Cấu trúc gói](#2-cấu-trúc-gói)
3. [Quy tắc phụ thuộc và khai báo Modulith](#3-quy-tắc-phụ-thuộc-và-khai-báo-modulith)
4. [Đặt tên](#4-đặt-tên)
5. [Domain](#5-domain)
6. [Application](#6-application)
7. [Infrastructure phía vào: REST, sự kiện, tác vụ hẹn giờ](#7-infrastructure-phía-vào-rest-sự-kiện-tác-vụ-hẹn-giờ)
8. [Infrastructure phía ra: lưu trữ, gọi context khác](#8-infrastructure-phía-ra-lưu-trữ-gọi-context-khác)
9. [Lỗi](#9-lỗi)
10. [Sự kiện](#10-sự-kiện)
11. [Java chung](#11-java-chung)
12. [Test](#12-test)
13. [Kiểm tra tự động](#13-kiểm-tra-tự-động)
14. [Lát cắt mẫu: khách huỷ đơn (US-23)](#14-lát-cắt-mẫu-khách-huỷ-đơn-us-23)
15. [Module chỉ có một context](#15-module-chỉ-có-một-context)

---

## 1. Lịch sử quyết định

### 1.1. Bản 1.0 (26 – 27/11/2026)

| ID | Vấn đề | Quyết định | Trạng thái trong bản 2.0 |
|---|---|---|---|
| CODE-Q1 | Sự kiện đi ngược chiều phụ thuộc tạo vòng phụ thuộc kiểu. Spring Modulith tính vòng theo kiểu, kể cả kiểu sự kiện (maintainer trả lời issue [#1981](https://github.com/spring-projects/spring-modulith/issues/1981)) | SRS-DEC-11: interface phía nghe trong `api.events` | **Thay cách làm.** Không còn `api.events`; sự kiện nằm trong `domain.event`, và domain không được phụ thuộc context khác. Cách mới: phía phát tự chuyển tiếp ([mục 10.2](#102-sự-kiện-ngược-chiều-phụ-thuộc-srs-code-31)) |
| CODE-Q2 | Modulith coi gói con của module là nội bộ | SRS-DEC-12: `api`, `api.events` là named interface | **Thay cách làm.** Named interface đặt ở `application.port.driving`, `application.dto`, `domain.event` của từng context ([mục 3.2](#32-khai-báo-modulith-srs-code-04--06)) |
| CODE-Q3 | Annotation có thể nằm sai tầng | SRS-DEC-13: ARCH-16 | Giữ, đổi tên gói |
| CODE-Q4 | Chưa có quy tắc đặt tên trong thân code | SRS-DEC-14: SRS-CODE-34 | Giữ nguyên |
| CODE-Q5 | Secret, lỗi định dạng chỉ bị bắt ở CI | SRS-DEC-15: lefthook, gitleaks | Giữ nguyên |
| CODE-Q6 | Dựng module bằng tay dễ lệch khuôn | SRS-DEC-16: `scripts/new-module.py`, một cách đăng ký bean | Giữ, script sinh khuôn mới |

### 1.2. Bản 2.0: chuyển sang khuôn A1A (CODE-Q7, SRS-DEC-17)

Chủ dự án chọn học theo cấu trúc của một dự án ERP chạy production (dự án công ty, gọi là **A1A**, không chép code). Hai phần chuẩn nhất của A1A là module `ems` (nhiều context, kiến trúc được test) và `common` (nền dùng chung). Bản 2.0 chuyển **toàn bộ** sang khuôn đó, không giữ song song khuôn cũ.

Lấy từ A1A:

| Thứ | Cách làm |
|---|---|
| Chia module | Module nghiệp vụ chia thành **context con**, mỗi context đủ ba tầng `domain`, `application`, `infrastructure` |
| Tên tầng | `domain/{model, valueobject, event, exception}`, `application/{port/driving, port/driven, service, dto}`, `infrastructure/{restapi, persistence, adapter, mapper, event, scheduler, config}` |
| Nền dùng chung | Một gói `common` thay cho `shared` + `platform`. `common.domain` là shared kernel Java thuần |
| Use case | Interface lệnh kế thừa `UseCase<Command, View>`; truy vấn gom vào `…QueryUseCase` |
| Aggregate | Kế thừa `AggregateRoot`, tự ghi sự kiện (`registerEvent`), service lấy ra và phát (`pullDomainEvents`) |
| Lỗi | Mỗi lỗi nghiệp vụ một class trong `domain/exception` |
| Gọi context khác | Bên gọi khai port `driven` của mình; adapter của bên gọi gọi use case `driving` của bên kia |
| Luật kiến trúc | 7 luật của test kiến trúc `ems` và `common`, áp cho **mọi** module |

Giữ của dự án, vì đây là công nghệ hoặc hợp đồng đã chốt, không phải cấu trúc:

| Thứ | A1A | Dự án này | Lý do |
|---|---|---|---|
| Lưu trữ | JPA, SQL Server | Spring Data JDBC, PostgreSQL | ADR-014, ADR-003 |
| Lombok, MapStruct | Có | Không. Dùng `record`, mapper viết tay | Java 25 có `record`; không sinh code ngầm |
| Body response | Bọc `UIApiResponse` | Body trần, lỗi theo RFC 9457 | Hợp đồng API ở SRS 01 và `api/openapi.yaml` |
| Mã lỗi | Exception không mang mã, mỗi module một handler | Exception riêng **kế thừa** `DomainException(ErrorCode)`, một handler chung | Trả đúng mã lỗi SRS 01 mục 3.1 |
| Spring Modulith | Không có | Giữ cho bảng sự kiện (ADR-005) và `verify()` | Modulith là công cụ kiểm ranh giới module, không áp cấu trúc riêng |

Không lấy những chỗ A1A tự ghi nhận là nợ kỹ thuật:
- import xuyên vào domain, infrastructure của module khác;
- port `driven` lộ kiểu Spring (`Page`), `application` dùng `common.web`;
- sự kiện domain gọi `Instant.now()`, `UUID.randomUUID()`;
- service vài nghìn dòng;
- test kiến trúc chỉ phủ một module.

Các luật ở mục 3 chặn những chỗ này bằng test.

---

## 2. Cấu trúc gói

### 2.1. Cấp ứng dụng

```text
com/fashionshop/
├── ShopApplication.java
├── common/                       nền dùng chung (mục 2.4)
├── catalog/                      module nghiệp vụ = bounded context (SAD 6.1)
│   ├── package-info.java         @ApplicationModule(allowedDependencies = …)   ← gói gốc CHỈ có file này
│   ├── category/                 context con
│   ├── product/                  context con
│   └── listing/                  context con
├── ordering/
│   ├── package-info.java
│   └── order/
└── settings/
    ├── package-info.java
    └── setting/
```

**SRS-CODE-01.** Gói gốc module chỉ có `package-info.java`. Gói cấp hai là **context con**, gói cấp ba là tầng. Đường dẫn mọi class có cùng dạng `com.fashionshop.<module>.<context>.<tầng>.…`. `@ApplicationModule` chỉ đặt ở gói gốc module: đặt ở gói con sẽ biến gói đó thành module lồng (Spring Modulith), phá ranh giới đã chốt.

Không có gói dùng chung giữa các context trong một module (không `<module>.shared`). Kiểu mà nhiều module cần thì vào `common.domain`; context cần dữ liệu của context khác thì gọi qua `driving`/`dto` như với module khác (SRS-CODE-37). Một luật cho mọi quan hệ giữa context, không ngoại lệ.

**SRS-CODE-36. Context con.** Một context là một mảng nghiệp vụ, thường xoay quanh một aggregate, có bảng riêng. Module có một mảng vẫn có một context, để mọi module cùng một khuôn và một bộ luật ArchUnit ([mục 15](#15-module-chỉ-có-một-context)). Danh sách chốt:

| Module | Context | Nội dung (bảng ở SRS module) |
|---|---|---|
| `catalog` | `category` | Cây danh mục, chuyển hướng path (`category`, `category_redirect`) |
| | `product` | Sản phẩm, biến thể, SKU, ảnh, bảng size (`product`, `product_category`, `variant`, `variant_image`, `sku`, `size_chart`) |
| | `listing` | Bảng đọc lọc và tìm kiếm (`listing_variant`, `sku_stock_state`) |
| `inventory` | `stock` | `stock_item`, `stock_movement` |
| `cart` | `cart` | `cart`, `cart_line` |
| `ordering` | `order` | Báo giá, đặt hàng, vòng đời đơn (`orders`, `order_line`, `order_status_history`, `order_note`) |
| `payment` | `payment` | `payment` (chứa `refund`), `gateway_message`, adapter VNPay và giả lập |
| `location` | `division` | Đơn vị hành chính (`province`, `ward`, `dataset_version`) |
| `customer` | `account` | Tài khoản, token, sổ địa chỉ (`customer`, `account_token`, `address`) |
| `staff` | `account` | `staff_user`, `staff_role`, `invitation`, `recovery_code` |
| `content` | `banner`, `page` | Hai aggregate độc lập |
| `settings` | `setting` | `setting` |
| `notification` | `email` | `sent_email` |
| `audit` | `log` | `audit_entry` |

**Phụ thuộc giữa các context trong một module không được vòng** (ARCH-20). Spring Modulith chỉ kiểm vòng giữa module, nên luật này do ArchUnit giữ. Catalog là module duy nhất có nhiều context, chiều phụ thuộc chốt như sau:

```text
listing ──> product ──> category
   └──────────────────────^
```

- `product` dùng `category`: breadcrumb trang sản phẩm, kiểm danh mục khi gán.
- `listing` dùng `product` và `category`: dựng dòng bảng đọc, dựng lại toàn bộ (SRS-CAT-10). Thay đổi của hai context kia tới `listing` bằng **sự kiện domain** nghe đồng bộ, cùng giao dịch (SRS-CODE-21), nên `product`, `category` không biết `listing`.
- `category` không dùng ai. Xoá danh mục còn danh mục con hoặc còn sản phẩm (`CATEGORY_NOT_EMPTY`) do khoá ngoại không có `ON DELETE` (mặc định `NO ACTION`) của `category.parent_id`, `product.primary_category_id`, `product_category.category_id` chặn. Adapter của `category` đổi lỗi vi phạm khoá ngoại **theo tên ràng buộc** của ba cột này thành `CategoryNotEmptyException`, không cần hỏi `product`; lỗi khoá ngoại khác để nguyên. `category_redirect.category_id` có `ON DELETE CASCADE` nên không chặn xoá.
- `inventory` chuyển tiếp `StockStatusChanged` vào `ApplySkuStockStatusUseCase` của `listing` (SRS-DEC-11).
- API nào thuộc context nào: 02-catalog mục 5. API đọc cần dữ liệu của nhiều context (chi tiết biến thể, sitemap) đặt ở `listing`, context phía trên cùng.

### 2.2. Một context

Ví dụ `catalog.category`, gồm cả những class sẽ có ở lát quản trị:

```text
catalog/category/
├── domain/
│   ├── model/                    Category (aggregate root)
│   ├── valueobject/              CategoryId, CategoryOutline, CategoryTree, CategoryNode, CategorySeo, CategoryPath
│   ├── event/                    package-info @NamedInterface("category-event"); CategoryChanged
│   └── exception/                CategoryNotFoundException, CategoryCycleException, CategoryNotEmptyException,
│                                 SlugTakenException
├── application/
│   ├── port/
│   │   ├── driving/              package-info @NamedInterface("category-driving")
│   │   │                         CategoryQueryUseCase, CreateCategoryUseCase, MoveCategoryUseCase
│   │   └── driven/               CategoryReadPort (findAllOutlines, findRedirect), CategoryRepositoryPort
│   ├── service/                  CategoryQueryService, CreateCategoryService, MoveCategoryService
│   └── dto/                      package-info @NamedInterface("category-dto")
│                                 CategoryNodeView, CategoryResolutionView, CategoryLinkView, CreateCategoryCommand
└── infrastructure/
    ├── restapi/                  CategoryController, AdminCategoryController
    │   └── uidto/                CreateCategoryRequest
    │       └── response/         CategoryNodeResponse, CategoryResolutionResponse (nhánh tìm thấy),
    │                             CategoryRedirectResponse, CategoryLinkResponse
    ├── persistence/
    │   ├── entity/               CategoryJdbcEntity
    │   └── repository/           CategoryJdbcRepository
    ├── adapter/                  CategoryReadJdbcAdapter, CategoryPersistenceAdapter
    ├── mapper/                   CategoryMapper
    ├── event/                    (listener sự kiện, khi có)
    ├── scheduler/                (tác vụ hẹn giờ, tác vụ lúc khởi động; khi có)
    └── config/                   (cấu hình của adapter, khi có)
```

`resources/db/migration/catalog/V<yyyyMMddHHmm>__tao_bang_danh_muc.sql`: migration vẫn theo **module**, không theo context (SRS-GEN-23, ADR-003).

### 2.3. Mỗi gói chứa gì

| Gói | Chứa | Không chứa |
|---|---|---|
| gốc module | Chỉ `package-info.java` | Mọi class |
| `domain.model` | Aggregate root, entity, enum nghiệp vụ, domain service (`…Policy`) | Spring, JDBC, Jackson, I/O, đọc giờ hệ thống |
| `domain.valueobject` | Value object (`record`, hoặc `final class` bất biến, SRS-CODE-11), id của aggregate | Như trên |
| `domain.event` | Record sự kiện context phát ra | Logic, kiểu không phải JDK hay `common.domain` |
| `domain.exception` | Exception nghiệp vụ, kế thừa `DomainException` | |
| `application.port.driving` | Interface use case: cửa vào của context | Hiện thực |
| `application.port.driven` | Interface context cần từ bên ngoài: lưu trữ, đọc, context khác, hệ thống ngoài | Hiện thực, kiểu Spring, kiểu lưu trữ |
| `application.service` | Hiện thực use case: giao dịch, phân quyền, điều phối, phát sự kiện | SQL, HTTP, Jackson, `common.web` |
| `application.dto` | `…Command`, `…Query` (đầu vào), `…View` (kết quả) | Kiểu domain (ARCH-12) |
| `infrastructure.restapi` | Controller | Logic nghiệp vụ, gọi port `driven` |
| `infrastructure.restapi.uidto` | `…Request` (Bean Validation) | |
| `infrastructure.restapi.uidto.response` | `…Response` | |
| `infrastructure.persistence.entity` | Bản ghi Spring Data JDBC, khớp 1-1 với bảng | Luật nghiệp vụ |
| `infrastructure.persistence.repository` | Interface Spring Data repository | |
| `infrastructure.adapter` | Hiện thực port `driven`: lưu trữ, truy vấn `JdbcClient`, gọi context khác, hệ thống ngoài (VNPay, SMTP) | Luật nghiệp vụ |
| `infrastructure.mapper` | Đổi bản ghi ↔ domain | |
| `infrastructure.event` | Listener sự kiện, gọi use case | Logic nghiệp vụ |
| `infrastructure.scheduler` | Tác vụ `@Scheduled` hoặc chạy một lần lúc khởi động (`ApplicationRunner`), gọi use case | Logic nghiệp vụ |
| `infrastructure.config` | `@ConfigurationProperties` của adapter (VD thuộc tính VNPay) | |

**SRS-CODE-02.** Không tạo gói ngoài danh sách trên: không `util`, `helper`, `common`, `impl` trong module (ARCH-14).

**SRS-CODE-03.** Gói ngoài bộ mặc định của script (SRS-CODE-35) chỉ tạo khi dùng tới: context không có tác vụ hẹn giờ thì không có `infrastructure/scheduler`. Gói tạo tay phải có `package-info.java` với `@NullMarked` (ARCH-22). Gói mặc định mà context không dùng (VD `restapi` của context không có API) thì xoá đi.

**SRS-CODE-35.** Module và context mới dựng bằng script, không dựng tay (SRS-DEC-16):

```bash
python scripts/new-module.py <module> --context <context> [--deps a,b]   # module mới, kèm context đầu tiên
python scripts/new-module.py <module> --context <context>                # thêm context vào module đã có
```

Script sinh:
- 10 gói mặc định của context: `domain/{model, valueobject, event, exception}`, `application/{port/driving, port/driven, service, dto}`, `infrastructure/{restapi, adapter}`, mỗi gói một `package-info.java` (`@NullMarked`, ba gói công khai thêm `@NamedInterface`, mục 3.2);
- với module mới: `package-info.java` gốc (`@ApplicationModule`), migration tạo schema (SRS-GEN-23), test module rỗng `<Module>ModuleIT`.

Script không dùng cho `common` và từ chối tên context `shared`, `common`.

Khuôn ở mục 2 đổi thì sửa script trong cùng commit.

### 2.4. `common`

```text
common/
├── package-info.java             @ApplicationModule(type = OPEN)
├── domain/                       shared kernel, Java thuần (mục 2.5)
│   ├── model/                    AggregateRoot, Entity, ValueObject
│   ├── valueobject/              Money, Email, PhoneNumber, Actor, ActorType (SRS-GEN-15)
│   ├── event/                    DomainEvent, DomainEventPublisher, AuditableEvent, CacheTagsChanged
│   ├── error/                    ErrorCode, DomainException
│   ├── usecase/                  UseCase, VoidUseCase, Command, Query
│   └── id/                       IdGenerator
├── id/                           UuidV7IdGenerator (hiện thực IdGenerator, bean)
├── time/                         TimeConfig: bean Clock UTC
├── cache/                        CacheConfig: @EnableCaching (Caffeine, cấu hình ở spring.cache; lát settings)
├── web/                          ProblemDetailsHandler, RequestIdFilter, ProblemDetailsFactory (dựng body lỗi, handler 401/403 dùng chung)
│   └── restapi/                  StatusController, StatusResponse
├── security/                     SecurityConfig, SessionPrincipal, SessionPrincipalResolver, SessionWriter, xử lý 401/403
├── messaging/                    SpringDomainEventPublisher, EventRepublishJob (JOB-04), EventArchiveCleanupJob (JOB-08)
├── scheduling/                   SchedulingConfig: @EnableScheduling, ShedLock (bảng common.shedlock, SRS-GEN-19)
├── revalidation/                 nghe CacheTagsChanged, gọi Storefront (SRS-GEN-30)
├── media/                        MediaStore, xử lý ảnh, MediaCleanupJob (JOB-07) (SRS-GEN-25)
│   └── restapi/                  UploadController (POST /api/admin/v1/uploads/images)
└── html/                         HtmlSanitizer (SRS-GEN-26)
```

**Walking skeleton gồm:** `common.domain` (đủ mục 2.5; `Money`, `Email`, `PhoneNumber` làm ở lát đầu tiên cần chúng), `common.id`, `common.time`, `common.web` (`ProblemDetailsHandler`, `RequestIdFilter` có `@Order(Ordered.HIGHEST_PRECEDENCE)` để chạy trước Spring Security, đặt `requestId` vào MDC và request attribute cho handler lỗi và handler 401/403 đọc, `StatusController`), `common.security.SecurityConfig`, `common.messaging.SpringDomainEventPublisher`, migration `common` (`event_publication`, `event_publication_archive`), test kiến trúc. Phần còn lại làm ở lát cần chúng: JOB-04, JOB-08 cùng ShedLock (thêm dependency, bảng `shedlock`) ở lát đầu tiên có `@ApplicationModuleListener`; `SessionPrincipalResolver`, `SessionWriter`, Spring Session ở lát customer hoặc ordering; `revalidation` ở lát đầu tiên phát `CacheTagsChanged`; `media`, `html` ở lát quản trị catalog; `spring-boot-starter-mail` ở lát notification.

**`SecurityConfig` ở walking skeleton:** `GET /api/v1/**` `permitAll`; `/actuator/health/**` `permitAll` (healthcheck của Dockerfile); `/api/admin/**` `authenticated`; còn lại `denyAll`. CSRF bằng `CookieCsrfTokenRepository.withHttpOnlyFalse()` (cookie `XSRF-TOKEN`, SRS-GEN-07) và cấu hình cho SPA (`csrf(c -> c.spa())` của Spring Security 7, kiểm khi code; mặc định `XorCsrfTokenRequestAttributeHandler` sẽ từ chối giá trị cookie gửi thẳng), bỏ qua `/api/webhooks/**`. `dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()` để lỗi thoát từ filter vẫn ra 500 chứ không thành 401. Tắt request cache (không tạo phiên cho khách, SRS-GEN-05). 401, 403, CSRF sai trả Problem Details mã `UNAUTHENTICATED`, `FORBIDDEN`, `CSRF_INVALID` qua `AuthenticationEntryPoint`, `AccessDeniedHandler`.

`common.web.restapi.StatusController`: `GET /api/v1/status` (khách gọi được, `permitAll`), chạy `SELECT 1` bằng `JdbcClient`, trả `{ "status": "UP", "time": <Clock> }` theo `api/openapi.yaml`; lỗi database thì để `ProblemDetailsHandler` trả 500. Test: `com.fashionshop.api.StatusApiIT` (mọi `…ApiIT` ở gói `com.fashionshop.api`). Gói gốc `com.fashionshop` có `ShopApplication` và `package-info.java` (`@NullMarked`).

Các khối hạ tầng của `common` (`id`, `time`, `web`, …) không chia ba tầng như context: mỗi khối là một gói phẳng, chỉ tách `restapi/` khi có controller. Tên class theo vai trò (`…Config`, `…Filter`, `…Job`, `…Controller`).

| Gói | Ai dùng | Ghi chú |
|---|---|---|
| `common.domain` | Mọi tầng của mọi module | Chỉ JDK và `org.jspecify` (ARCH-19). Giữ thật nhỏ: chỉ đưa vào kiểu mà **nhiều module** cần |
| `common.id`, `common.time`, `common.cache`, `common.web`, `common.security`, `common.messaging`, `common.scheduling`, `common.revalidation` | Spring tự nạp; `infrastructure` dùng khi cần (VD `SessionPrincipal` trong controller) | `application` không dùng (luật 2) |
| `common.media`, `common.html` | `infrastructure.adapter` của catalog, content | Năng lực hạ tầng dùng chung, không phải module nghiệp vụ |

Schema database `common` chứa bảng lịch sử Flyway, `event_publication` của Spring Modulith, `shedlock`, `media_upload`; migration ở `db/migration/common` (SRS-GEN-23). Tên schema trùng tên gói Java để khỏi phải nhớ hai tên.

### 2.5. Hợp đồng của `common`

Chữ ký tối thiểu, để mọi module dựa vào cùng một khuôn. Thêm phương thức được; đổi chữ ký phải sửa mục này.

| Kiểu | Chữ ký |
|---|---|
| `AggregateRoot<ID>` | `abstract class`. `public abstract ID id()`. `protected final void registerEvent(DomainEvent e)`. `public final List<DomainEvent> pullDomainEvents()`: trả bản sao rồi xoá danh sách. `equals`/`hashCode` theo `id()` và lớp cụ thể, `final` |
| `Entity<ID>` | `abstract class`, `public abstract ID id()`, `equals`/`hashCode` theo id. Cho entity bên trong aggregate |
| `ValueObject` | Interface đánh dấu, không phương thức. Value object là `record` nên đã bằng nhau theo giá trị |
| `DomainEvent` | Interface: `UUID eventId()`, `Instant occurredAt()`, `Actor actor()` |
| `AuditableEvent` | `extends DomainEvent`: `String action()`, `String entityType()`, `String entityId()`, `String entityLabel()`, `Map<String, Object> changes()` (chỉ trường đổi, đã che trường nhạy cảm; 08-quan-tri SRS-ADM-13, 14). `audit` chỉ nghe interface này, nên không phụ thuộc module nào |
| `CacheTagsChanged` | `extends DomainEvent`: `Set<String> cacheTags()` (SRS-GEN-30) |
| `DomainEventPublisher` | Interface: `void publish(DomainEvent e)`, `void publishAll(Collection<? extends DomainEvent> events)` |
| `UseCase<C extends Command, R>` | `R execute(C command)` |
| `VoidUseCase<C extends Command>` | `void execute(C command)`, cho lệnh không trả kết quả (VD lệnh do listener gọi). Lệnh gọi từ REST trả `…View` |
| `Command`, `Query` | Interface đánh dấu cho record đầu vào |
| `IdGenerator` | Interface: `UUID next()`. `common.id.UuidV7IdGenerator` hiện thực UUIDv7 tự viết theo RFC 9562 (không thêm thư viện), là bean |
| `ErrorCode` | Enum: `int httpStatus()`, `String title()`, đúng danh mục SRS-GEN mục 3.1. `type` của Problem Details = `https://fashionshop.local/errors/` + tên mã viết thường, `_` thành `-` (SRS-GEN mục 3) |
| `DomainException` | `abstract class extends RuntimeException`: `protected DomainException(ErrorCode code, String detail)`, `ErrorCode code()`, `String detail()`, `DomainException withExtension(String name, Object value)`, `DomainException withFieldError(String field, ErrorCode code)` (cả hai trả `this`), `Map<String, Object> extensions()`, `List<FieldError> fieldErrors()`; `record FieldError(String field, ErrorCode code)` khớp `errors[]` (`field`, `code`) của SRS-GEN mục 3. Lỗi cần thêm dữ liệu theo dòng (VD `skuId`, `available` của `INSUFFICIENT_STOCK`) chốt ở lát ordering |
| `Actor` | `record Actor(ActorType type, @Nullable UUID id)`; `ActorType` = `CUSTOMER`, `STAFF`, `SYSTEM`, `GATEWAY` |
| `Money` | `record Money(long amount)`, đơn vị đồng, âm thì ném `IllegalArgumentException`. `static Money of(long)`, `boolean isGreaterThan(Money)`, `Money minus(Money)`. Phép tính khác thêm ở lát cần (FS-13a làm lần đầu) |

`common.security` (hạ tầng, chỉ `infrastructure` dùng):

| Kiểu | Chữ ký |
|---|---|
| `SessionPrincipal` | `record SessionPrincipal(Actor actor, @Nullable UUID customerId, @Nullable String verifiedEmail, Set<String> recentOrderNumbers, @Nullable UUID staffId, Set<String> permissions)`. Dựng từ phiên (SRS-GEN-08) bằng `SessionPrincipalResolver` (`HandlerMethodArgumentResolver`), controller nhận làm tham số |
| `SessionWriter` | Interface ghi phiên khách, đúng dữ liệu SRS-GEN-08: `signInCustomer(UUID customerId)` (đổi mã phiên, SRS-GEN-06), `rememberOrder(String orderNumber)` (giữ 10 mã gần nhất), `signOut()`. Controller của customer, ordering gọi sau khi use case thành công. Phần phiên quản trị (`staffId`, `roles`, `mfaPassed`, `authenticatedAt`) chốt chữ ký ở lát `staff` |
| Khách vãng lai | `SessionPrincipal(Actor(CUSTOMER, null), null, null, Set.of(), null, Set.of())` khi chưa có phiên hoặc phiên chưa đăng nhập; `recentOrderNumbers` vẫn đọc từ phiên nếu có |
| `CustomerPrincipalLoader` | `Optional<CustomerPrincipal> load(UUID customerId)`, `record CustomerPrincipal(UUID id, @Nullable String verifiedEmail)`. Do `customer.account.infrastructure.adapter` hiện thực (07-customer SRS-ACC-15). Resolver lấy qua `ObjectProvider`: chưa có bean (walking skeleton, trước lát customer) thì coi như khách vãng lai |

---

## 3. Quy tắc phụ thuộc và khai báo Modulith

### 3.1. Ai được dùng ai

Bảy luật lấy từ test kiến trúc `ems` và `common` của A1A, áp cho mọi module. Luật 3 – 5 áp cho **mọi context khác**, dù cùng module hay khác module.

| # | Luật | Chi tiết | Kiểm bằng |
|---|---|---|---|
| 1 | `domain` không phụ thuộc tầng ngoài | Không dùng `application`, `infrastructure` | ARCH-02 |
| 2 | `application` không phụ thuộc `infrastructure` | Chỉ dùng: JDK, `org.jspecify..`, `org.slf4j..` (log), `common.domain..`, `domain` và `application` của chính context, và Spring ở mức bean, giao dịch, phân quyền (`org.springframework.stereotype..`, `org.springframework.transaction..`, `org.springframework.security.access.prepost..`). Không dùng phần còn lại của `common`, Spring Data, JDBC, cache | ARCH-03 |
| 3 | Domain chỉ là của mình | `domain` không dùng gói nào của context khác | ARCH-17 |
| 4 | Gọi context khác qua `application` của nó | Chỉ `infrastructure` được dùng context khác, và chỉ dùng `application.port.driving`, `application.dto` của context đó. `application` của bên gọi đi qua port `driven` của chính mình ([SRS-CODE-37](#6-application)) | ARCH-18, ARCH-01 |
| 5 | Context khác chỉ được nghe sự kiện | Ngoài luật 4, `infrastructure` chỉ được dùng thêm `domain.event` của context khác. Không dùng `domain.model`, `domain.valueobject`, `domain.exception`, `infrastructure` của nó | ARCH-18 |
| 6 | Domain không dùng framework | `domain` chỉ dùng JDK, `org.jspecify..`, `common.domain..` và `domain` của chính context. `package-info` được mang `@NamedInterface` của Spring Modulith (ARCH-02 không tính `package-info`) | ARCH-02 |
| 7 | `common` là nền | `common` không dùng module nghiệp vụ. `common.domain` là Java thuần. Các khối con của `common` không phụ thuộc vòng | ARCH-04, ARCH-19 |

Bổ sung:

- **Kiểu trong chữ ký use case.** `application.dto` và chữ ký `application.port.driving` chỉ dùng JDK, `org.jspecify`, `common.domain` và dto **của chính context**, **không** dùng kiểu domain (ARCH-12). Dto không dùng dto của context khác: muốn chuyển dữ liệu của context khác thì adapter đổi sang dto của mình. Nếu không, bên gọi bị buộc vào domain của mình, trái luật 3. Service đổi dữ liệu thô sang value object.
- **Sự kiện** chỉ chứa kiểu JDK và `common.domain` vì cùng lý do, và vì Modulith lưu sự kiện thành JSON để gửi lại.
- **Id của context khác.** Context cần tham chiếu aggregate của context khác thì tự khai id của mình trong `domain.valueobject` (`ordering.order.domain.valueobject.CustomerId`, `SkuId`), không import id của context kia (luật 3). Adapter đổi qua `UUID`.

### 3.2. Khai báo Modulith (SRS-CODE-04 – 06)

**SRS-CODE-04.** Mỗi module khai **tường minh** phụ thuộc trong `package-info.java` của gói gốc, đúng cột "allowedDependencies" của bảng ở SAD 6.2. Bảng tính cả phụ thuộc do **nghe sự kiện** (Modulith tính phụ thuộc theo kiểu). Phụ thuộc mới phải sửa SAD 6.2 trước.

```java
@ApplicationModule(
        displayName = "Ordering",
        allowedDependencies = {"common", "catalog :: *", "inventory :: *", "settings :: *", "location :: *"})
@NullMarked
package com.fashionshop.ordering;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
```

`"m :: *"` là mọi named interface **đã khai** của module `m`, không gồm gói gốc (tài liệu Spring Modulith 2.2, đã chạy thử). Không dùng `"m :: **"` (gồm cả gói gốc), vì gói gốc không có gì để dùng. Named interface của một module chỉ gồm các gói ở SRS-CODE-05, nên `"catalog :: *"` đúng bằng phần công khai của catalog. Modulith kiểm cấp **module** (phụ thuộc đã khai, không vòng). ArchUnit kiểm cấp **context** (luật 3 – 5).

**SRS-CODE-05.** Mỗi context đánh dấu đúng ba gói là named interface, tên dạng `<context>-<vai trò>`:

| Gói | Named interface |
|---|---|
| `application.port.driving` | `"<context>-driving"` |
| `application.dto` | `"<context>-dto"` |
| `domain.event` | `"<context>-event"` |

```java
@NamedInterface("category-driving")
@NullMarked
package com.fashionshop.catalog.category.application.port.driving;
```

Named interface chỉ gồm **đúng** gói được đánh dấu, không gồm gói con (đã chạy thử với Modulith 2.2: class ở gói con bị `verify()` báo `non-exposed type`). Vì vậy không tạo gói con dưới `port.driving`, `dto`, `domain.event` (ARCH-14). Tên named interface chỉ cần duy nhất trong một module: `customer :: account-driving` và `staff :: account-driving` không đụng nhau.

**SRS-CODE-06.** `common` là module `OPEN` (`@ApplicationModule(type = Type.OPEN)`): mọi gói con đều dùng được. Module dùng `common` **vẫn phải** khai `"common"` trong `allowedDependencies`: `OPEN` chỉ mở gói con, không miễn khai phụ thuộc (đã chạy thử: bỏ `"common"` thì `verify()` báo lỗi). Ranh giới bên trong `common` do ArchUnit giữ (luật 7).

---

## 4. Đặt tên

**SRS-CODE-07.** Hậu tố theo vai trò. Tên gốc là từ trong glossary BRD, tiếng Anh, không viết tắt (ARCH-15).

| Vai trò | Gói | Mẫu | Ví dụ |
|---|---|---|---|
| Aggregate, entity | `domain.model` | Danh từ | `Order`, `Category`, `StockItem` |
| Enum nghiệp vụ | `domain.model` | Danh từ | `OrderStatus`, `CancelReason` |
| Domain service | `domain.model` | `…Policy`, `…Calculator` | `ShippingFeePolicy` |
| Value object, id | `domain.valueobject` | Danh từ | `OrderNumber`, `OrderId`, `CategoryTree` |
| Sự kiện | `domain.event` | Danh từ + động từ quá khứ | `OrderCancelled` (SRS-GEN-15) |
| Exception | `domain.exception` | Nói rõ lỗi + `Exception` | `OrderNotFoundException`, `InvalidOrderNumberException` |
| Use case lệnh | `port.driving` | `<Động từ><Danh từ>UseCase` | `CancelOrderUseCase` |
| Use case truy vấn | `port.driving` | `<Danh từ>QueryUseCase` | `OrderQueryUseCase`, `CategoryQueryUseCase` |
| Lệnh | `dto` | `<Động từ><Danh từ>Command` | `CancelOrderCommand` |
| Đầu vào truy vấn nhiều tham số | `dto` | `<Danh từ>Query` | `OrderSearchQuery` |
| Kết quả | `dto` | `…View` | `OrderView`, `CategoryNodeView` |
| Kho aggregate | `port.driven` | `<Aggregate>RepositoryPort` | `OrderRepositoryPort` |
| Truy vấn đọc | `port.driven` | `<Danh từ>ReadPort` | `OrderReadPort`, `CategoryReadPort` |
| Thứ cần từ ngoài | `port.driven` | `<Thứ cần>Port` | `StockPort`, `PaymentGatewayPort` |
| Service lệnh | `service` | `<Use case bỏ UseCase>Service` | `CancelOrderService` |
| Service truy vấn | `service` | `<Danh từ>QueryService` | `OrderQueryService` |
| Đổi dto ↔ domain dùng chung cho các service | `service` | `<Danh từ>Views`, class tĩnh package-private | `OrderViews`, `CategoryViews` |
| Record phụ trong dto | `dto` | Danh từ nói rõ vai trò | `OrderRequester`, `StockLine` |
| Controller | `restapi` | `…Controller`; quản trị thêm tiền tố `Admin` | `OrderController`, `AdminOrderController` |
| DTO web vào | `restapi.uidto` | `…Request` | `CancelOrderRequest` |
| DTO web ra | `restapi.uidto.response` | `…Response` | `OrderResponse` |
| Bản ghi lưu trữ | `persistence.entity` | `<Danh từ>JdbcEntity` | `OrderJdbcEntity`, `OrderLineJdbcEntity` |
| Spring Data repository | `persistence.repository` | `<Aggregate>JdbcRepository`, **tên đơn duy nhất toàn ứng dụng** (ARCH-23) | `OrderJdbcRepository` |
| Mapper | `mapper` | `<Aggregate>Mapper` | `OrderMapper` |
| Hiện thực `…RepositoryPort` | `adapter` | `<Aggregate>PersistenceAdapter` | `OrderPersistenceAdapter` |
| Hiện thực `…ReadPort` | `adapter` | `<Danh từ>ReadJdbcAdapter` | `CategoryReadJdbcAdapter` |
| Hiện thực port gọi context khác | `adapter` | `<Port bỏ Port>Adapter` | `StockAdapter` |
| Hiện thực port hệ thống ngoài | `adapter` | `<Port bỏ Port><Hệ thống>Adapter` | `PaymentGatewayVnpayAdapter` |
| Listener | `event` | `<Nguồn>EventListener` | `PaymentEventListener` |
| Tác vụ | `scheduler` | `<Việc>Job` | `CancelOverdueOrdersJob` |
| Cấu hình | `config` | `…Properties` | `VnpayProperties` |

ARCH-15 kiểm hậu tố theo gói như sau; gói không có trong danh sách (model, valueobject, event, dto) không kiểm hậu tố. Không tính `package-info`, class lồng, class ẩn danh.

| Gói | Hậu tố bắt buộc |
|---|---|
| `domain.exception` | `Exception` |
| `application.port.driving` | `UseCase` |
| `application.port.driven` | `Port` |
| `application.service` | `Service` hoặc `Views` |
| `infrastructure.restapi` | `Controller` |
| `infrastructure.restapi.uidto` | `Request` |
| `infrastructure.restapi.uidto.response` | `Response` |
| `infrastructure.persistence.entity` | `JdbcEntity` |
| `infrastructure.persistence.repository` | `JdbcRepository` |
| `infrastructure.mapper` | `Mapper` |
| `infrastructure.adapter` | `Adapter` |
| `infrastructure.event` | `EventListener` |
| `infrastructure.scheduler` | `Job` |
| `infrastructure.config` | `Properties` |

**Tên bean.** Theo bảng trên, nhiều module sẽ có class trùng tên đơn (`StockAdapter` ở `cart` và `ordering`, `PaymentEventListener` ở `payment` và `notification`). Spring mặc định đặt tên bean bằng tên đơn nên sẽ báo trùng. Ứng dụng đặt tên bean bằng **tên đầy đủ**: `@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)` trên `ShopApplication`. Nhờ vậy giữ được quy tắc đặt tên đều tay, không phải thêm tiền tố. Không tra bean theo tên ở bất kỳ đâu (chỉ inject theo kiểu). Đã chạy thử với Boot 4.2: `nameGenerator` áp cho mọi bean do quét component, kể cả trong `@WebMvcTest`, `@ApplicationModuleTest`. **Không** áp cho repository Spring Data (auto-config đăng ký, vẫn mang tên đơn), nên tên interface `…JdbcRepository` phải duy nhất toàn ứng dụng (ARCH-23). Không dùng `@EnableJdbcRepositories(nameGenerator = …)` trên `ShopApplication`: nó làm `@WebMvcTest` đòi bean JDBC.

**SRS-CODE-08.** Phương thức domain dùng động từ nghiệp vụ, không dùng setter: `order.confirm(…)`, `order.cancelByCustomer(…)`, không `order.setStatus(…)`. Tạo mới dùng factory tĩnh tên theo nghiệp vụ (`Order.place(…)`); nạp lại từ lưu trữ dùng `restore(…)` ([mục 5](#5-domain)).

**SRS-CODE-09.** Tên test, tên nhánh, commit:

| Thứ | Quy ước | Ví dụ |
|---|---|---|
| Test có tiêu chí chấp nhận | `USxx_ACy_<mô_tả_không_dấu>` (SRS-TST-01) | `US23_AC4_nhan_vien_xac_nhan_cung_luc_khach_huy_chi_mot_thanh_cong` |
| Test khác | `<hành_vi>_khi_<điều_kiện>` | `tu_choi_huy_khi_ly_do_OTHER_thieu_ghi_chu` |
| Nhánh | `feat/<module>-<việc>`, `fix/…`, `docs/…`, `chore/…` | `feat/ordering-khach-huy-don` |
| Commit | Conventional Commits, phạm vi là module, cuối dòng ghi mã | `feat(ordering): khách huỷ đơn (US-23, SRS-ORD-14)` |

**SRS-CODE-34.** Tên trong thân code (SRS-DEC-14). Đọc tên là hiểu hàm làm gì, không cần đọc thân hàm.

| Quy tắc | Đúng | Sai |
|---|---|---|
| Đặt theo ý nghĩa nghiệp vụ, không theo cách cài đặt | `roundToTwoDecimals`, `isWithinPaymentDeadline` | `round2`, `check1` |
| Hàm là động từ + đối tượng. Hàm trả `boolean` bắt đầu bằng `is`, `has`, `can`, `should` | `calculateShippingFee`, `hasEnoughStock`, `canBeCancelledByCustomer` | `shippingFee()` cho phép tính tốn công, `stockOk` |
| Biến và trường là danh từ nói rõ nội dung. Số đo mà kiểu không nói được đơn vị thì ghi đơn vị vào tên. `Money`, `Duration`, `Instant` đã mang đơn vị nên không cần | `timeoutSeconds`, `weightGrams`, `reservedQuantity` | `timeout`, `weight`, `qty2` |
| Không dùng tên chung chung. Tên một chữ chỉ dùng trong lambda ngắn | `pendingPayments`, `order -> order.id()` | `data`, `obj`, `tmp`, `val`, `res`, `flag`, `list1` |
| Không viết tắt, trừ từ đã có trong glossary BRD hoặc đã thông dụng | `quantity`, `COD`, `SKU`, `URL` | `qty`, `ord`, `pmt` |
| Đổi tên phải đổi trọn: nơi gọi, test (cả `@DisplayName`), Javadoc, comment, mã trong tài liệu SRS. Tìm lại tên cũ trước khi commit | | |

---

## 5. Domain

**SRS-CODE-10. Aggregate.**

- Là `class` kế thừa `common.domain.model.AggregateRoot<Id>`, mọi trường `private`. Trạng thái chỉ đổi qua phương thức nghiệp vụ. Mỗi phương thức tự kiểm luật và **ném lỗi trước khi đổi bất cứ trường nào**.
- Hai cách tạo, không có constructor public:
  - `static Order place(…)`: tạo mới, kiểm mọi bất biến.
  - `static Order restore(…)`: dựng lại từ lưu trữ, **chỉ** `infrastructure.mapper` được gọi (ARCH-10). Không kiểm lại luật vì dữ liệu đã hợp lệ khi lưu.
- Getter đặt tên như accessor của record (`status()`, không `getStatus()`), trả kiểu bất biến (`List.copyOf`, record). Không trả collection bên trong.
- Thời gian, người thao tác, id truyền **vào** phương thức (`Instant now`, `Actor actor`, `OrderId id`). Phương thức nào cần sinh id mới (sự kiện, dòng lịch sử) thì nhận `IdGenerator ids`. Domain không gọi `Instant.now()`, `UUID.randomUUID()` (SRS-TST-03).
- Phương thức nghiệp vụ ghi sự kiện bằng `registerEvent(…)`. Service lấy ra bằng `pullDomainEvents()` và phát ([mục 10](#10-sự-kiện)).
- Entity bên trong aggregate kế thừa `common.domain.model.Entity<Id>`.

**SRS-CODE-11. Value object.** Là `record implements ValueObject`, kiểm hợp lệ trong compact constructor. Ngoại lệ: value object cần chỉ mục nội bộ (VD `CategoryTree`) là `final class` bất biến `implements ValueObject`. Compact constructor gặp dữ liệu sai ném exception nghiệp vụ khi dữ liệu đến từ người dùng, hoặc `IllegalArgumentException` khi chỉ dữ liệu đã chuẩn hoá được dựng trực tiếp (VD `CategoryPath`, đi qua `parse`). Dữ liệu chưa chuẩn hoá dùng factory `parse(String)`:

```java
public record OrderNumber(String value) implements ValueObject {
    private static final Pattern FORMAT = Pattern.compile("^SH\\d{6}[2-9A-HJ-NP-Z]{5}$");

    public OrderNumber {
        if (!FORMAT.matcher(value).matches()) {
            throw new InvalidOrderNumberException(value);
        }
    }

    public static OrderNumber parse(String raw) {          // US-22 #4: không phân biệt hoa thường
        return new OrderNumber(raw.strip().toUpperCase(Locale.ROOT));
    }
}
```

**SRS-CODE-12. Id.** Mỗi aggregate có record id riêng bọc `UUID` (`OrderId`, `PaymentId`) trong `domain.valueobject`, để không truyền nhầm id loại này sang chỗ cần id loại khác. Id do service sinh bằng `IdGenerator` (UUIDv7, SRS-GEN mục 8) rồi truyền vào `place(…)`. Tham chiếu tới aggregate của context khác dùng id do context mình tự khai (mục 3.1, "Id của context khác").

**SRS-CODE-13. Domain service** đặt trong `domain.model`, là class không trạng thái, nhận **giá trị** chứ không nhận port: `new ShippingFeePolicy(standardFee, freeThreshold).feeFor(subtotal)`. Service đọc cấu hình qua port rồi truyền vào.

**SRS-CODE-38. Exception nghiệp vụ.** Mỗi lỗi nghiệp vụ một class trong `domain.exception`, kế thừa `DomainException` và cố định mã lỗi trong constructor:

```java
public class OrderNotFoundException extends DomainException {
    public OrderNotFoundException(OrderNumber number) {
        super(ErrorCode.NOT_FOUND, "Không tìm thấy đơn hàng " + number.value());
    }
}
```

Tên class nói lỗi gì; mã lỗi nói client nhận gì. Hai class khác nhau có thể cùng mã (`OrderNotFoundException`, `CategoryNotFoundException` đều là `NOT_FOUND`).

---

## 6. Application

**SRS-CODE-14. Use case.**

- **Lệnh:** mỗi lệnh một interface kế thừa `common.domain.usecase.UseCase<Command, View>` (hoặc `VoidUseCase<Command>` khi không có kết quả, mục 2.5), có đúng một phương thức `execute`. Lệnh là `record implements Command`.
- **Truy vấn:** các truy vấn của một danh từ gom vào một `…QueryUseCase`, mỗi truy vấn một phương thức. Quá ba tham số thì gom thành `record …Query implements Query`.
- Interface là thứ phía vào phụ thuộc, nên test controller thay được hiện thực.

```java
public interface CancelOrderUseCase extends UseCase<CancelOrderCommand, OrderView> {}

public record CancelOrderCommand(String orderNumber, String reason, @Nullable String note, OrderRequester requester)
        implements Command {}

public interface CategoryQueryUseCase {
    List<CategoryNodeView> tree();
    CategoryResolutionView resolve(String path);
}
```

Lệnh chứa **dữ liệu thô** (`String`, không phải `OrderNumber`): chữ ký use case không lộ kiểu domain (ARCH-12). Service đổi sang value object (`OrderNumber.parse(…)`); sai định dạng thì value object ném exception nghiệp vụ. Khi "không hợp lệ" là một kết quả bình thường chứ không phải lỗi (VD path danh mục rác → 404, 02-catalog SRS-CAT-07), factory trả `Optional` thay vì ném.

**SRS-CODE-15. Service.**

- Mỗi use case lệnh một service (`CancelOrderService implements CancelOrderUseCase`). Mỗi `…QueryUseCase` một `…QueryService`. Một service quá khoảng 300 dòng là dấu hiệu use case đang ôm việc của domain.
- `@Transactional` **chỉ** đặt ở phương thức public của service (ARCH-08). Một use case là một giao dịch. Truy vấn đặt `@Transactional(readOnly = true)`.
- Service quản trị: mọi phương thức public có `@PreAuthorize` (ARCH-05, SRS-ADM-02). "Service quản trị" là service hiện thực một use case mà controller `Admin…Controller` dùng; ARCH-05 tìm chúng bằng cách đi từ phụ thuộc của `Admin…Controller` tới interface use case rồi tới class hiện thực trong `application.service`.
- Khuôn một use case lệnh: **đổi dữ liệu thô sang value object** → **nạp** (có khoá nếu chuyển trạng thái, SRS-ORD-01) → **gọi phương thức domain** → **gọi port ra** → **lưu** → **phát sự kiện** (`publishAll(aggregate.pullDomainEvents())`) → **trả `…View`**. Logic nằm trong domain; service chỉ điều phối.
- Không bắt lỗi để nuốt. Bắt `DomainException` chỉ khi cần đổi sang lỗi khác có nghĩa hơn.

**SRS-CODE-16. Port `driven`** dùng kiểu domain trong chữ ký với kho aggregate (`Optional<Order> findByNumberForUpdate(OrderNumber)`), dùng `…View` hoặc value object với truy vấn đọc. Không dùng kiểu Spring (`Page`, `Pageable`), kiểu lưu trữ, hay kiểu của context khác. Adapter lo đổi kiểu.

**SRS-CODE-17. Truy vấn đọc** (danh sách, lọc, tìm kiếm, màn quản trị) không nạp aggregate: đi qua `…ReadPort`, adapter viết SQL bằng `JdbcClient` trả thẳng `…View`. Aggregate dùng cho thao tác **đổi** dữ liệu.

Ngoại lệ: khi kết quả đọc phải áp **luật nghiệp vụ** (ví dụ cây danh mục: danh mục ẩn kéo theo cả nhánh con, SRS-CAT-07), `…ReadPort` trả dữ liệu phẳng bằng value object (không phải aggregate), domain áp luật, service đổi sang `…View`. Luật không viết trong SQL vì adapter không chứa luật nghiệp vụ (mục 2.3). Ví dụ: `CategoryReadPort.findAllOutlines()` → `CategoryTree.from(…)` → `CategoryNodeView`.

**SRS-CODE-18. Gọi đồng bộ context khác** chạy trong giao dịch của bên gọi (propagation mặc định `REQUIRED`). Không dùng `REQUIRES_NEW` qua ranh giới module: giữ hàng phải rollback cùng đơn (SAD 7.1).

Hai ngoại lệ có tên, không thêm cái nào khác nếu chưa sửa mục này:

- Bốn use case đổi tồn kho của `inventory.stock` (`ReserveStockUseCase`, `ReleaseStockUseCase`, `ShipStockUseCase`, `ReceiveReturnUseCase`) đặt `@Transactional(propagation = MANDATORY)`: chỉ chạy trong giao dịch của bên gọi, gọi lẻ là lỗi (03-inventory).
- **Savepoint** (sinh lại mã đơn khi trùng, quay lại khi giữ hàng thiếu, 05-ordering): service dùng `TransactionTemplate` với `PROPAGATION_NESTED` (gói `org.springframework.transaction`, luật 2 cho phép). Không đặt savepoint trong adapter, vì quyết định thử lại là điều phối của service. Đã chạy thử: Boot 4.2 dùng `JdbcTransactionManager`, `nestedTransactionAllowed` mặc định `true`. Khối NESTED phải nằm trong giao dịch `@Transactional` của service (không có giao dịch ngoài thì NESTED chạy như `REQUIRED`). Trên PostgreSQL, câu lệnh lỗi mà không có savepoint làm hỏng cả giao dịch (`current transaction is aborted`), nên mọi lần thử có thể lỗi phải nằm trong khối NESTED.

**SRS-CODE-37. Gọi context khác.** Service không import context khác. Bên gọi:

1. khai port trong `application.port.driven` của mình, mô tả đúng thứ mình cần, bằng kiểu của mình (`StockPort.release(OrderId, OrderNumber, List<OrderLine>, Actor)`);
2. hiện thực port bằng adapter trong `infrastructure.adapter` (`StockAdapter`). Adapter gọi use case `driving` của bên kia và đổi kiểu qua lại.

Cùng module hay khác module đều làm như vậy. Nhờ vậy service test được bằng port giả, và đổi bên kia chỉ phải sửa một adapter.

---

## 7. Infrastructure phía vào: REST, sự kiện, tác vụ hẹn giờ

**SRS-CODE-19. Controller** (`infrastructure.restapi`).

- Chỉ làm 3 việc: kiểm định dạng (Bean Validation trên `…Request`), dựng `…Command` từ request, đổi `…View` sang `…Response`. Không `if` nghiệp vụ, không gọi port `driven` (ARCH-13).
- Đường dẫn, mã HTTP, tên trường theo bảng API trong SRS module và `api/openapi.yaml` (SRS-GEN mục 2, ADR-011).
- `…Request` đặt trong `uidto`, `…Response` đặt trong `uidto.response`. Cả hai là `record`; response có `static from(…View)`. Không trả `…View` ra JSON trực tiếp: đổi tên trường bên trong không được làm vỡ API.
- Response trả **trần**, không bọc (khác A1A, mục 1.2). Lỗi đi theo [mục 9](#9-lỗi), không try/catch để dựng lỗi.
- Bỏ trường null (SRS-GEN mục 2) bằng cấu hình chung `spring.jackson.default-property-inclusion: non_null` trong `application.yml`. Không dùng `non_empty`: mảng rỗng như `children: []` phải giữ (OpenAPI bắt buộc). Không đặt `@JsonInclude` trên từng record.
- Header `Idempotency-Key`, `If-Match` đọc ở controller, truyền vào lệnh.

**SRS-CODE-20. Kiểm dữ liệu vào ở hai lớp, không trùng nhau:**

| Lớp | Kiểm gì | Lỗi |
|---|---|---|
| `…Request` (Bean Validation) | Có hay thiếu, độ dài, khoảng giá trị, định dạng (SRS-GEN mục 8) | 400 `VALIDATION_FAILED`, `errors[].field` theo đường dẫn JSON |
| Value object, aggregate | Bất biến nghiệp vụ, luật phụ thuộc trạng thái (`OTHER` bắt buộc ghi chú, đơn ở trạng thái cho phép huỷ) | Exception trong `domain.exception`, mã lỗi trong catalogue |

Value object vẫn kiểm lại định dạng của chính nó như lưới an toàn. Lỗi bật ra ở đây nghĩa là thiếu kiểm ở request, cần thêm.

**SRS-CODE-21. Listener sự kiện** (`infrastructure.event`), mỗi phương thức gọi đúng một use case `driving` **của chính context**. Riêng listener chuyển tiếp (mục 10.2) gọi thẳng use case `driving` của context nhận, không qua port `driven`, vì không có service ở giữa để thay port giả. Hai loại:

| Loại | Annotation | Khi nào |
|---|---|---|
| Khác module, hoặc không cần cùng giao dịch | `@ApplicationModuleListener`: bất đồng bộ, sau commit, giao dịch riêng, được ghi vào `event_publication` và gửi lại bởi JOB-04 (SRS-GEN-16, 18) | Mặc định |
| Cùng module, SRS bắt buộc cập nhật **trong cùng giao dịch** | `@EventListener`: chạy ngay khi service phát, trong giao dịch của service; lỗi thì rollback cả thao tác gốc | Bảng đọc `listing` theo thay đổi của `product`, `category` (SRS-CAT-10) |

Listener `@EventListener` không được ghi vào `event_publication` và không có gửi lại (Modulith chỉ ghi cho listener giao dịch, đã chạy thử), nên chỉ dùng trong cùng module, nơi lỗi của listener nên làm hỏng cả thao tác gốc.

Với `@ApplicationModuleListener`: idempotent theo SRS-GEN-17: thao tác không áp dụng được thì ghi log rồi return, **không** ném lỗi. Ném lỗi thì sự kiện bị đánh dấu thất bại và tác vụ gửi lại chạy lại nó nhiều lần, tới khi chạm `abandon-after-attempts` thì bỏ hẳn (SRS-GEN-18, ADR-005). Chỉ ném lỗi khi lỗi tạm thời và gửi lại có ích (VD mất kết nối cơ sở dữ liệu).

**SRS-CODE-22. Tác vụ hẹn giờ** (`infrastructure.scheduler`): `@Scheduled` + khoá theo SRS-GEN-19, gọi use case. Lịch đặt trong `application.yml` (`fixedDelayString = "${shop.ordering.jobs.cancel-overdue.delay:20s}"`), không ghi cứng.

Tác vụ chạy một lần lúc khởi động (VD nạp dữ liệu mẫu `SampleProductJob`, FS-13b) cũng ở gói này, hậu tố `Job`: hiện thực `ApplicationRunner` (không dùng `@EventListener`, ARCH-16 chỉ cho ở `infrastructure.event`). Như controller, nó là adapter phía vào nên chỉ gọi port `driving`, kể cả của context khác (luật 4).

---

## 8. Infrastructure phía ra: lưu trữ, gọi context khác

**SRS-CODE-23. Bản ghi lưu trữ** (`persistence.entity`) là `record` Spring Data JDBC (ADR-014), khớp 1-1 với bảng, kiểu cột thô (`UUID`, `long`, `String`, `Instant`):

```java
@Table(schema = "ordering", name = "orders")
public record OrderJdbcEntity(@Id UUID id, String orderNumber, String status, long total, /* … */ Instant updatedAt) {}
```

Repository (`persistence.repository`) là interface `CrudRepository<OrderJdbcEntity, UUID>`, chỉ adapter dùng. `@Table(schema = …)` có sẵn trong spring-data-relational 4.2 (đã chạy thử, sinh `"ordering"."orders"`; tên chữ thường nên khớp PostgreSQL).

**SRS-CODE-24. Thêm hay sửa.** Id do ứng dụng sinh, nên `save` phải đoán bản ghi mới hay cũ (theo id, hoặc theo `@Version` null nếu có; tài liệu Spring Data, mục "Entity State Detection"). Để không phụ thuộc cách đoán:

- `…RepositoryPort` tách hai phương thức `add(…)` và `update(…)`. Adapter gọi `JdbcAggregateTemplate.insert(…)` và `update(…)`, không gọi `save(…)`.
- **Chỉ aggregate có cột `version`** (đối tượng quản trị sửa được, SRS-GEN-12): aggregate giữ `int version`, `restore` nhận nó, mapper chép sang trường `@Version Integer version` của bản ghi (cột `integer`). Service so `If-Match` với `aggregate.version()` trước khi đổi, khác thì ném lỗi 412 `PRECONDITION_FAILED`. `update` của Spring Data cũng kiểm version, không khớp (sửa đồng thời) thì ném `OptimisticLockingFailureException`, handler đổi thành 412.
- `insert`, `update` trả **bản ghi mới mang version mới** (`insert` → 0, mỗi `update` +1). Với các aggregate này, `add`, `update` của port trả `int` version mới để `…View` có đúng `ETag` và lần sửa sau không bị 412 oan.
- Aggregate **không** có cột `version` (`Order`, `StockItem`, `Payment`: đồng thời giữ bằng khoá dòng và điều kiện trạng thái, SRS-GEN-13): `add`, `update` trả `void`.

**SRS-CODE-25. Bảng con.** Khi sửa aggregate, Spring Data JDBC **xoá rồi chèn lại toàn bộ** bảng con trong `@MappedCollection` (tài liệu Spring Data, mục "Persisting Entities"). Do đó:

| Loại bảng con | Cách làm | Ví dụ |
|---|---|---|
| Sửa cùng aggregate | `@MappedCollection` | Biến thể, ảnh của sản phẩm |
| Không đổi sau khi tạo | Không đưa vào bản ghi gốc. Adapter chèn một lần trong `add`, đọc bằng `JdbcClient` | `order_line` |
| Chỉ thêm | Adapter chèn các `StatusChange` mới trong `add`/`update` | `order_status_history`, `stock_movement` |

**SRS-CODE-26. SQL viết tay** bằng `JdbcClient`, tham số có tên (`:orderNumber`), không nối chuỗi. Dùng cho: khoá dòng (`SELECT … FOR UPDATE`, `SKIP LOCKED`), cập nhật có điều kiện (ADR-004, SRS-GEN-13), idempotency (SRS-GEN-11), truy vấn đọc. SQL dài đặt trong text block cạnh phương thức dùng nó.

**SRS-CODE-27. Mapper** (`infrastructure.mapper`) viết tay, `public final class`, phương thức tĩnh `toDomain(…)` (gọi `Order.restore`) và `toEntity(…)`. Aggregate có bảng con không nằm trong bản ghi gốc (SRS-CODE-25) thì `toDomain` nhận thêm phần đó: `toDomain(OrderJdbcEntity, List<OrderLineJdbcEntity>)`. Mỗi mapper có test khứ hồi: dựng lại từ đúng những gì `toEntity` và adapter ghi ra thì bằng aggregate ban đầu.

**SRS-CODE-28. Adapter gọi context khác** (SRS-CODE-37) chỉ đổi kiểu và gọi use case `driving` của bên kia. Exception của bên kia (VD `SkuNotFoundException` từ catalog) để nguyên cho chạy lên, không bọc: nó đã mang mã lỗi đúng. Kết quả nghiệp vụ mà bên kia trả về dạng giá trị (VD `ReservationResult.Insufficient` của `ReserveStockUseCase`, 03-inventory SRS-INV-01) thì adapter đổi sang kiểu của port; service bên gọi quyết định, ví dụ ordering ném `InsufficientStockException` của chính nó (mã `INSUFFICIENT_STOCK`, kèm `errors[]`).

---

## 9. Lỗi

**SRS-CODE-29.**

- `common.domain.error.ErrorCode`: enum chứa **đúng** danh mục mã lỗi SRS-GEN mục 3.1, mỗi mã kèm số HTTP. Danh mục là một bảng mã ↔ HTTP, nên giữ chung một chỗ để không lệch. Thêm mã mới phải thêm vào SRS-GEN mục 3.1 trước.
- `common.domain.error.DomainException(ErrorCode code, String detail)`: lớp **trừu tượng**, gốc của mọi lỗi nghiệp vụ. Cần dữ liệu thêm (SKU thiếu hàng, báo giá mới khi `PRICE_CHANGED`) thì dùng `withExtension("…", value)` hoặc `withFieldError(…)`.
- Mỗi lỗi nghiệp vụ một class con trong `domain.exception` của context (SRS-CODE-38).
- `common.web.ProblemDetailsHandler` (`@RestControllerAdvice`) là handler **duy nhất** của ứng dụng, đổi sang RFC 9457 theo SRS-GEN mục 3: `DomainException` (theo mã lỗi nó mang), lỗi Bean Validation, JSON đọc không được (→ `VALIDATION_FAILED`), `OptimisticLockingFailureException` (→ 412), lỗi bảo mật, mọi lỗi khác (→ 500 `INTERNAL_ERROR`, log `ERROR` kèm `requestId`). Handler kế thừa `ResponseEntityExceptionHandler`; lỗi Spring MVC ánh xạ theo HTTP status: 400 (kể cả `MissingServletRequestParameterException`, `MethodArgumentTypeMismatchException`, có `errors[].field` là tên tham số) → `VALIDATION_FAILED`, 404 (route lạ) → `NOT_FOUND`, 405 → `METHOD_NOT_ALLOWED` (giữ header `Allow`), 406 → `NOT_ACCEPTABLE`, 413 → `PAYLOAD_TOO_LARGE`, 415 → `UNSUPPORTED_MEDIA_TYPE`. Mọi response lỗi có `code`, `requestId` (schema `Problem` của OpenAPI). Không có handler riêng cho từng module như A1A, vì mã lỗi đã nằm trong exception.

---

## 10. Sự kiện

### 10.1. Khuôn chung

**SRS-CODE-30.** Theo SRS-GEN-15 – 18. Ngoài ra:

- Sự kiện là `record` trong `domain.event`, `implements common.domain.event.DomainEvent` (`eventId`, `occurredAt`, `actor`; mục 2.5, SRS-GEN-15).
- Chỉ chứa kiểu JDK và `common.domain` (mục 3.1).
- Aggregate dựng sự kiện trong phương thức nghiệp vụ và `registerEvent(…)`, dùng `ids.next()` và `now` được truyền vào (SRS-CODE-10).
- Service phát sau khi lưu, trong giao dịch: `eventPublisher.publishAll(order.pullDomainEvents())`. `DomainEventPublisher` là interface ở `common.domain.event`; `common.messaging.SpringDomainEventPublisher` hiện thực bằng `ApplicationEventPublisher`. Modulith ghi vào `event_publication` cùng giao dịch **một dòng cho mỗi listener giao dịch** (`@ApplicationModuleListener`, `@TransactionalEventListener`); listener `@EventListener` không được ghi (ADR-005, đã chạy thử).
- Sự kiện đã phát hành là hợp đồng: thêm trường được, đổi hoặc xoá trường thì tạo sự kiện mới.

### 10.2. Sự kiện ngược chiều phụ thuộc (SRS-CODE-31)

Theo SRS-DEC-11 (bản sửa 27/11/2026). Khi `B` đã phụ thuộc `A` (gọi đồng bộ `A`), mà `A` cần phản ứng với sự kiện của `B`: `A` **không** được import sự kiện của `B`, vì Modulith tính phụ thuộc theo kiểu và sẽ báo vòng `A → B → A`.

Cách làm: **phía phát tự chuyển tiếp**. `B` nghe chính sự kiện của mình trong `infrastructure.event`, rồi gọi use case `driving` của `A`. Phụ thuộc chỉ còn `B → A`, đúng chiều đã có.

```java
// payment/payment/domain/event/PaymentSucceeded.java
public record PaymentSucceeded(UUID eventId, Instant occurredAt, Actor actor,
                               UUID orderId, UUID paymentId, long amount) implements DomainEvent {}

// payment/payment/infrastructure/event/PaymentEventListener.java
@Component
class PaymentEventListener {
    private final ConfirmOrderPaymentUseCase confirmOrderPayment;      // ordering.order.application.port.driving

    PaymentEventListener(ConfirmOrderPaymentUseCase confirmOrderPayment) {
        this.confirmOrderPayment = confirmOrderPayment;
    }

    @ApplicationModuleListener
    void on(PaymentSucceeded event) {                                   // SRS-ORD-16
        confirmOrderPayment.execute(new ConfirmOrderPaymentCommand(
                event.eventId(), event.orderId(), event.paymentId(), event.amount()));
    }
}
```

Vẫn giữ đủ tính chất của sự kiện: chạy sau commit, giao dịch riêng, gửi lại khi lỗi (SRS-GEN-16 – 18). Use case bên `A` vẫn phải idempotent theo `eventId` (SRS-GEN-17).

Áp vào SAD 6.3: `PaymentSucceeded` (payment chuyển tiếp sang `ordering`), `StockStatusChanged` (inventory chuyển tiếp sang `catalog`).

---

## 11. Java chung

**SRS-CODE-32.**

| Chủ đề | Quy ước |
|---|---|
| Phiên bản | Java 25. Dùng `record`, `sealed`, `switch` pattern, text block. `var` chỉ khi kiểu đã rõ ở vế phải |
| Lombok, MapStruct | **Không dùng.** Record thay getter, constructor; mapper viết tay dễ đọc, dễ debug, không sinh code ngầm |
| Inject | Chỉ qua constructor, trường `private final`. Không `@Autowired` trên trường hay setter (ARCH-09) |
| Phạm vi truy cập | Class trong `application.service`, `infrastructure.restapi` (controller), `infrastructure.adapter`, `infrastructure.event`, `infrastructure.scheduler` để **package-private**: không gói nào cần thấy chúng (ARCH-11). Các gói khác `public` vì được dùng từ gói khác |
| Bean | `@Service` cho service; `@RestController`; `@Component` cho adapter, listener, tác vụ. Không `@Repository` (chỉ để dịch lỗi của JPA, ở đây không cần). **Một cách duy nhất** (SRS-DEC-16): không đăng ký service hay adapter bằng phương thức `@Bean`. `@Bean` chỉ dùng cho đối tượng của thư viện (`Clock`, `RestClient`, `TransactionTemplate`). `UuidV7IdGenerator` là `@Component` trong `common.id` |
| Null | Mỗi gói có class đều có `@NullMarked` (JSpecify) trong `package-info.java` (ARCH-22; `@NullMarked` không lan xuống gói con): mặc định không null, chỗ có thể null đánh `@Nullable`. Tìm một thứ có thể không có thì trả `Optional`; không dùng `Optional` làm tham số hay trường |
| Thời gian | Inject `java.time.Clock` (kiểu của JDK, bean khai ở `common.time`), lấy `Instant` rồi truyền vào domain. Không `LocalDateTime` cho thời điểm; ngày theo giờ Việt Nam tính bằng `ZoneId.of("Asia/Ho_Chi_Minh")` (SRS-GEN mục 8) |
| Tiền | `common.domain.valueobject.Money`, không dùng `long` trần trong domain, không dùng `double` ở bất kỳ đâu |
| Collection | Trả `List.copyOf`, `Set.copyOf`. Không trả `null` thay collection rỗng |
| Log | SLF4J, `private static final Logger log = LoggerFactory.getLogger(X.class)`. Dữ liệu thêm qua MDC/structured logging (SRS-GEN-20). Không log dữ liệu cấm (SRS-GEN-21). `ERROR` chỉ cho việc cần người xử lý |
| Cấu hình kỹ thuật | `@ConfigurationProperties` là `record` trong `infrastructure.config`, tiền tố `shop.<module>`, có `@Validated`, đăng ký bằng `@ConfigurationPropertiesScan` trên `ShopApplication`. Cấu hình nghiệp vụ `CFG-` đọc qua use case của `settings.setting`, không đặt trong `application.yml` |
| Comment | Ghi **vì sao**, kèm mã yêu cầu (`// RULE-ORD-04`, `// SRS-ORD-16`). Không ghi lại điều code đã nói |
| Định dạng | Palantir Java Format qua Spotless (4 space, 120 cột), chạy `spotless:check` trong CI. Import không dùng `*` |

---

## 12. Test

**SRS-CODE-33.** Theo [11-kiem-thu](11-kiem-thu.md). Test đặt **cùng gói** với class được test:

| Tầng | Đặt ở | Tên class | Chạy bằng |
|---|---|---|---|
| Domain | `…domain.model`, `…domain.valueobject` | `OrderTest`, `CategoryTreeTest` | Surefire (`mvn test`), không Spring |
| Service (khi điều phối phức tạp) | `…application.service` | `CancelOrderServiceTest` | Surefire, port giả viết tay (không mock framework cho port đơn giản) |
| Mapper | `…infrastructure.mapper` | `OrderMapperTest` | Surefire |
| Adapter lưu trữ | `…infrastructure.adapter` | `OrderPersistenceAdapterIT`, `CategoryReadJdbcAdapterIT` | Failsafe (`mvn verify`), `@DataJdbcTest` + Testcontainers |
| Web | `…infrastructure.restapi` | `CategoryControllerTest` | `@WebMvcTest`, use case giả |
| Module | Gói gốc module | `OrderingModuleIT` | Failsafe, `@ApplicationModuleTest` + Testcontainers |
| API đầy đủ | `com.fashionshop.api` (mọi `…ApiIT`, kể cả của `common`) | `StatusApiIT`, `CategoryApiIT`, `CheckoutApiIT` | Failsafe, ứng dụng đầy đủ |
| Kiến trúc | `com.fashionshop.architecture` | `ModularityTest`, `LayerRulesTest`, `CommonRulesTest`, `CodingRulesTest` | Surefire |
| `common` | Cùng gói với class (`common.web`, …) | `ProblemDetailsHandlerTest`, `RequestIdFilterTest` | Surefire |

- Hậu tố `IT` cho test cần container; `Test` cho test không cần. Nhờ vậy `mvn test` chạy trong vài giây.
- Builder dữ liệu ở `src/test/java/com/fashionshop/<module>/<context>/fixtures/`, tên `<Danh từ>Fixtures` với phương thức `anOrder()`, `aPlacedCodOrder()` (SRS-TST-02).
- Thời gian trong test dùng `Clock.fixed` hoặc clock tự điều khiển, không `Thread.sleep`.
- Một container PostgreSQL và một Redis dùng chung cho cả lần chạy, ghim tag ảnh khớp production (`postgres:18`, `redis:<bản đang dùng>`), không dùng `latest`.
- Fixtures được gọi `restore(…)` để dựng aggregate ở trạng thái bất kỳ: ArchUnit chỉ nạp class main (ARCH-10 không áp cho test).

Cấu hình test dùng chung, ở `src/test/java/com/fashionshop/`:

| Class | Dùng cho | Nội dung |
|---|---|---|
| `TestcontainersConfiguration` | Mọi `…IT` | `public class` (được import từ gói con), `@TestConfiguration(proxyBeanMethods = false)`, bean `PostgreSQLContainer` và Redis có `@ServiceConnection` |
| `WebSliceTestConfiguration` | `@WebMvcTest` | `public class`, `@Import` `SecurityConfig`, `ProblemDetailsHandler`, `RequestIdFilter`, `UuidV7IdGenerator` (filter cần), `Clock` cố định (hằng `NOW`); thêm `SessionPrincipalResolver` khi lát customer hoặc ordering tạo nó |

- `@ApplicationModuleTest` mặc định chỉ nạp module đang test. Bean của `common` (`Clock`, `IdGenerator`, `DomainEventPublisher`) cần thiết, nên test module khai `@ApplicationModuleTest(extraIncludes = "common")`; module phụ thuộc module khác dùng thêm `mode = BootstrapMode.DIRECT_DEPENDENCIES`, hoặc thay port gọi module khác bằng `@MockitoBean`. Đã chạy thử với Modulith 2.2: module `OPEN` **không** được nạp tự động, kể cả ở `DIRECT_DEPENDENCIES`, nên luôn khai `extraIncludes = "common"`.
- IT của adapter dùng `@DataJdbcTest` + `@Import(TestcontainersConfiguration.class, <Adapter>.class)`: slice JDBC không quét `@Component`.

---

## 13. Kiểm tra tự động

ARCH-01 – 07 định nghĩa ở [11-kiem-thu mục 2](11-kiem-thu.md#2-test-kiến-trúc); ARCH-08 trở đi định nghĩa **chỉ ở đây** (11-kiem-thu không chép lại).

**Phạm vi luật ArchUnit** (cách test xác định context và tầng, để luật không báo nhầm):

- Chỉ nạp class main (`ImportOption.DoNotIncludeTests`). `package-info` vẫn được nạp (annotation của gói đọc từ nó, ARCH-22), nhưng **không lấy làm đối tượng** của các luật về phụ thuộc và tên (nó mang `@NamedInterface`, `@ApplicationModule` của Modulith).
- Luật về tầng của context gọi `.allowEmptyShould(true)`: ở walking skeleton chưa có context nào, luật không khớp class nào nhưng không được đỏ. Không tắt toàn cục (`archRule.failOnEmptyShould`), để luật gõ sai mẫu gói vẫn bị phát hiện ở `common`.
- Chia class test: `ModularityTest` (ARCH-01, `ApplicationModules.verify()`), `LayerRulesTest` (ARCH-02, 03, 05, 08, 10 – 18, 20, 23), `CommonRulesTest` (ARCH-04, 19), `CodingRulesTest` (ARCH-09, 21, 22). ARCH-06, 07 thêm vào `LayerRulesTest` ở lát inventory, payment.
- **Context** là gói `com.fashionshop.<module>.<context>` với `<module>` khác `common`. Danh sách module và context là hằng trong test, khớp bảng SRS-CODE-36; context lạ làm ARCH-14 đỏ.
- Luật về tầng viết theo gói đầy đủ `com.fashionshop.(*).(*).<tầng>..` (VD `com.fashionshop.(*).(*).domain..`), **không** dùng `..domain..`, vì `..domain..` khớp cả `common.domain.usecase`.
- `common` chịu ARCH-04, 09, 16, 19 và ARCH-21, 22. Các luật về tầng của context không áp cho `common`.

| ID | Quy tắc | Công cụ |
|---|---|---|
| ARCH-08 | `@Transactional` (đặt trực tiếp) chỉ có ở `application.service`. `@ApplicationModuleListener` có sẵn giao dịch (meta-annotation), không tính | ArchUnit |
| ARCH-09 | Không trường hay setter nào có `@Autowired`, `@Value`, `@Inject` | ArchUnit |
| ARCH-10 | Chỉ `infrastructure.mapper` gọi `restore(…)` của aggregate | ArchUnit |
| ARCH-11 | Class trong `application.service`, `infrastructure.adapter`, `infrastructure.event`, `infrastructure.scheduler` và đúng gói `infrastructure.restapi` (không tính `uidto`) không `public` | ArchUnit |
| ARCH-12 | `application.dto` và `application.port.driving` chỉ phụ thuộc JDK, `org.jspecify..`, `common.domain..` và `application.dto` **của chính context** | ArchUnit |
| ARCH-13 | `infrastructure.restapi` không phụ thuộc `application.port.driven` | ArchUnit |
| ARCH-14 | Gói gốc module chỉ có `package-info`. Gói cấp hai là context có trong danh sách SRS-CODE-36; trong context chỉ có các gói ở mục 2.3, không gói con nào dưới `port.driving`, `dto`, `domain.event` | ArchUnit |
| ARCH-15 | Tên class đúng hậu tố theo gói (bảng ở SRS-CODE-07) | ArchUnit |
| ARCH-16 | `@RestController`, `@Controller` chỉ ở `infrastructure.restapi` và `common.(*).restapi`. `@ApplicationModuleListener`, `@EventListener`, `@TransactionalEventListener` chỉ ở `infrastructure.event` và `common..`. `@Scheduled` chỉ ở `infrastructure.scheduler` và `common..`. `@ConfigurationProperties` chỉ ở `infrastructure.config` và `common..` (SRS-DEC-13) | ArchUnit |
| ARCH-17 | `domain` của một context không phụ thuộc gói nào của context khác (luật 3) | ArchUnit, điều kiện tự viết so context nguồn và đích |
| ARCH-18 | Phụ thuộc sang context khác chỉ từ `infrastructure`, và chỉ tới `application.port.driving`, `application.dto`, `domain.event` của context đó (luật 4, 5) | ArchUnit, điều kiện tự viết |
| ARCH-19 | `common.domain` chỉ phụ thuộc JDK, `org.jspecify..` và chính nó; các khối con `common.(*)` không phụ thuộc vòng (luật 7) | ArchUnit |
| ARCH-20 | Các context không phụ thuộc vòng, kể cả trong cùng module (SRS-CODE-36): `slices().matching("com.fashionshop.(*).(*)..").that(<namePart(1) khác "common">).should().beFreeOfCycles()` | ArchUnit |
| ARCH-21 | Không phương thức `@Bean` nào trả kiểu nằm trong `application.service` hoặc `infrastructure.restapi`, `.adapter`, `.event`, `.scheduler` (SRS-CODE-32, SRS-DEC-16) | ArchUnit |
| ARCH-22 | Mọi gói có class trong `com.fashionshop` (kể cả gói gốc chứa `ShopApplication`) có `@NullMarked` trên `package-info` (`JavaPackage.isAnnotatedWith`) | ArchUnit |
| ARCH-23 | Tên đơn của interface trong `persistence.repository` không trùng nhau toàn ứng dụng (tên bean của Spring Data) | ArchUnit |
| FMT-01 | Định dạng code | Spotless `check` |
| HOOK-01 | Git hook bằng lefthook (`lefthook.yml` ở gốc repo, SRS-DEC-15). Pre-commit: `gitleaks` quét phần đã stage, Spotless kiểm file Java đã đổi. Pre-push: `./mvnw test` (Surefire, không container). Không dùng `--no-verify` | lefthook |
| SCAN-01 | `gitleaks` quét toàn repo trong CI, chạy lại cả FMT-01 vì hook có thể bị bỏ qua (SRS-DEC-15) | gitleaks |
| BLD-01 | Java ≥ 25, Maven ≥ 3.9, không phụ thuộc trùng phiên bản | Maven Enforcer |

---

## 14. Lát cắt mẫu: khách huỷ đơn (US-23)

Một lát cắt đi qua mọi tầng, theo SRS-ORD-14, T5/T7. Rút gọn phần lặp; import bỏ qua. Context: `ordering.order`.

### 14.1. Luồng

```text
POST /api/v1/orders/{orderNumber}/cancellation        { "reason": "CHANGED_MIND", "note": null }
 → OrderController (restapi)        kiểm request, chép SessionPrincipal sang OrderRequester → CancelOrderCommand (dữ liệu thô)
 → CancelOrderUseCase (driving)     interface
 → CancelOrderService (service)     @Transactional
     → OrderNumber.parse, CancelReason.parse                  sai → 400 VALIDATION_FAILED (InvalidOrderNumberException, InvalidCancelReasonException)
     → OrderViews.viewerOf(requester)                         dựng Viewer (value object)
     → OrderRepositoryPort.findByNumberForUpdate              SELECT … FOR UPDATE (SRS-ORD-01)
     → order.isVisibleTo(viewer)                              không → OrderNotFoundException, 404 (SRS-ORD-11)
     → order.cancelByCustomer(…)                              sai trạng thái → 409; ghi OrderCancelled
     → StockPort.release                                      → StockAdapter → ReleaseStockUseCase của inventory (MANDATORY)
     → OrderRepositoryPort.update                             sửa orders, chèn order_status_history
     → eventPublisher.publishAll(order.pullDomainEvents())    → bảng sự kiện Modulith, cùng giao dịch
 ← 200 OrderResponse
Sau commit: payment nghe OrderCancelled (hoàn tiền nếu đã trả, US-23 #2), notification gửi email (US-23 #1)
```

### 14.2. Domain

```java
// ordering/order/domain/model/Order.java
public final class Order extends AggregateRoot<OrderId> {
    private final OrderId id;
    private final OrderNumber number;
    private final @Nullable CustomerId customerId;
    private final Email email;
    private OrderStatus status;
    private @Nullable CancelReason cancelReason;
    private @Nullable PaymentId paidPaymentId;                                   // id do ordering tự khai (mục 3.1)
    private final List<OrderLine> lines;
    private final List<StatusChange> newStatusChanges = new ArrayList<>();   // StatusChange: record trong domain.valueobject, có id

    private Order(/* mọi trường */) { /* gán */ }

    public static Order place(OrderId id, OrderNumber number, /* … */ Instant now, IdGenerator ids) { /* T1/T2 */ }

    /** Chỉ infrastructure.mapper dùng (ARCH-10). */
    public static Order restore(/* mọi trường */) { return new Order(/* … */); }

    public boolean isVisibleTo(Viewer viewer) {                                         // SRS-ORD-11
        return viewer.recentOrderNumbers().contains(number)
            || (customerId != null && customerId.equals(viewer.customerId()))
            || (viewer.verifiedEmail() != null && viewer.verifiedEmail().equals(email));
    }

    public void cancelByCustomer(CancelReason reason, @Nullable String note, Actor actor, Instant now, IdGenerator ids) {
        if (!reason.isAllowedFor(ActorType.CUSTOMER)) {                                  // SRS-ORD-02
            throw new InvalidCancelReasonException(reason);
        }
        if (reason == CancelReason.OTHER && (note == null || note.isBlank())) {
            throw new CancelNoteRequiredException();
        }
        if (status != OrderStatus.AWAITING_PAYMENT && status != OrderStatus.PLACED) {     // T5, T7
            throw new InvalidOrderTransitionException(status, OrderStatus.CANCELLED);
        }
        OrderStatus previous = status;
        changeStatus(OrderStatus.CANCELLED, reason.name(), note, actor, now, ids);
        this.cancelReason = reason;
        registerEvent(new OrderCancelled(ids.next(), now, actor, id.value(), number.value(),     // SRS-ORD-03
                previous.name(), reason.name(), "CUSTOMER", paidPaymentId == null ? null : paidPaymentId.value()));
    }

    private void changeStatus(OrderStatus to, @Nullable String reason, @Nullable String note, Actor actor, Instant now,
                              IdGenerator ids) {
        newStatusChanges.add(new StatusChange(ids.next(), status, to, reason, note, actor, now));   // RULE-ORD-03
        this.status = to;
    }

    @Override
    public OrderId id() { return id; }
    public List<StatusChange> newStatusChanges() { return List.copyOf(newStatusChanges); }
    public List<OrderLine> lines() { return List.copyOf(lines); }
    public OrderStatus status() { return status; }
    // các getter khác
}

// ordering/order/domain/exception/InvalidOrderTransitionException.java
public class InvalidOrderTransitionException extends DomainException {
    public InvalidOrderTransitionException(OrderStatus from, OrderStatus to) {
        super(ErrorCode.INVALID_STATE_TRANSITION, "Đơn không chuyển được từ " + from + " sang " + to);
    }
}

// ordering/order/domain/valueobject/CustomerId.java — id khách do ordering tự khai (mục 3.1), không import của customer
public record CustomerId(UUID value) implements ValueObject {}

// ordering/order/domain/valueobject/Viewer.java — ai đang xem đơn (SRS-ORD-11)
public record Viewer(Actor actor, Set<OrderNumber> recentOrderNumbers,
                     @Nullable CustomerId customerId, @Nullable Email verifiedEmail) implements ValueObject {}

// ordering/order/domain/event/OrderCancelled.java
public record OrderCancelled(UUID eventId, Instant occurredAt, Actor actor, UUID orderId, String orderNumber,
                             String previousStatus, String reason, String cancelledBy, @Nullable UUID paidPaymentId)
        implements DomainEvent {}
```

### 14.3. Application

```java
// ordering/order/application/port/driving/CancelOrderUseCase.java
public interface CancelOrderUseCase extends UseCase<CancelOrderCommand, OrderView> {}

// ordering/order/application/dto/CancelOrderCommand.java
public record CancelOrderCommand(String orderNumber, String reason, @Nullable String note, OrderRequester requester)
        implements Command {}

// ordering/order/application/dto/OrderRequester.java — người gửi yêu cầu, dữ liệu thô từ phiên
public record OrderRequester(Actor actor, Set<String> recentOrderNumbers,
                             @Nullable UUID customerId, @Nullable String verifiedEmail) {}

// ordering/order/application/port/driven/StockPort.java
public interface StockPort {
    void release(OrderId orderId, OrderNumber number, List<OrderLine> lines, Actor actor);   // stock_movement cần mã đơn, người làm
}

// ordering/order/application/service/CancelOrderService.java
@Service
class CancelOrderService implements CancelOrderUseCase {
    private final OrderRepositoryPort orders;
    private final StockPort stock;
    private final DomainEventPublisher eventPublisher;
    private final IdGenerator ids;
    private final Clock clock;

    CancelOrderService(OrderRepositoryPort orders, StockPort stock, DomainEventPublisher eventPublisher,
                       IdGenerator ids, Clock clock) { /* gán */ }

    @Override
    @Transactional
    public OrderView execute(CancelOrderCommand command) {
        OrderNumber number = OrderNumber.parse(command.orderNumber());
        CancelReason reason = CancelReason.parse(command.reason());
        Viewer viewer = OrderViews.viewerOf(command.requester());
        Order order = orders.findByNumberForUpdate(number)
                .filter(found -> found.isVisibleTo(viewer))
                .orElseThrow(() -> new OrderNotFoundException(number));

        order.cancelByCustomer(reason, command.note(), viewer.actor(), clock.instant(), ids);

        stock.release(order.id(), order.number(), order.lines(), viewer.actor());
        orders.update(order);                                                 // Order không có cột version (SRS-CODE-24)
        eventPublisher.publishAll(order.pullDomainEvents());
        return OrderViews.from(order);
    }
}
```

`OrderViews` là class tĩnh package-private trong `application.service`, đổi qua lại giữa dto và domain cho các service của context. Không đặt `from(Order)` trong `OrderView`, vì như vậy dto phụ thuộc domain (ARCH-12). Phép đổi chỉ một service dùng (thường là Command → value object, vì mỗi Command chỉ một service nhận) để `private static` trong service đó; phép đổi nhiều service dùng (domain → `…View`, `viewerOf`) mới đưa vào `<Aggregate>Views`. Đọc chuỗi thô (enum, số tiền) là việc của value object (`parse`, `of`, SRS-CODE-11), không viết trong service.

### 14.4. Infrastructure phía vào

```java
// ordering/order/infrastructure/restapi/OrderController.java
@RestController
@RequestMapping("/api/v1/orders")
class OrderController {
    private final CancelOrderUseCase cancelOrder;

    OrderController(CancelOrderUseCase cancelOrder) { this.cancelOrder = cancelOrder; }

    @PostMapping("/{orderNumber}/cancellation")
    OrderResponse cancel(@PathVariable String orderNumber,
                         @Valid @RequestBody CancelOrderRequest body,
                         SessionPrincipal who) {                          // common.security dựng từ phiên
        var command = new CancelOrderCommand(orderNumber, body.reason(), body.note(), requesterOf(who));
        return OrderResponse.from(cancelOrder.execute(command));
    }

    private static OrderRequester requesterOf(SessionPrincipal who) {
        return new OrderRequester(who.actor(), who.recentOrderNumbers(), who.customerId(), who.verifiedEmail());
    }
}

// ordering/order/infrastructure/restapi/uidto/CancelOrderRequest.java
public record CancelOrderRequest(
        @NotBlank @Size(max = 40) String reason,          // lý do nào hợp lệ cho ai là luật domain (CancelReason, SRS-CODE-20)
        @Size(max = 500) @Nullable String note) {}
```

`SessionPrincipal` do `common.security` dựng từ phiên (SRS-GEN-08). Controller chép dữ liệu thô sang `OrderRequester` (dto); service dựng `Viewer` (value object) từ đó.

### 14.5. Infrastructure phía ra

```java
// ordering/order/infrastructure/adapter/OrderPersistenceAdapter.java
@Component
class OrderPersistenceAdapter implements OrderRepositoryPort {
    private final JdbcClient jdbc;
    private final JdbcAggregateTemplate aggregates;

    OrderPersistenceAdapter(JdbcClient jdbc, JdbcAggregateTemplate aggregates) { /* gán */ }

    @Override
    public Optional<Order> findByNumberForUpdate(OrderNumber number) {
        return jdbc.sql("SELECT id FROM ordering.orders WHERE order_number = :number FOR UPDATE")
                .param("number", number.value())
                .query(UUID.class)
                .optional()
                .map(id -> OrderMapper.toDomain(
                        Objects.requireNonNull(aggregates.findById(id, OrderJdbcEntity.class)), loadLines(id)));   // vừa khoá dòng nên chắc chắn có
    }

    @Override
    public void add(Order order) {
        aggregates.insert(OrderMapper.toEntity(order));
        insertLines(order);                                                 // order_line: chèn một lần (SRS-CODE-25)
        appendHistory(order);
    }

    @Override
    public void update(Order order) {
        aggregates.update(OrderMapper.toEntity(order));
        appendHistory(order);
    }

    private void appendHistory(Order order) {
        for (StatusChange change : order.newStatusChanges()) {
            jdbc.sql("""
                    INSERT INTO ordering.order_status_history
                      (id, order_id, from_status, to_status, reason, note, actor_type, actor_id, created_at)
                    VALUES (:id, :orderId, :from, :to, :reason, :note, :actorType, :actorId, :at)
                    """)
                .param("id", change.id()) /* … id do domain sinh (SRS-CODE-10) */
                .update();
        }
    }
    // loadLines, insertLines
}

// ordering/order/infrastructure/adapter/StockAdapter.java
@Component
class StockAdapter implements StockPort {
    private final ReleaseStockUseCase releaseStock;                         // inventory.stock.application.port.driving

    StockAdapter(ReleaseStockUseCase releaseStock) { this.releaseStock = releaseStock; }

    @Override
    public void release(OrderId orderId, OrderNumber number, List<OrderLine> lines, Actor actor) {
        releaseStock.execute(new ReleaseStockCommand(orderId.value(), number.value(), lines.stream()
                .map(line -> new StockLine(line.skuId().value(), line.quantity()))     // SkuId của ordering
                .toList(), actor));
    }
}
```

### 14.6. Test cho lát cắt này

| Test | Tầng | Kiểm |
|---|---|---|
| `OrderTest.US23_AC1_huy_don_COD_o_PLACED` | Domain | Trạng thái `CANCELLED`, có `StatusChange`, `pullDomainEvents()` có một `OrderCancelled` |
| `OrderTest.US23_AC3_khong_huy_duoc_don_CONFIRMED` | Domain | `InvalidOrderTransitionException` |
| `OrderTest.tu_choi_huy_khi_ly_do_OTHER_thieu_ghi_chu` | Domain | `CancelNoteRequiredException` |
| `OrderingModuleIT.US23_AC1_huy_don_nha_hang_va_phat_OrderCancelled` | Module | Tồn kho khả dụng tăng lại; `Scenario` của Modulith thấy `OrderCancelled` |
| `OrderingModuleIT.US23_AC4_nhan_vien_xac_nhan_cung_luc_khach_huy_chi_mot_thanh_cong` | Module | Hai luồng song song: đúng một thành công, một nhận `INVALID_STATE_TRANSITION` |
| `OrderControllerTest.huy_don_cua_nguoi_khac_tra_404` | Web | 404, body Problem Details |
| `OrderMapperTest.khu_hoi_giu_nguyen_du_lieu` | Mapper | `toDomain(toEntity(x), dòng của x)` bằng `x` |

---

## 15. Module chỉ có một context

`settings`, `content`, `audit`, `location`, `notification` có nghiệp vụ đơn giản. Bản 1.0 cho các module này gộp `domain` và `application` thành gói `core`. Bản 2.0 **bỏ** khuôn rút gọn: các module này cũng có một context đủ ba tầng, chỉ tạo những gói thật sự dùng (SRS-CODE-03).

```text
settings/
├── package-info.java                      @ApplicationModule(allowedDependencies = "common")
└── setting/
    ├── domain/
    │   ├── model/                         Setting, SettingKey (enum CFG-)
    │   ├── event/                         SettingChanged
    │   └── exception/                     SettingOutOfRangeException
    ├── application/
    │   ├── port/driving/                  SettingQueryUseCase (đọc CFG-, SRS-GEN mục 9),
    │   │                                  UpdateSettingUseCase
    │   ├── port/driven/                   SettingRepositoryPort
    │   ├── service/                       SettingQueryService, UpdateSettingService (@PreAuthorize)
    │   └── dto/                           SettingView, UpdateSettingCommand
    └── infrastructure/
        ├── restapi/                       AdminSettingController, uidto/…
        ├── persistence/entity/            SettingJdbcEntity
        ├── persistence/repository/        SettingJdbcRepository
        ├── adapter/                       SettingPersistenceAdapter (cache 30 giây ở đây: @Cacheable khi đọc, @CacheEvict khi ghi)
        └── mapper/                        SettingMapper
```

Cache đặt ở adapter, không ở service: luật 2 không cho `application` dùng Spring cache, và cache là chuyện lưu trữ. Module khác đọc cấu hình bằng cách khai port riêng (`ShippingSettingsPort` của ordering) và adapter gọi `SettingQueryUseCase` (SRS-CODE-37). Mọi quy ước khác áp như module nhiều context.
