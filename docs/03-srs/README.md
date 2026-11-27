# SRS: Đặc tả yêu cầu phần mềm (MVP)

| Mục | Nội dung |
|---|---|
| Tài liệu | Software Requirements Specification |
| Phiên bản | 1.0 |
| Trạng thái | Quyết định và bổ sung đã duyệt 25/11/2026, đã cập nhật vào BRD 0.3. Bản 0.2: rà soát kỹ thuật 26/11/2026, xem [mục cuối](#rà-soát-kỹ-thuật-26112026). Bản 0.3: thêm quy ước code (12), SRS-DEC-11, 12. Bản 0.4: SRS-DEC-13 – 16 (27/11/2026). **Bản 1.0: duyệt toàn bộ SRS gồm quy ước code (12), 27/11/2026** |
| Phạm vi | MVP = GĐ1 + GĐ2 trong [feature theo module](../feature-theo-module.xlsx). GĐ3, GĐ4 chưa đặc tả |
| Đầu vào | [BRD](../01-ba/BRD.md), [User story](../01-ba/user-stories.md), [SAD](../02-architecture/SAD.md), [ADR](../02-architecture/adr/README.md) |
| Cập nhật | 27/11/2026 |

BRD nói **cần gì**, SAD nói **thiết kế thế nào**, SRS nói **dev phải xây chính xác cái gì**: bảng dữ liệu, API, máy trạng thái, kiểm tra dữ liệu vào, mã lỗi, tác vụ nền, sự kiện, màn hình. Đọc SRS phải đủ để code và viết test mà không phải đoán.

## Danh sách tài liệu

| File | Nội dung | User story |
|---|---|---|
| [01-quy-uoc-chung.md](01-quy-uoc-chung.md) | Cấu trúc repo, quy ước API, lỗi, xác thực, giới hạn tần suất, kiểu dữ liệu, cấu hình, sự kiện, test | Mọi story |
| [02-catalog.md](02-catalog.md) | Danh mục, sản phẩm, URL, lọc, sắp xếp, tìm kiếm, bảng size, địa chỉ hành chính | US-01 – 09, 29 – 32, 46 |
| [03-inventory.md](03-inventory.md) | Tồn kho, giữ hàng, biến động, tình trạng còn hàng | US-08, 19, 33, 34 |
| [04-cart.md](04-cart.md) | Giỏ hàng, giới hạn, gộp giỏ | US-10 – 13 |
| [05-ordering.md](05-ordering.md) | Checkout, đặt hàng, vòng đời đơn, huỷ quá hạn, thanh toán muộn, tra cứu, quản trị đơn | US-14 – 17, 19 – 23, 28, 35 – 39, 50, 51 |
| [06-payment.md](06-payment.md) | Thanh toán online, VNPay, IPN, đối soát, hoàn tiền | US-18, 40, 50, 51 |
| [07-customer.md](07-customer.md) | Đăng ký, đăng nhập, mật khẩu, hồ sơ, sổ địa chỉ | US-24 – 27 |
| [08-quan-tri.md](08-quan-tri.md) | Tài khoản quản trị, vai trò, TOTP, cấu hình, banner, trang tĩnh, nhật ký | US-41 – 45 |
| [09-notification.md](09-notification.md) | Email: mẫu, điều kiện gửi, chống trùng, gửi lại | US-21 |
| [10-frontend.md](10-frontend.md) | Route, cách render và cache, SEO, cookie, đo lường, màn hình | US-01 – 49 (phần giao diện) |
| [11-kiem-thu.md](11-kiem-thu.md) | Chiến lược test, ánh xạ tiêu chí chấp nhận → test, kịch bản khó | Mọi story |
| [12-quy-uoc-code.md](12-quy-uoc-code.md) | Quy ước code backend: gói trong module, phụ thuộc, đặt tên, từng tầng, lỗi, sự kiện, test, module mẫu (bản 2.0, duyệt 27/11/2026, SRS-DEC-17) | Mọi story |

## Cách đọc

- **"Phải"** là bắt buộc. **"Nên"** là khuyến nghị, được bỏ nếu có lý do ghi lại.
- Mỗi yêu cầu có mã dạng `SRS-<MODULE>-<số>`, ví dụ `SRS-ORD-12`. Test và commit tham chiếu mã này cùng mã `US-`.
- Khối SQL là thiết kế bảng ở mức đủ để viết migration. Tên cột, kiểu, ràng buộc là bắt buộc; chỉ mục có thể thêm.
- API ghi theo dạng `METHOD /đường-dẫn`. File OpenAPI ở `api/openapi.yaml` được viết từ các bảng API trong SRS và là hợp đồng cuối cùng ([ADR-011](../02-architecture/adr/ADR-011-rest-openapi.md)).

## Quyết định được chốt trong SRS

Các điểm BRD và SAD còn để ngỏ, SRS chọn mặc định sau. Chủ dự án đã duyệt ngày 25/11/2026.

| ID | Quyết định | Lựa chọn | Ở đâu |
|---|---|---|---|
| SRS-DEC-01 | Lớp lưu trữ (OPEN-3 của SAD) | Spring Data JDBC cho aggregate, `JdbcClient` cho câu lệnh có điều kiện và bảng đọc. Không dùng JPA | [ADR-014](../02-architecture/adr/ADR-014-spring-data-jdbc.md) |
| SRS-DEC-02 | Khách vãng lai nhận diện thế nào | Giỏ: cookie `cart_token` 30 ngày. Đơn vừa đặt: lưu trong phiên phía máy chủ | 01, 04, 05 |
| SRS-DEC-03 | URL sản phẩm khi đổi tên | Tra theo **mã biến thể** ở cuối URL. Phần chữ sai thì chuyển hướng vĩnh viễn sang URL đúng (SRS-DEC-10). Không cần bảng chuyển hướng cho sản phẩm | 02 |
| SRS-DEC-04 | Lịch sử đơn gồm đơn đặt khi chưa đăng nhập | Truy vấn theo `customer_id` **hoặc** email đã xác thực. Không cần sự kiện `CustomerEmailVerified` | 05 |
| SRS-DEC-05 | Danh sách lọc theo size ở trang danh mục | Bảng đọc trong `catalog`, cập nhật bằng sự kiện từ `inventory` khi SKU chuyển giữa còn hàng và hết hàng | 02, 03 |
| SRS-DEC-06 | Thời hạn phiên | Khách: 14 ngày không hoạt động. Quản trị: 30 phút không hoạt động, tối đa 12 giờ | 01 |
| SRS-DEC-07 | Thông báo từ cổng báo thành công cho giao dịch đã `FAILED` | Ghi nhận thành công (đã trừ tiền thì phải ghi nhận), ghi log cảnh báo | 06 |
| SRS-DEC-08 | Lưu địa chỉ từ checkout (US-15 #2) | Frontend gọi API sổ địa chỉ sau khi đặt hàng thành công. `ordering` không phụ thuộc `customer` | 05, 07 |
| SRS-DEC-09 | Đăng ký có tự đăng nhập không (US-24 #1) | **Không.** Tự đăng nhập làm lộ email nào đã có tài khoản, trái RULE-ACC-06 và US-24 #2. Cần sửa US-24 #1 | 07 |
| SRS-DEC-10 | Mã HTTP của chuyển hướng vĩnh viễn (RULE-ADM-06, US-29 #3, US-46 #2) | **308.** `permanentRedirect()` của Next.js trả 308; công cụ tìm kiếm xử lý 308 như 301. Không viết thêm tầng chuyển hướng riêng chỉ để ra số 301. Duyệt 26/11/2026, đã cập nhật BRD 0.4, user story 0.3 | 02, 10 |
| SRS-DEC-11 | Sự kiện đi ngược chiều phụ thuộc (`PaymentSucceeded` → ordering, `StockStatusChanged` → catalog) tạo vòng phụ thuộc kiểu, `ApplicationModules.verify()` báo lỗi (maintainer Spring Modulith, issue #1981) | **Phía phát tự chuyển tiếp.** Module phát nghe chính sự kiện của mình (`infrastructure.event`) rồi gọi use case `driving` của module kia. Bản đầu (duyệt 26/11/2026) dùng interface phía nghe trong `api.events`; **sửa 27/11/2026** theo SRS-DEC-17 vì domain không được phụ thuộc context khác. Đã cập nhật SAD 0.7 mục 6.2, 6.3 | 01, 02, 03, 05, 06, 12 |
| SRS-DEC-12 | Gói con của module, Spring Modulith mặc định coi là nội bộ | Bản đầu: `api`, `api.events` là named interface. **Sửa 27/11/2026** theo SRS-DEC-17: named interface là `application.port.driving`, `application.dto`, `domain.event` của từng context (`"<context>-driving"`…); phụ thuộc khai dạng `"inventory :: *"`; `common` là module `OPEN` | 01, 12 |
| SRS-DEC-13 | Kiểm tên class theo gói (ARCH-15) chưa chặn được annotation đặt sai tầng (CODE-Q3) | Thêm ARCH-16: controller, listener sự kiện, `@Scheduled` chỉ được nằm trong `infrastructure.restapi`, `infrastructure.event`, `infrastructure.scheduler` (khuôn ADR-015) hoặc `common`. Duyệt 27/11/2026 | 11, 12 |
| SRS-DEC-14 | Chưa có quy tắc đặt tên bên trong thân code (CODE-Q4) | Thêm SRS-CODE-34: đặt tên theo ý nghĩa, hàm trả `boolean` bắt đầu bằng `is/has/can/should`, số đo ghi đơn vị trong tên, cấm tên chung chung, đổi tên phải đổi trọn. Duyệt 27/11/2026 | 12 |
| SRS-DEC-15 | Secret và lỗi định dạng chỉ bị phát hiện ở CI, lúc đó secret đã nằm trong lịch sử git (CODE-Q5) | Git hook bằng lefthook: pre-commit chạy gitleaks và Spotless, pre-push chạy unit test (HOOK-01). CI chạy lại các kiểm tra này và quét toàn repo bằng gitleaks (SCAN-01). Duyệt 27/11/2026 | 11, 12 |
| SRS-DEC-16 | Dựng module bằng tay dễ lệch khuôn (CODE-Q6) | Dựng module bằng `scripts/new-module` (SRS-CODE-35). Chỉ một cách đăng ký bean: chú thích trên class, không dùng phương thức `@Bean` cho service hay adapter. Duyệt 27/11/2026 | 12 |
| SRS-DEC-17 | Khuôn `api` / `port.in` / `port.out` / `adapter` (ADR-002) dồn mọi mảng nghiệp vụ của module vào một cây gói, có thêm khuôn rút gọn `core` (CODE-Q7) | **Chuyển toàn bộ sang khuôn A1A** (module `ems`, `common`): module chia context con; mỗi context có `domain/{model, valueobject, event, exception}`, `application/{port/driving, port/driven, service, dto}`, `infrastructure/{restapi, persistence, adapter, mapper, event, scheduler, config}`; `shared` + `platform` gộp thành `common`; 7 luật kiến trúc của A1A áp cho mọi module. Giữ Spring Data JDBC, không Lombok, body trần, `ErrorCode`, Spring Modulith. [ADR-015](../02-architecture/adr/ADR-015-cau-truc-module-theo-context.md) thay ADR-002. Duyệt 27/11/2026 | 01, 11, 12, SAD 6.4 |

## Bổ sung so với BRD

SRS cần thêm những thứ sau để đáp ứng đúng user story. Đã duyệt và cập nhật vào BRD 0.3 (RULE-CAT-09, RULE-CHK-10, mục 6.4, mục 8.10) và user story 0.2 (US-24 #1).

| ID | Bổ sung | Lý do |
|---|---|---|
| SRS-ADD-01 | Email "Email này đã có tài khoản" | US-24 #2 yêu cầu, bảng 8.10 BRD chưa có |
| SRS-ADD-02 | Email "Thanh toán không áp dụng được, đang hoàn tiền" | US-51 #2, #5 yêu cầu email giải thích |
| SRS-ADD-03 | `CFG-SHIP-ETA-MIN-DAYS` = 2, `CFG-SHIP-ETA-MAX-DAYS` = 5 (ngày làm việc) | US-20 #1 cần "thời gian giao dự kiến" |
| SRS-ADD-04 | Trường **nhóm màu** của biến thể (Đen, Trắng, Xám...) | Bộ lọc màu (US-02) cần tập giá trị cố định, tên màu tự do không lọc được |
| SRS-ADD-05 | Chuyển trạng thái thanh toán `FAILED → SUCCEEDED` | SRS-DEC-07 |
| SRS-ADD-06 | Mã biến thể 6 ký tự xuất hiện trong URL | US-46 #1 có `<mã>` nhưng chưa định nghĩa |

## Điều chỉnh SAD đi kèm (đã cập nhật trong SAD 0.3)

| Thay đổi | Lý do |
|---|---|
| Thêm phụ thuộc `inventory → catalog`, `notification → ordering` | Tên sản phẩm cho màn tồn kho; dữ liệu đơn cho email |
| Thêm `platform.media`, `platform.html` (nay là `common.media`, `common.html`, SRS-DEC-17) | Ảnh tải lên và lọc HTML dùng chung cho catalog, content (SRS-GEN-25, 26) |
| Thêm phụ thuộc `inventory → settings` | Ngưỡng "Sắp hết" (`CFG-INV-LOW-STOCK`) |
| Thêm sự kiện `SkuCreated` (catalog → inventory) và `StockStatusChanged` (inventory → catalog) | Tạo dòng tồn kho cho SKU mới; cập nhật bảng đọc lọc size (SRS-DEC-05) |
| Bỏ sự kiện `CustomerEmailVerified` | SRS-DEC-04 |

## Rà soát kỹ thuật 26/11/2026

Đối chiếu SRS, SAD, ADR với source thư viện và tài liệu chính thức. Đã duyệt và sửa ở SRS 0.2, SAD 0.4, BRD 0.4, user story 0.3.

| Mức | Thay đổi | Ở đâu |
|---|---|---|
| Cao | Ghi khoá idempotency bằng `INSERT … ON CONFLICT DO NOTHING`. Dùng `INSERT` thường thì request trùng nhận lỗi, và lỗi đó huỷ giao dịch, nên khách nhận 500 | SRS-GEN-11, SAD 7.1, ADR-006 |
| Cao | Chuyển hướng vĩnh viễn trả 308 (SRS-DEC-10). Trang có kiểm slug không được stream (không `loading.tsx`/`Suspense` quanh phần kiểm, không bật `cacheComponents`), nếu không 404 và chuyển hướng vẫn trả 200 | SRS-FE-04, SRS-FE-24, SRS-CAT-06, 07 |
| Vừa | JUnit 6 và `archunit-junit6` (Spring Boot 4) | 11, SAD 4 |
| Vừa | Gửi lại sự kiện theo mô hình trạng thái của Spring Modulith 2.x | SRS-GEN-18, ADR-005 |
| Vừa | Argon2 trên Spring Security 7 cần BouncyCastle | 07 SRS-ACC-01 |
| Vừa | Không gọi API lúc `next build` | SRS-FE-25 |
| Thấp | Starter của Spring Boot 4; giới hạn multipart; header chuyển tiếp; header bảo mật `always`; cấu hình Nginx trong Docker; `stock_item` chỉ đổi bằng SQL có điều kiện; `revalidateTag(tag, { expire: 0 })`; lưu ý Dockerfile | SRS-GEN-27, 28, 29, mục 13; ADR-004, 010, 012, 013; SRS-INV-11; SRS-FE-05 |

## Định nghĩa hoàn thành (Definition of Done)

Một user story chỉ xong khi:

1. Mọi tiêu chí chấp nhận có test tự động chạy qua, tên test chứa mã `US-xx_ACy`.
2. API khớp `api/openapi.yaml`, kiểm tra trong CI.
3. Test kiến trúc (Spring Modulith, ArchUnit) vẫn xanh.
4. Màn hình có trạng thái đang tải, lỗi, rỗng (NFR-UX-02), dùng được ở 360 px (NFR-UX-01), không có lỗi axe mức nghiêm trọng (NFR-A11Y-01).
5. Thao tác quản trị có bản ghi nhật ký (US-45).
6. Không có lỗi hoặc cảnh báo bảo mật mới trong CI.
