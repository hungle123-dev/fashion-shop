# ADR-001: Modular monolith thay vì microservices

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Hệ thống cần scale, dễ thêm tính năng và cho phép nhiều đội làm song song (Discovery K5). Nhưng chỉ có một người phát triển và vận hành (CON-01), và mục tiêu Q1 (đúng đắn của tiền và hàng) dễ đạt hơn nhiều khi có giao dịch database cục bộ.

## Quyết định

Xây **một ứng dụng backend** (Spring Boot + Spring Modulith), chia thành các module theo bounded context: `catalog`, `inventory`, `cart`, `ordering`, `payment`, `customer`, `staff`, `content`, `settings`, `notification`, `audit`, `location`, cùng nền dùng chung `common` (`common.domain` là shared kernel rất nhỏ). Module chỉ giao tiếp qua use case `application.port.driving` và `application.dto` của context bên kia, hoặc sự kiện `domain.event` (cập nhật theo [ADR-015](ADR-015-cau-truc-module-theo-context.md)).

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Microservices ngay từ đầu | Học được hạ tầng phân tán, nhưng phải tự xử lý giao dịch phân tán, triển khai và giám sát nhiều dịch vụ. Quá nặng cho một người, làm chậm phần nghiệp vụ |
| Monolith phân lớp truyền thống | Đơn giản nhất, nhưng không có ranh giới module, khó chứng minh S9, S10 |

## Hệ quả

- Một lần build, một lần triển khai, giao dịch database cục bộ.
- Ranh giới module phải được **kiểm tra tự động** ([ADR-015](ADR-015-cau-truc-module-theo-context.md), thay ADR-002), nếu không sẽ thoái hoá thành "big ball of mud".
- Scale theo chiều ngang bằng cách chạy nhiều bản giống nhau. Khi một module cần tách riêng, ranh giới đã sẵn (SAD mục 9.3).
