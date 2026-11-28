# ADR-015: Module chia context con, mỗi context là một hình lục giác (khuôn A1A)

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026), sau bốn vòng rà soát tài liệu |
| Ngày | 27/11/2026 |
| Thay thế | [ADR-002](ADR-002-hexagonal-va-kiem-tra-ranh-gioi.md) |
| Liên quan | [SAD](../SAD.md) mục 6.4, [SRS 12](../../03-srs/12-quy-uoc-code.md), SRS-DEC-17 |

## Bối cảnh

ADR-002 chia mỗi module thành `api`, `domain`, `application` (`port.in`, `port.out`, `service`), `adapter` (`in`, `out`), cộng một khuôn rút gọn `core` cho module CRUD. Khi làm lát C1 của catalog, khuôn này bộc lộ hai điểm khó:

- Một module như `catalog` có nhiều mảng nghiệp vụ (danh mục, sản phẩm, bảng đọc lọc). Khuôn cũ dồn chúng vào chung một cây gói, `domain` và `port.in` của mọi mảng nằm lẫn nhau.
- Có hai khuôn (đầy đủ và `core`) nên test kiến trúc phải có ngoại lệ.

Chủ dự án chọn học theo cấu trúc của một dự án ERP chạy production (dự án công ty, gọi là A1A). Hai phần chuẩn nhất của A1A là module `ems` (11 context, có test kiến trúc 7 luật) và `common` (nền dùng chung, có test riêng).

## Quyết định

- **Module chia context con.** Mỗi module nghiệp vụ (mục 6.1 SAD) chia thành một hoặc nhiều context, mỗi context xoay quanh một aggregate hoặc một mảng nghiệp vụ. Module chỉ có một mảng vẫn có một context. Không còn khuôn rút gọn.
- **Mỗi context đủ ba tầng**, tên gói theo A1A:
  - `domain/{model, valueobject, event, exception}`;
  - `application/{port/driving, port/driven, service, dto}`;
  - `infrastructure/{restapi, persistence, adapter, mapper, event, scheduler, config}`.
- **Gọi context khác** (cùng hay khác module): bên gọi khai port `driven` của mình; adapter của bên gọi gọi use case `driving` của bên kia. Context khác chỉ được dùng `application.port.driving`, `application.dto` và nghe `domain.event`.
- **`common`** thay cho `shared` + `platform`: `common.domain` là shared kernel Java thuần (khuôn aggregate, sự kiện, lỗi, `Money`); các gói còn lại là hạ tầng.
- **Kiểm bằng test:** ArchUnit với 7 luật của `ems` và `common`, áp cho mọi module (SRS 12 mục 3.1, mục 13); `ApplicationModules.verify()` của Spring Modulith kiểm cấp module (phụ thuộc đã khai, không vòng) qua named interface đặt ở ba gói công khai của mỗi context.
- **Giữ của dự án** (công nghệ, hợp đồng, không phải cấu trúc): Spring Data JDBC (ADR-014), không Lombok, body trần và lỗi RFC 9457, exception mang `ErrorCode`, Spring Modulith (ADR-005).

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Giữ ADR-002 | Một cây gói cho cả module không tách được các mảng nghiệp vụ; hai khuôn cần ngoại lệ trong test |
| Lấy khuôn A1A nhưng giữ một phần khuôn cũ (VD giữ `api` cho module khác gọi) | Hai cách làm song song cho cùng một việc; chủ dự án yêu cầu không lai |
| Chép nguyên A1A, kể cả chỗ chưa chuẩn | A1A tự ghi nhận nợ kỹ thuật: import xuyên vào domain của module khác, port lộ kiểu Spring, test kiến trúc chỉ phủ một module. Luật ở đây chặn các chỗ đó |

## Hệ quả

- Đường dẫn class dài hơn một cấp (`catalog.category.application.service`), đổi lại mỗi mảng nghiệp vụ có ranh giới riêng được test.
- Nhiều lớp ánh xạ hơn: request → command (dữ liệu thô) → value object → … → view → response. Chấp nhận để chữ ký use case không lộ kiểu domain.
- Sự kiện đi ngược chiều phụ thuộc không dùng được interface phía nghe nữa (domain không được phụ thuộc context khác). Phía phát tự chuyển tiếp bằng listener gọi use case của phía nghe (SRS-DEC-11 sửa).
- Bốn ADR đã chấp nhận nhắc tới khuôn cũ hoặc tên cũ; quyết định của chúng không đổi, chỉ đổi tên gói, tên class. Đã sửa thẳng trong từng file, kèm ghi chú "cập nhật theo ADR-015" (28/11/2026):
  - ADR-001: "`shared` rất nhỏ" nay là `common.domain`; "giao tiếp qua gói `api`" nay là qua use case `driving` (và `dto`) của context.
  - ADR-004: "`ordering` gọi qua `inventory.api`" nay là gọi use case của `inventory.stock` qua adapter của ordering.
  - ADR-014: `adapter/out/persistence` nay là `infrastructure/persistence` (bản ghi, repository) và `infrastructure/adapter` (hiện thực port).
  - ADR-009: port `PaymentGateway` nay là `PaymentGatewayPort`; adapter `VnpaySandboxGateway`, `FakeGateway` nay là `PaymentGatewayVnpayAdapter`, `PaymentGatewayFakeAdapter` (SRS 12 SRS-CODE-07).
- Code theo khuôn cũ đã xoá cùng toàn bộ migration (27/11/2026); backend viết lại từ đầu theo khuôn mới, bắt đầu từ walking skeleton. Schema database `platform` đổi thành `common` cho khớp tên gói.
