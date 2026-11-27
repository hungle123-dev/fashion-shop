# 12. Quy ước code backend

| Mục | Nội dung |
|---|---|
| Phiên bản | 1.0. **Đã duyệt toàn bộ 27/11/2026.** CODE-Q1 – Q6 thành SRS-DEC-11 – 16; mục 2 – 15 duyệt cùng ngày. Khi code thấy chỗ vướng thì sửa file này kèm lý do |
| Phạm vi | Backend Java (Spring Boot 4.2, Spring Modulith 2.2). Quy ước frontend viết ở file riêng khi tới chặng frontend |
| Đầu vào | [SAD](../02-architecture/SAD.md) mục 6.2 – 6.4, [ADR-002](../02-architecture/adr/ADR-002-hexagonal-va-kiem-tra-ranh-gioi.md), [ADR-005](../02-architecture/adr/ADR-005-outbox-chua-dung-broker.md), [ADR-014](../02-architecture/adr/ADR-014-spring-data-jdbc.md), [01-quy-uoc-chung](01-quy-uoc-chung.md), [11-kiem-thu](11-kiem-thu.md) |
| Cập nhật | 27/11/2026 |

SAD 6.4 quy định module chia thành tầng nào. File này quy định **viết gì vào tầng nào, đặt tên ra sao, theo khuôn nào**, để hai người code cùng một use case ra cùng một cấu trúc. Phần nào có mã `SRS-CODE-` là bắt buộc. Phần nào kiểm được bằng máy đều có test kiến trúc hoặc công cụ ở [mục 13](#13-kiểm-tra-tự-động).

## Mục lục

1. [Điểm cần duyệt trước khi code](#1-điểm-cần-duyệt-trước-khi-code)
2. [Cấu trúc gói của một module](#2-cấu-trúc-gói-của-một-module)
3. [Quy tắc phụ thuộc và khai báo Modulith](#3-quy-tắc-phụ-thuộc-và-khai-báo-modulith)
4. [Đặt tên](#4-đặt-tên)
5. [Domain](#5-domain)
6. [Application](#6-application)
7. [Adapter vào: web, sự kiện, tác vụ hẹn giờ](#7-adapter-vào-web-sự-kiện-tác-vụ-hẹn-giờ)
8. [Adapter ra: lưu trữ, gọi module khác](#8-adapter-ra-lưu-trữ-gọi-module-khác)
9. [Lỗi](#9-lỗi)
10. [Sự kiện](#10-sự-kiện)
11. [Java chung](#11-java-chung)
12. [Test](#12-test)
13. [Kiểm tra tự động](#13-kiểm-tra-tự-động)
14. [Module mẫu: khách huỷ đơn (US-23)](#14-module-mẫu-khách-huỷ-đơn-us-23)
15. [Module CRUD đơn giản](#15-module-crud-đơn-giản)

---

## 1. Điểm cần duyệt trước khi code

Viết quy ước này đòi hỏi phải đối chiếu SAD với cách Spring Modulith 2.2 hoạt động thật. Có hai điểm SAD 0.4 chưa tính tới. Cả hai sẽ làm `ApplicationModules.verify()` (ARCH-01) báo lỗi ngay ở walking skeleton.

| ID | Vấn đề | Bằng chứng | Đề xuất | Phải sửa thêm |
|---|---|---|---|---|
| CODE-Q1 | **Vòng phụ thuộc qua kiểu sự kiện.** Modulith tính vòng theo **phụ thuộc kiểu**, không theo lời gọi. Listener nhận `PaymentSucceeded` thì `ordering` phụ thuộc `payment`. SAD 6.2 có hai vòng: `payment → ordering` (gọi đồng bộ, nghe `OrderCancelled`) cộng `ordering → payment` (nghe `PaymentSucceeded`); `inventory → catalog` (gọi đồng bộ, nghe `SkuCreated`) cộng `catalog → inventory` (nghe `StockStatusChanged`) | Maintainer Spring Modulith trả lời issue [#1981](https://github.com/spring-projects/spring-modulith/issues/1981) (19/11/2026): vòng tính theo phụ thuộc kiểu, vòng qua kiểu sự kiện "là vấn đề và phải bị báo lỗi". Issue đóng với nhãn "works as designed". PR #2022 xin bỏ cạnh listener khỏi phép kiểm bị từ chối | **[ĐỀ XUẤT]** Phía nghe khai báo một interface trong `api.events` của chính nó; sự kiện của phía phát `implements` interface đó. Đây là cách maintainer gợi ý. Cụ thể ở [mục 10.2](#102-sự-kiện-ngược-chiều-phụ-thuộc-srs-code-31). Như vậy chiều phụ thuộc luôn đi theo chiều gọi đồng bộ: `payment → ordering`, `inventory → catalog` | SAD 6.2 (ghi chú chiều phụ thuộc kiểu), SAD 6.3, 05-ordering mục 6, 02-catalog (phần nghe `StockStatusChanged`) |
| CODE-Q2 | **Gói `api` mặc định là nội bộ.** Modulith coi **gói gốc** của module là API. Mọi gói con, kể cả `ordering.api`, là nội bộ. `shared`, `platform` cũng bị coi là module, vì là gói con trực tiếp của `com.fashionshop` | Tài liệu Spring Modulith 2.2, mục "Named Interfaces": "an application module's base package is considered the API package and thus is the only package to allow incoming dependencies from other modules" | Đánh dấu `@NamedInterface` cho `api` và `api.events`, khai báo phụ thuộc theo cú pháp `"module :: tên"`. `shared` là **một gói phẳng** (không có gói con). `platform` lộ ra từng gói con bằng named interface. Chi tiết ở [mục 3.2](#32-khai-báo-modulith-srs-code-04--06) | SAD 6.4 (ghi chú), SRS-GEN-01 |

**Đã duyệt 26/11/2026:** CODE-Q1 thành `SRS-DEC-11`, CODE-Q2 thành `SRS-DEC-12` trong [README](README.md). Đã sửa SAD 0.5 (mục 6.2, 6.3, 6.4), 01 (SRS-GEN-01, 15), 02 (SRS-CAT-10, mục 8), 03 (SRS-INV-06), 05 (SRS-ORD-16), 06 (chỗ phát `PaymentSucceeded`, mục 11), 11 (ARCH-01).

### Bổ sung 27/11/2026: học từ một dự án thực tế

Đối chiếu với một dự án Spring Boot đang chạy production, dùng cùng kiến trúc DDD + Hexagonal + Clean Architecture (dự án của công ty, không ghi tên). Có hai điểm dự án đó làm tốt và quy ước này chưa có. Có thêm hai điểm dự án đó gặp sự cố, quy ước này nên chặn trước. Cả bốn điểm đã được duyệt, xem đoạn ngay sau bảng.

Một quy tắc của dự án đó đã có sẵn ở đây nên không tách thành điểm riêng: "module khác chỉ được nghe domain event, không đụng model". Quy tắc này đã được ARCH-01 bảo đảm, vì `api` và `api.events` chỉ chứa interface và record sự kiện (SRS-DEC-12).

| ID | Vấn đề | Bằng chứng | Đề xuất | Phải sửa thêm |
|---|---|---|---|---|
| CODE-Q3 | **Annotation có thể nằm sai tầng.** ARCH-15 kiểm tên class theo gói, nhưng không kiểm annotation. Một class gắn `@RestController` hay `@Scheduled` mà tên không theo hậu tố, đặt trong `application.service`, vẫn lọt | Dự án tham khảo có test "`@RestController` chỉ nằm trong gói `restapi`" | **[ĐỀ XUẤT]** Thêm ARCH-16: `@RestController`, `@Controller` chỉ trong `..adapter.in.web..`; `@ApplicationModuleListener`, `@EventListener` chỉ trong `..adapter.in.event..`; `@Scheduled` chỉ trong `..adapter.in.scheduler..` | Mục 13, [11-kiem-thu](11-kiem-thu.md) mục 2 |
| CODE-Q4 | **Chưa có quy tắc đặt tên bên trong thân code.** SRS-CODE-07 đến 09 mới nói tên class, phương thức domain và test. Chưa nói tên biến và hàm phụ | Dự án tham khảo ghi rõ quy tắc này, sau khi người review chê các tên như `round2`, `yesNo` | **[ĐỀ XUẤT]** Thêm SRS-CODE-34 vào mục 4. (1) Đặt tên theo ý nghĩa nghiệp vụ, không theo cách cài đặt: `roundToTwoDecimals`, không `round2`. (2) Hàm trả `boolean` bắt đầu bằng `is`, `has`, `can`, `should`. (3) Số đo mà kiểu không nói được đơn vị thì ghi đơn vị vào tên: `timeoutSeconds`, `weightGrams`. Tiền đã có `Money` nên không cần. (4) Không dùng `data`, `obj`, `tmp`, `val`, `res`, `flag`, `list1`. Tên một chữ chỉ dùng trong lambda ngắn. (5) Đổi tên phải đổi trọn: nơi gọi, test (cả `@DisplayName`), Javadoc, comment và mã trong tài liệu SRS. Tìm lại tên cũ trước khi xong | Mục 4 |
| CODE-Q5 | **Lỗi định dạng và secret lộ chỉ bị bắt ở CI.** Đến lúc CI báo thì secret đã nằm trong lịch sử git, phải xoá bằng cách viết lại lịch sử và đổi khoá | Dự án tham khảo chạy git hook: pre-commit quét secret và kiểm định dạng; pre-push compile và chạy unit test. CI chạy lại đúng các kiểm tra đó | **[ĐỀ XUẤT]** Dùng lefthook (một file nhị phân, không phụ thuộc Node hay Java, hợp với repo có cả backend và hai ứng dụng Next.js). Pre-commit: `gitleaks` quét phần đã stage, Spotless trên file Java đã đổi. Pre-push: `./mvnw test` (chỉ Surefire, không container, vài giây theo SRS-CODE-33). CI chạy lại cả hai vì hook có thể bị bỏ qua bằng `--no-verify`. Thêm SCAN-01: `gitleaks` quét toàn repo trong CI | Mục 13, [11-kiem-thu](11-kiem-thu.md) |
| CODE-Q6 | **Dựng module bằng tay dễ lệch khuôn.** Có 12 module, mỗi module có chừng 15 gói, kèm các `package-info` bắt buộc ở mục 3.2. Thiếu một named interface thì đến lúc chạy `verify()` mới biết | Dự án tham khảo có lệnh dựng khung module, nhưng các module cũ vẫn mỗi module một kiểu. Ví dụ: đăng ký bean bằng `@Service` ở module này, bằng class cấu hình ở module khác | **[ĐỀ XUẤT]** Viết script `scripts/new-module` sinh khung theo mục 2.1 (module đầy đủ) hoặc mục 15 (module CRUD), kèm `package-info` và một module test rỗng. Viết ở walking skeleton, dùng cho mọi module sau đó. Một cách đăng ký bean duy nhất: `@Service` / `@Component` trên class package-private (ARCH-11) | Mục 2, mục 15 |

**Đã duyệt 27/11/2026:** CODE-Q3 – Q6 thành `SRS-DEC-13` – `16` trong [README](README.md). Đã đưa vào các chỗ sau:
- mục 2: SRS-CODE-35;
- mục 4: SRS-CODE-34;
- mục 11: dòng "Bean";
- mục 13: ARCH-16, HOOK-01, SCAN-01;
- [11-kiem-thu](11-kiem-thu.md): ARCH-16 và dòng kiểm tra trước khi commit.

---

## 2. Cấu trúc gói của một module

### 2.1. Module đầy đủ (`inventory`, `ordering`, `payment`)

```text
com/fashionshop/ordering/
├── package-info.java                    @ApplicationModule(allowedDependencies = …)   ← gói gốc CHỈ có file này
├── api/
│   ├── package-info.java                @NamedInterface("api")
│   ├── OrderingApi.java                 interface cho module khác gọi đồng bộ
│   ├── OrderForPayment.java             record trả ra
│   └── events/
│       ├── package-info.java            @NamedInterface("events")
│       ├── OrderPlaced.java             record sự kiện do ordering phát
│       ├── OrderCancelled.java
│       └── OrderPaymentSucceeded.java   interface sự kiện ordering cần NGHE (CODE-Q1)
├── domain/
│   ├── Order.java                       aggregate root
│   ├── OrderId.java, OrderNumber.java   value object (record)
│   ├── OrderLine.java, OrderStatus.java, CancelReason.java
│   ├── StatusChange.java                một dòng lịch sử, aggregate sinh ra khi chuyển trạng thái
│   ├── Viewer.java                      ai đang xem đơn (SRS-ORD-11)
│   └── ShippingFeePolicy.java           domain service
├── application/
│   ├── port/in/
│   │   ├── PlaceOrderUseCase.java       + PlaceOrderCommand.java
│   │   ├── CancelOrderUseCase.java      + CancelOrderCommand.java
│   │   ├── GetOrderQuery.java
│   │   └── OrderView.java               kết quả trả cho adapter vào
│   ├── port/out/
│   │   ├── OrderRepository.java         lưu, nạp aggregate
│   │   ├── OrderReadModel.java          truy vấn danh sách, lọc (không qua aggregate)
│   │   ├── InventoryPort.java, CatalogPort.java, SettingsPort.java, LocationPort.java
│   └── service/
│       ├── CustomerOrderService.java    hiện thực use case phía khách
│       └── AdminOrderService.java       hiện thực use case quản trị (@PreAuthorize)
└── adapter/
    ├── in/
    │   ├── web/                         OrderController, AdminOrderController, *Request, *Response
    │   ├── event/                       PaymentEventListener
    │   ├── scheduler/                   CancelOverdueOrdersJob (JOB-01)
    │   └── module/                      OrderingApiAdapter implements OrderingApi
    └── out/
        ├── persistence/                 OrderRecord, OrderRecordRepository, OrderRecordMapper,
        │                                OrderPersistenceAdapter, JdbcOrderReadModel
        └── module/                      InventoryModuleAdapter, CatalogModuleAdapter, …
```

`resources/db/migration/ordering/V202611261000__tao_bang_don_hang.sql` (SRS-GEN-23).

### 2.2. Mỗi gói chứa gì

| Gói | Chứa | Không chứa |
|---|---|---|
| gốc | Chỉ `package-info.java` (**SRS-CODE-01**) | Mọi class. Class ở gói gốc tự động thành API công khai |
| `api` | Interface lời gọi đồng bộ, record trả ra, record lệnh nếu cần | Kiểu domain, annotation Spring, logic |
| `api.events` | Record sự kiện module phát; interface sự kiện module nghe (CODE-Q1) | Logic |
| `domain` | Aggregate, entity, value object, domain service, enum nghiệp vụ | Spring, JDBC, Jackson, `api`, I/O, đọc giờ hệ thống |
| `application.port.in` | Interface use case, record lệnh (`…Command`), record kết quả (`…View`) | Hiện thực |
| `application.port.out` | Interface module cần từ bên ngoài | Hiện thực, kiểu của thư viện lưu trữ |
| `application.service` | Hiện thực use case, giao dịch, phân quyền, phát sự kiện | SQL, HTTP, Jackson |
| `adapter.in.web` | Controller, DTO request/response, ánh xạ DTO ↔ lệnh/kết quả | Logic nghiệp vụ, gọi `port.out` trực tiếp |
| `adapter.in.event` | Listener sự kiện của module khác, gọi use case | Logic nghiệp vụ |
| `adapter.in.scheduler` | Tác vụ `@Scheduled`, gọi use case | Logic nghiệp vụ |
| `adapter.in.module` | Hiện thực interface trong `api` của module, gọi `port.in` | Logic nghiệp vụ |
| `adapter.out.persistence` | Bản ghi lưu trữ, Spring Data repository, mapper, SQL `JdbcClient` | Luật nghiệp vụ |
| `adapter.out.module` | Hiện thực `port.out` bằng cách gọi `api` của module khác | Luật nghiệp vụ |
| `adapter.out.<hệ thống>` | Gọi hệ thống ngoài: `adapter.out.gateway` (VNPay), `adapter.out.mail` (SMTP) | Luật nghiệp vụ |

**SRS-CODE-02.** Không tạo gói ngoài danh sách trên (`util`, `helper`, `common`, `config` trong module). Cấu hình riêng của một adapter (VD thuộc tính VNPay) đặt cạnh adapter đó.

**SRS-CODE-03.** Module chỉ thêm gói khi dùng tới: module không có tác vụ hẹn giờ thì không có `adapter/in/scheduler`.

**SRS-CODE-35.** Module mới dựng bằng `scripts/new-module <tên> [--crud]`, không dựng tay (SRS-DEC-16). Script sinh các phần sau:
- cây gói theo mục 2.1, hoặc theo mục 15 khi có `--crud`;
- các `package-info.java` bắt buộc ở mục 3.2 (`@ApplicationModule`, `@NamedInterface`, `@NullMarked`);
- thư mục migration của module;
- một test module rỗng `<Module>ModuleIT`.

Script được viết ở walking skeleton. Khi khuôn ở mục 2 hoặc mục 15 đổi, phải sửa script trong cùng commit.

---

## 3. Quy tắc phụ thuộc và khai báo Modulith

### 3.1. Ai được import ai

SAD 6.4 có 4 quy tắc. Viết code cần thêm 3 quy tắc làm rõ (đánh dấu **mới**):

| # | Gói | Được dùng | Ghi chú |
|---|---|---|---|
| 1 | `domain` | `shared`, JDK, `org.jspecify.annotations` | **Mới:** JSpecify chỉ là annotation, Spring Framework 7 đã kéo theo, không thêm thư viện ([mục 11](#11-java-chung)) |
| 2 | `application` | `domain`, port của chính nó, `api.events` của chính nó, Spring (giao dịch, sự kiện, bảo mật) | **Mới:** được dùng `api.events` để dựng sự kiện phát ra (SRS-GEN-16). Không dùng Spring Data, JDBC, web |
| 3 | `adapter` | `application`, `domain`, `api` của chính nó, `api` của module khác (chỉ trong `adapter.out.module` và `adapter.in.event`) | `application` không bao giờ import `adapter` |
| 4 | Module khác | Chỉ `api` và `api.events` (named interface), `shared` | |
| 5 | `api` | JDK, `shared`, chính nó | **Mới:** `api` không lộ kiểu domain, nếu không module khác bị buộc vào domain của mình |

### 3.2. Khai báo Modulith (SRS-CODE-04 – 06)

**SRS-CODE-04.** Mỗi module khai báo **tường minh** phụ thuộc trong `package-info.java` của gói gốc, khớp SAD 6.2. Phụ thuộc mới phải sửa SAD 6.2 trước.

```java
@ApplicationModule(
    displayName = "Ordering",
    allowedDependencies = {
        "shared",
        "catalog :: api", "inventory :: api", "settings :: api", "location :: api"
    })
@NullMarked
package com.fashionshop.ordering;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
```

Cú pháp theo tài liệu Spring Modulith 2.2: `"m :: ten"` cho một named interface, `"m :: *"` cho mọi named interface (**không** gồm gói gốc), `"m :: **"` cho gói gốc và mọi named interface.

**SRS-CODE-05.** `api` và `api.events` mỗi gói một `package-info.java` có `@NamedInterface` (`"api"`, `"events"`). Tài liệu không nói named interface có tự gồm gói con hay không, nên khai báo cả hai cho chắc.

**SRS-CODE-06.** `shared` là **một gói phẳng**, không gói con, nên mọi kiểu public trong đó là API và khai `"shared"` là đủ. `platform` lộ ra đúng các gói module nghiệp vụ cần, mỗi gói một named interface: `"platform :: media"` (SRS-GEN-25), `"platform :: html"` (SRS-GEN-26). Phần còn lại của `platform` (bảo mật, xử lý lỗi web, cấu hình) là nội bộ: module không gọi, Spring tự nạp.

---

## 4. Đặt tên

**SRS-CODE-07.** Hậu tố theo vai trò. Tên gốc là từ trong glossary BRD, tiếng Anh, không viết tắt.

| Vai trò | Gói | Mẫu | Ví dụ |
|---|---|---|---|
| Aggregate, entity | `domain` | Danh từ | `Order`, `StockItem`, `Payment` |
| Value object | `domain`, `shared` | Danh từ | `OrderNumber`, `Money`, `Email` |
| Domain service | `domain` | `…Policy`, `…Calculator` | `ShippingFeePolicy` |
| Use case lệnh | `port.in` | `<Động từ><Danh từ>UseCase` | `CancelOrderUseCase` |
| Lệnh | `port.in` | `<Động từ><Danh từ>Command` | `CancelOrderCommand` |
| Use case truy vấn | `port.in` | `<Get/List/Search><Danh từ>Query` | `GetOrderQuery`, `ListOrdersQuery` |
| Kết quả | `port.in` | `…View`, `…Summary` | `OrderView`, `OrderSummary` |
| Kho aggregate | `port.out` | `<Aggregate>Repository` | `OrderRepository` |
| Truy vấn đọc | `port.out` | `<Danh từ>ReadModel` | `OrderReadModel` |
| Thứ cần từ ngoài | `port.out` | `<Thứ cần>Port` | `InventoryPort`, `PaymentGatewayPort` |
| Hiện thực use case | `service` | `<Nhóm>Service` | `CustomerOrderService`, `AdminOrderService` |
| Controller | `adapter.in.web` | `…Controller`, quản trị thêm tiền tố `Admin` | `OrderController`, `AdminOrderController` |
| DTO web | `adapter.in.web` | `…Request`, `…Response` | `CancelOrderRequest`, `OrderResponse` |
| Listener | `adapter.in.event` | `<Nguồn>EventListener` | `PaymentEventListener` |
| Tác vụ | `adapter.in.scheduler` | `<Việc>Job` | `CancelOverdueOrdersJob` |
| Hiện thực `api` | `adapter.in.module` | `<Module>ApiAdapter` | `OrderingApiAdapter` |
| Bản ghi lưu trữ | `adapter.out.persistence` | `<Danh từ>Record` | `OrderRecord`, `OrderLineRecord` |
| Spring Data repository | `adapter.out.persistence` | `<Danh từ>RecordRepository` | `OrderRecordRepository` |
| Mapper | `adapter.out.persistence` | `<Danh từ>RecordMapper` | `OrderRecordMapper` |
| Hiện thực `port.out` | `adapter.out.*` | `<Port bỏ hậu tố><Công nghệ>Adapter` hoặc `Jdbc<…>` | `OrderPersistenceAdapter`, `InventoryModuleAdapter`, `VnpayGatewayAdapter`, `JdbcOrderReadModel` |
| Sự kiện | `api.events` | Danh từ + động từ quá khứ | `OrderCancelled` (SRS-GEN-15) |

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

- Là `class` (không phải record), mọi trường `private`. Trạng thái chỉ đổi qua phương thức nghiệp vụ, mỗi phương thức tự kiểm luật và **ném lỗi trước khi đổi bất cứ trường nào**.
- Hai cách tạo, không có constructor public:
  - `static Order place(…)`: tạo mới, kiểm mọi bất biến.
  - `static Order restore(…)`: dựng lại từ lưu trữ, **chỉ** `adapter.out.persistence` được gọi (ARCH-10). Không kiểm lại luật vì dữ liệu đã hợp lệ khi lưu.
- Getter trả kiểu bất biến (`List.copyOf`, record). Không trả collection bên trong.
- Thời gian, người thao tác, id truyền **vào** phương thức (`Instant now`, `Actor actor`, `OrderId id`). Domain không gọi `Instant.now()`, `UUID.randomUUID()` (SRS-TST-03).
- Chuyển trạng thái sinh `StatusChange` để adapter ghi lịch sử (RULE-ORD-03). Domain không biết `api.events`; service dựng sự kiện từ trạng thái mới ([mục 6](#6-application)).

**SRS-CODE-11. Value object.** Là `record`, kiểm hợp lệ trong compact constructor, có factory `parse(String)` cho dữ liệu chưa chuẩn hoá:

```java
public record OrderNumber(String value) {
    private static final Pattern FORMAT = Pattern.compile("^SH\\d{6}[2-9A-HJ-NP-Z]{5}$");

    public OrderNumber {
        if (!FORMAT.matcher(value).matches()) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Mã đơn không hợp lệ");
        }
    }

    public static OrderNumber parse(String raw) {          // US-22 #4: không phân biệt hoa thường
        return new OrderNumber(raw.strip().toUpperCase(Locale.ROOT));
    }
}
```

**SRS-CODE-12. Id.** Mỗi aggregate có record id riêng bọc `UUID` (`OrderId`, `PaymentId`) để không truyền nhầm id loại này sang chỗ cần id loại khác. Id do `application` sinh bằng `shared.IdGenerator` (UUIDv7, SRS-GEN §8) rồi truyền vào `place(…)`.

**SRS-CODE-13. Domain service** là class không trạng thái, nhận **giá trị** chứ không nhận port: `new ShippingFeePolicy(standardFee, freeThreshold).feeFor(subtotal)`. Service đọc cấu hình qua `SettingsPort` rồi truyền vào.

---

## 6. Application

**SRS-CODE-14. Use case.** Mỗi use case một interface trong `port.in`, một phương thức, nhận một `…Command` (hoặc tham số đơn giản với truy vấn), trả `…View` hoặc `void`. Interface là thứ adapter vào phụ thuộc, nên test controller thay được hiện thực.

```java
public interface CancelOrderUseCase {
    OrderView cancel(CancelOrderCommand command);
}

public record CancelOrderCommand(OrderNumber orderNumber, CancelReason reason,
                                 @Nullable String note, Viewer viewer) {}
```

Lệnh chứa **kiểu domain đã kiểm** (`OrderNumber`, không phải `String`). Adapter vào chịu trách nhiệm đổi từ dữ liệu thô.

**SRS-CODE-15. Service.**

- Một service hiện thực nhiều use case nếu cùng aggregate và cùng nhóm người dùng (khách / quản trị). Quá khoảng 300 dòng thì tách.
- `@Transactional` **chỉ** đặt ở phương thức public của service (ARCH-08). Một use case là một giao dịch. Truy vấn đặt `@Transactional(readOnly = true)`.
- Service quản trị: mọi phương thức public có `@PreAuthorize` (ARCH-05, SRS-ADM-02).
- Khuôn một use case lệnh: **nạp** (có khoá nếu chuyển trạng thái, SRS-ORD-01) → **gọi phương thức domain** → **gọi port ra** (giữ, nhả hàng) → **lưu** → **phát sự kiện** → **trả kết quả**. Logic nằm trong domain; service chỉ điều phối.
- Không bắt lỗi để nuốt. Bắt `DomainException` chỉ khi cần đổi sang lỗi khác có nghĩa hơn.

**SRS-CODE-16. Port ra** dùng kiểu domain trong chữ ký (`Optional<Order> findByNumberForUpdate(OrderNumber)`), không dùng kiểu lưu trữ hay kiểu `api` của module khác. Adapter ra lo việc đổi kiểu.

**SRS-CODE-17. Truy vấn đọc** (danh sách, lọc, tìm kiếm, màn quản trị) không nạp aggregate: đi qua `…ReadModel` ở `port.out`, adapter viết SQL bằng `JdbcClient` trả thẳng `…View`. Aggregate dùng cho thao tác **đổi** dữ liệu.

Ngoại lệ: khi kết quả đọc phải áp **luật nghiệp vụ** (ví dụ cây danh mục: danh mục ẩn kéo theo cả nhánh con, SRS-CAT-07), `…ReadModel` trả dữ liệu phẳng bằng kiểu domain đơn giản (record, không phải aggregate), domain áp luật, service đổi sang `…View`. Luật không viết trong SQL vì `adapter.out.persistence` không chứa luật nghiệp vụ (mục 2.2). Ví dụ: `CategoryReadModel.findAllOutlines()` → `CategoryTree.from(…)` → `CategoryNodeView`.

**SRS-CODE-18. Gọi đồng bộ module khác** chạy trong giao dịch của người gọi (propagation mặc định `REQUIRED`). Không dùng `REQUIRES_NEW` qua ranh giới module: giữ hàng phải rollback cùng đơn (SAD 7.1).

---

## 7. Adapter vào: web, sự kiện, tác vụ hẹn giờ

**SRS-CODE-19. Controller.**

- Chỉ làm 3 việc: kiểm định dạng (Bean Validation trên DTO), đổi DTO sang lệnh, đổi kết quả sang DTO. Không `if` nghiệp vụ, không gọi `port.out`.
- Đường dẫn, mã HTTP, tên trường theo bảng API trong SRS module và `api/openapi.yaml` (SRS-GEN §2, ADR-011).
- DTO là `record` đặt trong gói `adapter.in.web`, có `static from(…View)` cho response. Không trả `…View` hay kiểu domain ra JSON trực tiếp: đổi tên trường domain không được làm vỡ API.
- Không try/catch để dựng lỗi. Lỗi đi theo [mục 9](#9-lỗi).
- Header `Idempotency-Key`, `If-Match` đọc ở controller, truyền vào lệnh.

**SRS-CODE-20. Kiểm dữ liệu vào ở hai lớp, không trùng nhau:**

| Lớp | Kiểm gì | Lỗi |
|---|---|---|
| DTO web (Bean Validation) | Có hay thiếu, độ dài, khoảng giá trị, định dạng (SRS-GEN §8) | 400 `VALIDATION_FAILED`, `errors[].field` theo đường dẫn JSON |
| Value object, aggregate | Bất biến nghiệp vụ, luật phụ thuộc trạng thái (`OTHER` bắt buộc ghi chú, đơn ở trạng thái cho phép huỷ) | Mã lỗi nghiệp vụ trong catalogue |

Value object vẫn kiểm lại định dạng của chính nó như lưới an toàn. Nếu lỗi bật ra ở đây thì là thiếu kiểm ở DTO, cần thêm.

**SRS-CODE-21. Listener sự kiện** (`adapter.in.event`): `@ApplicationModuleListener` (bất đồng bộ, sau commit, giao dịch riêng, SRS-GEN-16), mỗi phương thức gọi đúng một use case. Idempotent theo SRS-GEN-17: thao tác không áp dụng được thì ghi log rồi return, **không** ném lỗi. Ném lỗi thì sự kiện bị đánh dấu thất bại và tác vụ gửi lại chạy lại nó nhiều lần, tới khi chạm `abandon-after-attempts` thì bỏ hẳn (SRS-GEN-18, ADR-005): vừa tốn tài nguyên, vừa có thể bỏ mất một sự kiện lẽ ra phải xử lý. Chỉ ném lỗi khi lỗi tạm thời và gửi lại có ích (VD mất kết nối cơ sở dữ liệu).

**SRS-CODE-22. Tác vụ hẹn giờ** (`adapter.in.scheduler`): `@Scheduled` + khoá theo SRS-GEN-19, gọi use case. Lịch đặt trong `application.yml` (`fixedDelayString = "${shop.jobs.cancel-overdue.delay:20s}"`), không ghi cứng.

---

## 8. Adapter ra: lưu trữ, gọi module khác

**SRS-CODE-23. Bản ghi lưu trữ** là `record` Spring Data JDBC (ADR-014), trùng 1-1 với bảng, kiểu cột thô (`UUID`, `long`, `String`, `Instant`):

```java
@Table(schema = "ordering", name = "orders")
record OrderRecord(@Id UUID id, String orderNumber, String status, long total, /* … */ Instant updatedAt) {}
```

Thuộc tính `schema` của `@Table` kiểm lại khi dựng khung (trang tài liệu mapping của Spring Data JDBC không nhắc tới). Không có thì dùng `NamingStrategy` gắn schema theo gói.

**SRS-CODE-24. Thêm hay sửa.** Id do ứng dụng sinh, nên Spring Data JDBC thấy id khác null và **coi như bản ghi đã có** (tài liệu Spring Data, mục "Entity State Detection"). Vì vậy:

- Port ra tách hai phương thức `add(…)` và `update(…)`. Adapter gọi `JdbcAggregateTemplate.insert(…)` và `update(…)`, không gọi `save(…)`.
- Bảng có cột `version` (SRS-GEN-12): `update` của Spring Data kiểm version, không khớp thì ném `OptimisticLockingFailureException`, handler đổi thành 412 `PRECONDITION_FAILED`.

**SRS-CODE-25. Bảng con.** Khi sửa aggregate, Spring Data JDBC **xoá rồi chèn lại toàn bộ** bảng con trong `@MappedCollection` (tài liệu Spring Data, mục "Persisting Entities"). Do đó:

| Loại bảng con | Cách làm | Ví dụ |
|---|---|---|
| Sửa cùng aggregate | `@MappedCollection` | Biến thể, ảnh của sản phẩm |
| Không đổi sau khi tạo | Không đưa vào bản ghi gốc. Adapter chèn một lần trong `add`, đọc bằng `JdbcClient` | `order_line` |
| Chỉ thêm | Adapter chèn các `StatusChange` mới trong `add`/`update` | `order_status_history`, `stock_movement` |

**SRS-CODE-26. SQL viết tay** bằng `JdbcClient`, tham số có tên (`:orderNumber`), không nối chuỗi. Dùng cho: khoá dòng (`SELECT … FOR UPDATE`, `SKIP LOCKED`), cập nhật có điều kiện (ADR-004, SRS-GEN-13), idempotency (SRS-GEN-11), truy vấn đọc. SQL dài đặt trong text block cạnh phương thức dùng nó.

**SRS-CODE-27. Mapper** viết tay, `final class` package-private, phương thức tĩnh `toDomain(…)` (gọi `Order.restore`) và `toRecord(…)`. Mỗi mapper có test khứ hồi: `toDomain(toRecord(x))` bằng `x`.

**SRS-CODE-28. Adapter gọi module khác** (`adapter.out.module`) chỉ đổi kiểu và gọi `api`. Lỗi của module kia (VD `INSUFFICIENT_STOCK` từ `inventory`) để nguyên cho chạy lên, không bọc.

---

## 9. Lỗi

**SRS-CODE-29.**

- `shared.ErrorCode`: enum chứa **đúng** danh mục mã lỗi SRS-GEN §3.1, mỗi mã kèm số HTTP. Danh mục là một bảng mã ↔ HTTP, nên giữ chung một chỗ để không lệch. Thêm mã mới phải thêm vào SRS-GEN §3.1 trước.
- `shared.DomainException(ErrorCode code, String detail)`: lỗi nghiệp vụ duy nhất. Cần dữ liệu thêm (SKU thiếu hàng, báo giá mới khi `PRICE_CHANGED`) thì dùng `withExtension("…", value)` hoặc `withFieldError(…)`.
- `platform.web.ProblemDetailsHandler` (`@RestControllerAdvice`) đổi sang RFC 9457 theo SRS-GEN §3: `DomainException`, lỗi Bean Validation, JSON đọc không được (→ `VALIDATION_FAILED`), `OptimisticLockingFailureException` (→ 412), lỗi bảo mật, mọi lỗi khác (→ 500 `INTERNAL_ERROR`, log `ERROR` kèm `requestId`).
- Không tạo lớp exception riêng cho từng lỗi (`OrderNotFoundException`…). Mã lỗi đã phân biệt.

---

## 10. Sự kiện

### 10.1. Khuôn chung

**SRS-CODE-30.** Theo SRS-GEN-15 – 18. Ngoài ra:

- Record sự kiện có factory tĩnh nếu dựng phức tạp; service dựng sự kiện **sau** khi domain đổi trạng thái, trước khi return.
- Chỉ chứa kiểu JDK và `shared` (sự kiện được Modulith lưu thành JSON để gửi lại).
- Sự kiện đã phát hành là hợp đồng: thêm trường được, đổi hoặc xoá trường thì tạo sự kiện mới.

### 10.2. Sự kiện ngược chiều phụ thuộc (SRS-CODE-31)

Theo SRS-DEC-11. Khi `B` phụ thuộc `A` (gọi đồng bộ hoặc nghe sự kiện của `A`), mà `A` cũng cần nghe sự kiện của `B`:

1. `A` khai báo trong `A.api.events` một **interface** mô tả đúng dữ liệu `A` cần.
2. Sự kiện của `B` `implements` interface đó.
3. Listener của `A` nhận kiểu interface. Spring giao sự kiện theo kiểu gán được nên listener vẫn nhận.

Kết quả: chỉ còn `B → A`, không vòng.

```java
// ordering/api/events/OrderPaymentSucceeded.java — ordering nói "tôi cần biết điều này"
public interface OrderPaymentSucceeded {
    UUID eventId();
    UUID orderId();
    UUID paymentId();
    long amount();
}

// payment/api/events/PaymentSucceeded.java — payment vốn đã phụ thuộc ordering
public record PaymentSucceeded(UUID eventId, Instant occurredAt, Actor actor,
                               UUID orderId, UUID paymentId, long amount)
        implements OrderPaymentSucceeded {}

// ordering/adapter/in/event/PaymentEventListener.java
@Component
class PaymentEventListener {
    private final ConfirmPaymentUseCase confirmPayment;
    PaymentEventListener(ConfirmPaymentUseCase confirmPayment) { this.confirmPayment = confirmPayment; }

    @ApplicationModuleListener
    void on(OrderPaymentSucceeded event) {                 // SRS-ORD-16
        confirmPayment.confirm(new ConfirmPaymentCommand(new OrderId(event.orderId()), new PaymentId(event.paymentId()), event.amount()));
    }
}
```

Áp vào SAD 6.3: `PaymentSucceeded` implements `ordering.api.events.OrderPaymentSucceeded`; `StockStatusChanged` implements `catalog.api.events.SkuStockStatusChanged`.

---

## 11. Java chung

**SRS-CODE-32.**

| Chủ đề | Quy ước |
|---|---|
| Phiên bản | Java 25. Dùng `record`, `sealed`, `switch` pattern, text block. `var` chỉ khi kiểu đã rõ ở vế phải |
| Lombok, MapStruct | **Không dùng.** Record thay getter/constructor; mapper viết tay dễ đọc, dễ debug, không sinh code ngầm |
| Inject | Chỉ qua constructor, trường `private final`. Không `@Autowired` trên trường (ARCH-09) |
| Phạm vi truy cập | Class trong `service` và `adapter` để **package-private**; `public` chỉ cho `api`, `domain`, `port.in`, `port.out` (các gói khác cần thấy) (ARCH-11) |
| Bean | `@Service` cho service, `@RestController`, `@Component` cho adapter. Không `@Repository` (chỉ dùng để dịch lỗi của JPA, ở đây không cần). **Một cách duy nhất** (SRS-DEC-16): không đăng ký service hay adapter bằng phương thức `@Bean` trong class `@Configuration`. `@Bean` chỉ dùng cho đối tượng của thư viện, ví dụ `Clock`, `RestClient` |
| Null | Mỗi gói có `@NullMarked` (JSpecify) trong `package-info.java`: mặc định không null, chỗ có thể null đánh `@Nullable`. Tìm một thứ có thể không có thì trả `Optional`; không dùng `Optional` làm tham số hay trường |
| Thời gian | Inject `java.time.Clock` (bean ở `platform`), lấy `Instant` rồi truyền vào domain. Không `LocalDateTime` cho thời điểm; ngày theo giờ Việt Nam tính bằng `ZoneId.of("Asia/Ho_Chi_Minh")` (SRS-GEN §8) |
| Tiền | `shared.Money`, không dùng `long` trần trong domain, không dùng `double` ở bất kỳ đâu |
| Collection | Trả `List.copyOf`, `Set.copyOf`. Không trả `null` thay collection rỗng |
| Log | SLF4J, `private static final Logger log = LoggerFactory.getLogger(X.class)`. Dữ liệu thêm qua MDC/structured logging (SRS-GEN-20). Không log dữ liệu cấm (SRS-GEN-21). `ERROR` chỉ cho việc cần người xử lý |
| Cấu hình kỹ thuật | `@ConfigurationProperties` là `record`, tiền tố `shop.<module>`, có `@Validated`. Cấu hình nghiệp vụ `CFG-` đọc qua `settings.api`, không đặt trong `application.yml` |
| Comment | Ghi **vì sao**, kèm mã yêu cầu (`// RULE-ORD-04`, `// SRS-ORD-16`). Không ghi lại điều code đã nói |
| Định dạng | Palantir Java Format qua Spotless (4 space, 120 cột), chạy `spotless:check` trong CI. Import không dùng `*` |

---

## 12. Test

**SRS-CODE-33.** Theo [11-kiem-thu](11-kiem-thu.md). Bố trí cụ thể:

| Tầng | Đặt ở | Tên class | Chạy bằng |
|---|---|---|---|
| Domain | Cùng gói với class được test | `OrderTest` | Surefire (`mvn test`), không Spring |
| Service (khi luật điều phối phức tạp) | `…application.service` | `CustomerOrderServiceTest` | Surefire, port giả viết tay (không mock framework cho port đơn giản) |
| Module | Gói gốc module | `OrderingModuleIT` | Failsafe (`mvn verify`), `@ApplicationModuleTest` + Testcontainers |
| Adapter lưu trữ | `…adapter.out.persistence` | `OrderPersistenceAdapterIT` | Failsafe, `@DataJdbcTest` + Testcontainers |
| Web | `…adapter.in.web` | `OrderControllerTest` | `@WebMvcTest`, use case giả |
| API đầy đủ | `com.fashionshop.api` | `CheckoutApiIT` | Failsafe, ứng dụng đầy đủ |
| Kiến trúc | `com.fashionshop.architecture` | `ModularityTest`, `LayerRulesTest` | Surefire |

- Hậu tố `IT` cho test cần container; `Test` cho test không cần. Nhờ vậy `mvn test` chạy trong vài giây.
- Builder dữ liệu ở `src/test/java/com/fashionshop/<module>/fixtures/`, tên `<Danh từ>Fixtures` với phương thức `anOrder()`, `aPlacedCodOrder()` (SRS-TST-02).
- Thời gian trong test dùng `Clock.fixed` hoặc clock tự điều khiển, không `Thread.sleep`.
- Một container PostgreSQL và một Redis dùng chung cho cả lần chạy (`TestcontainersConfiguration`), ghim tag ảnh khớp production (`postgres:18`, `redis:<bản đang dùng>`), không dùng `latest`.

---

## 13. Kiểm tra tự động

Đã duyệt 27/11/2026. Các quy tắc `ARCH-` đã chép sang [11-kiem-thu mục 2](11-kiem-thu.md#2-test-kiến-trúc):

| ID | Quy tắc | Công cụ |
|---|---|---|
| ARCH-08 | `@Transactional` (đặt trực tiếp) chỉ có ở `..application.service..` và, với module CRUD đơn giản, ở class `…Service` trong `..core..` ([mục 15](#15-module-crud-đơn-giản)). `@ApplicationModuleListener` có sẵn giao dịch, không tính | ArchUnit |
| ARCH-09 | Không trường nào có `@Autowired`, `@Value`, `@Inject` | ArchUnit |
| ARCH-10 | Chỉ `..adapter.out.persistence..` gọi `restore(…)` của aggregate | ArchUnit |
| ARCH-11 | Class trong `..adapter..` và `..application.service..` không `public` | ArchUnit |
| ARCH-12 | `..api..` không phụ thuộc `..domain..`, `..application..`, `..adapter..` | ArchUnit |
| ARCH-13 | `..adapter.in.web..` không phụ thuộc `..application.port.out..` | ArchUnit |
| ARCH-14 | Gói gốc module chỉ chứa `package-info` | ArchUnit |
| ARCH-15 | Tên class đúng hậu tố theo gói (SRS-CODE-07) | ArchUnit |
| ARCH-16 | `@RestController`, `@Controller` chỉ có ở `..adapter.in.web..`. `@ApplicationModuleListener`, `@EventListener`, `@TransactionalEventListener` chỉ có ở `..adapter.in.event..`. `@Scheduled` chỉ có ở `..adapter.in.scheduler..` (SRS-DEC-13) | ArchUnit |
| FMT-01 | Định dạng code | Spotless `check` |
| HOOK-01 | Git hook bằng lefthook (`lefthook.yml` ở gốc repo, SRS-DEC-15). Pre-commit: `gitleaks` quét phần đã stage, Spotless kiểm file Java đã đổi. Pre-push: `./mvnw test` (Surefire, không container). Không dùng `--no-verify` | lefthook |
| SCAN-01 | `gitleaks` quét toàn repo trong CI, chạy lại cả FMT-01 vì hook có thể bị bỏ qua (SRS-DEC-15) | gitleaks |
| BLD-01 | Java ≥ 25, Maven ≥ 3.9, không phụ thuộc trùng phiên bản | Maven Enforcer |

---

## 14. Module mẫu: khách huỷ đơn (US-23)

Một lát cắt đi qua mọi tầng, theo SRS-ORD-14, T5/T7. Rút gọn phần lặp; import bỏ qua.

### 14.1. Luồng

```text
POST /api/v1/orders/{orderNumber}/cancellation        { "reason": "CHANGED_MIND", "note": null }
 → OrderController              kiểm DTO, OrderNumber.parse, dựng Viewer từ phiên → CancelOrderCommand
 → CancelOrderUseCase           (interface, port.in)
 → CustomerOrderService         @Transactional
     → OrderRepository.findByNumberForUpdate     SELECT … FOR UPDATE (SRS-ORD-01)
     → order.isVisibleTo(viewer)                 không → 404 NOT_FOUND (SRS-ORD-11)
     → order.cancelByCustomer(…)                 sai trạng thái → 409 INVALID_STATE_TRANSITION
     → InventoryPort.release                     → InventoryModuleAdapter → inventory.api
     → OrderRepository.update                    sửa orders, chèn order_status_history
     → publishEvent(OrderCancelled)              → bảng sự kiện Modulith, cùng giao dịch
 ← 200 OrderResponse
Sau commit: payment nghe OrderCancelled (hoàn tiền nếu đã trả, US-23 #2), notification gửi email (US-23 #1)
```

### 14.2. Domain

```java
public final class Order {
    private final OrderId id;
    private final OrderNumber number;
    private final @Nullable CustomerId customerId;
    private final Email email;
    private OrderStatus status;
    private @Nullable CancelReason cancelReason;
    private @Nullable UUID paidPaymentId;
    private final List<OrderLine> lines;
    private final List<StatusChange> newStatusChanges = new ArrayList<>();

    private Order(/* mọi trường */) { /* gán */ }

    public static Order place(OrderId id, OrderNumber number, /* … */ Instant now) { /* kiểm bất biến, T1/T2 */ }

    /** Chỉ adapter lưu trữ dùng (ARCH-10). */
    public static Order restore(/* mọi trường */) { return new Order(/* … */); }

    public boolean isVisibleTo(Viewer viewer) {                       // SRS-ORD-11
        return viewer.recentOrderNumbers().contains(number)
            || (customerId != null && customerId.equals(viewer.customerId()))
            || (viewer.verifiedEmail() != null && viewer.verifiedEmail().equals(email));
    }

    public void cancelByCustomer(CancelReason reason, @Nullable String note, Actor actor, Instant now) {
        if (!reason.allowedFor(ActorType.CUSTOMER)) {                 // SRS-ORD-02
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Lý do huỷ không hợp lệ");
        }
        if (reason == CancelReason.OTHER && (note == null || note.isBlank())) {
            throw new DomainException(ErrorCode.VALIDATION_FAILED, "Lý do Khác cần ghi chú");
        }
        if (status != OrderStatus.AWAITING_PAYMENT && status != OrderStatus.PLACED) {   // T5, T7
            throw new DomainException(ErrorCode.INVALID_STATE_TRANSITION, "Đơn không còn huỷ được");
        }
        changeStatus(OrderStatus.CANCELLED, reason.name(), note, actor, now);
        this.cancelReason = reason;
    }

    private void changeStatus(OrderStatus to, @Nullable String reason, @Nullable String note, Actor actor, Instant now) {
        newStatusChanges.add(new StatusChange(status, to, reason, note, actor, now));   // RULE-ORD-03
        this.status = to;
    }

    public List<StatusChange> newStatusChanges() { return List.copyOf(newStatusChanges); }
    public List<OrderLine> lines() { return List.copyOf(lines); }
    public OrderStatus status() { return status; }
    public Optional<CancelReason> cancelReason() { return Optional.ofNullable(cancelReason); }
    public Optional<UUID> paidPaymentId() { return Optional.ofNullable(paidPaymentId); }
    // các getter khác
}
```

### 14.3. Application

```java
@Service
class CustomerOrderService implements CancelOrderUseCase /*, PlaceOrderUseCase, … */ {
    private final OrderRepository orders;
    private final InventoryPort inventory;
    private final ApplicationEventPublisher events;
    private final IdGenerator ids;
    private final Clock clock;

    CustomerOrderService(OrderRepository orders, InventoryPort inventory,
                         ApplicationEventPublisher events, IdGenerator ids, Clock clock) { /* gán */ }

    @Override
    @Transactional
    public OrderView cancel(CancelOrderCommand cmd) {
        Order order = orders.findByNumberForUpdate(cmd.orderNumber())
                .filter(o -> o.isVisibleTo(cmd.viewer()))
                .orElseThrow(() -> new DomainException(ErrorCode.NOT_FOUND, "Không tìm thấy đơn hàng"));

        OrderStatus previous = order.status();
        Instant now = clock.instant();
        order.cancelByCustomer(cmd.reason(), cmd.note(), cmd.viewer().actor(), now);

        inventory.release(order.id(), order.lines());
        orders.update(order);
        events.publishEvent(cancelledEvent(order, previous, cmd.viewer().actor(), now));
        return OrderView.from(order);
    }

    // SRS-ORD-03. Dựng ở service vì api.events không được biết kiểu domain (quy tắc 5)
    private OrderCancelled cancelledEvent(Order order, OrderStatus previous, Actor actor, Instant now) {
        return new OrderCancelled(ids.next(), now, actor,
                order.id().value(), order.number().value(), previous.name(),
                order.cancelReason().orElseThrow().name(), "CUSTOMER",
                order.paidPaymentId().orElse(null));                 // UUID, có thể null nếu chưa trả online
    }
}
```

### 14.4. Adapter vào

```java
@RestController
@RequestMapping("/api/v1/orders")
class OrderController {
    private final CancelOrderUseCase cancelOrder;

    OrderController(CancelOrderUseCase cancelOrder) { this.cancelOrder = cancelOrder; }

    @PostMapping("/{orderNumber}/cancellation")
    OrderResponse cancel(@PathVariable String orderNumber,
                         @Valid @RequestBody CancelOrderRequest body,
                         SessionPrincipal who) {                        // platform.security dựng từ phiên
        var command = new CancelOrderCommand(
                OrderNumber.parse(orderNumber), body.reason(), body.note(), ViewerMapper.from(who));
        return OrderResponse.from(cancelOrder.cancel(command));
    }
}

record CancelOrderRequest(@NotNull CancelReason reason, @Size(max = 500) @Nullable String note) {}
```

`SessionPrincipal` được `ordering.api` dùng (05-ordering mục 7) nên đặt ở `shared`, `platform.security` dựng nó từ phiên (SRS-GEN-08).

### 14.5. Adapter ra

```java
@Component
class OrderPersistenceAdapter implements OrderRepository {
    private final JdbcClient jdbc;
    private final JdbcAggregateTemplate aggregates;
    private final IdGenerator ids;                                    // id cho dòng lịch sử

    OrderPersistenceAdapter(JdbcClient jdbc, JdbcAggregateTemplate aggregates, IdGenerator ids) { /* gán */ }

    @Override
    public Optional<Order> findByNumberForUpdate(OrderNumber number) {
        return jdbc.sql("SELECT id FROM ordering.orders WHERE order_number = :number FOR UPDATE")
                .param("number", number.value())
                .query(UUID.class)
                .optional()
                .map(id -> OrderRecordMapper.toDomain(aggregates.findById(id, OrderRecord.class), loadLines(id)));
    }

    @Override
    public void add(Order order) {
        aggregates.insert(OrderRecordMapper.toRecord(order));
        insertLines(order);                                           // order_line: chèn một lần (SRS-CODE-25)
        appendHistory(order);
    }

    @Override
    public void update(Order order) {
        aggregates.update(OrderRecordMapper.toRecord(order));
        appendHistory(order);
    }

    private void appendHistory(Order order) {
        for (StatusChange c : order.newStatusChanges()) {
            jdbc.sql("""
                    INSERT INTO ordering.order_status_history
                      (id, order_id, from_status, to_status, reason, note, actor_type, actor_id, created_at)
                    VALUES (:id, :orderId, :from, :to, :reason, :note, :actorType, :actorId, :at)
                    """)
                .param("id", ids.next()) /* … */
                .update();
        }
    }
    // loadLines, insertLines
}

@Component
class InventoryModuleAdapter implements InventoryPort {
    private final InventoryApi inventory;                             // inventory.api
    InventoryModuleAdapter(InventoryApi inventory) { this.inventory = inventory; }

    @Override
    public void release(OrderId orderId, List<OrderLine> lines) {
        inventory.release(orderId.value(), lines.stream()
                .map(l -> new StockLine(l.skuId().value(), l.quantity()))
                .toList());
    }
}
```

### 14.6. Test cho lát cắt này

| Test | Tầng | Kiểm |
|---|---|---|
| `OrderTest.US23_AC1_huy_don_COD_o_PLACED` | Domain | Trạng thái `CANCELLED`, có `StatusChange` |
| `OrderTest.US23_AC3_khong_huy_duoc_don_CONFIRMED` | Domain | `INVALID_STATE_TRANSITION` |
| `OrderTest.tu_choi_huy_khi_ly_do_OTHER_thieu_ghi_chu` | Domain | `VALIDATION_FAILED` |
| `OrderingModuleIT.US23_AC1_huy_don_nha_hang_va_phat_OrderCancelled` | Module | Tồn kho khả dụng tăng lại; `Scenario` của Modulith thấy `OrderCancelled` |
| `OrderingModuleIT.US23_AC4_nhan_vien_xac_nhan_cung_luc_khach_huy_chi_mot_thanh_cong` | Module | Hai luồng song song: đúng một thành công, một nhận `INVALID_STATE_TRANSITION` |
| `OrderControllerTest.huy_don_cua_nguoi_khac_tra_404` | Web | 404, body Problem Details |
| `OrderRecordMapperTest.khu_hoi_giu_nguyen_du_lieu` | Lưu trữ | `toDomain(toRecord(x))` bằng `x` |

---

## 15. Module CRUD đơn giản

`content`, `settings`, `audit`, `location` (SRS-GEN-01) gộp `domain` và `application` thành gói `core`, vẫn giữ `api` và `adapter`:

```text
settings/
├── package-info.java           @ApplicationModule(allowedDependencies = { "shared" })
├── api/
│   ├── SettingsApi.java        đọc giá trị CFG- (có cache 30 giây, SRS-GEN §9)
│   └── events/SettingChanged.java
├── core/
│   ├── Setting.java            entity + kiểm khoảng hợp lệ
│   ├── SettingKey.java         enum CFG-
│   ├── SettingService.java     @Service, @Transactional, @PreAuthorize
│   └── SettingRepository.java  interface
└── adapter/
    ├── in/web/                 AdminSettingController, *Request, *Response
    ├── in/module/              SettingsApiAdapter
    └── out/persistence/        SettingRecord, JdbcSettingRepository
```

Mọi quy ước khác giữ nguyên. Riêng ARCH-02 (không Spring trong domain) không áp cho `core` vì `core` chứa service; ARCH-08 cho phép `@Transactional` ở `…Service` trong `core`. Gói `core` thay cho tên `domain` để quy tắc ArchUnit không nhầm.
