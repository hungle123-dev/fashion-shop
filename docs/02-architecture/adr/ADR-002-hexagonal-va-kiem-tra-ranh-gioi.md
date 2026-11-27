# ADR-002: Hexagonal trong từng module, ranh giới kiểm tra bằng test

| Mục | Nội dung |
|---|---|
| Trạng thái | **Bị thay thế** bởi [ADR-015](ADR-015-cau-truc-module-theo-context.md) (27/11/2026). Từng chấp nhận 27/11/2026 |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Yêu cầu từ chủ dự án: DDD, Hexagonal, Clean Architecture (TC-02). Mục tiêu S9 (thêm module không sửa lõi) và S10 (ranh giới được test) cần bằng chứng, không chỉ quy ước.

## Quyết định

- Mỗi module chia `api`, `domain`, `application` (port in/out, service), `adapter` (in: web, event, scheduler; out: persistence, module, hệ thống ngoài).
- `domain` là Java thuần, không phụ thuộc Spring hay thư viện lưu trữ.
- Mức DDD theo độ phức tạp: đầy đủ cho `inventory`, `ordering`, `payment`; vừa phải hoặc CRUD cho phần còn lại.
- Kiểm tra trong CI bằng `ApplicationModules.verify()` của Spring Modulith (không vòng phụ thuộc, chỉ dùng gói `api`) và ArchUnit (quy tắc phụ thuộc giữa các lớp hexagonal).

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Hexagonal cho mọi module | Đồng nhất nhưng tốn công cho module CRUD đơn giản như `content`, `settings` |
| Chỉ quy ước, không test | Nhanh nhưng ranh giới sẽ bị phá dần mà không ai biết |

## Hệ quả

- Nhiều lớp ánh xạ (DTO ↔ domain ↔ bản ghi). Chấp nhận ở module phức tạp.
- Vi phạm ranh giới làm CI đỏ ngay.
