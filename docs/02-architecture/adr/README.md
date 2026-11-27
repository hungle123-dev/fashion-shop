# ADR: Quyết định kiến trúc

Mỗi file ghi một quyết định: bối cảnh, quyết định, phương án đã cân nhắc, hệ quả. Quyết định đã chấp nhận không sửa; khi đổi thì viết ADR mới và đánh dấu ADR cũ là *Bị thay thế*.

| ADR | Quyết định | Trạng thái |
|---|---|---|
| [ADR-001](ADR-001-modular-monolith.md) | Modular monolith thay vì microservices | Đã chấp nhận (27/11/2026) |
| [ADR-002](ADR-002-hexagonal-va-kiem-tra-ranh-gioi.md) | Hexagonal trong từng module, ranh giới kiểm tra bằng test | Đã chấp nhận (27/11/2026) |
| [ADR-003](ADR-003-postgresql-schema-theo-module.md) | PostgreSQL, mỗi module một schema | Đề xuất |
| [ADR-004](ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md) | Giữ hàng bằng cập nhật có điều kiện trong giao dịch | Đề xuất |
| [ADR-005](ADR-005-outbox-chua-dung-broker.md) | Transactional outbox bằng Spring Modulith, chưa dùng message broker | Đề xuất |
| [ADR-006](ADR-006-idempotency.md) | Idempotency key cho tạo đơn, tạo thanh toán và xử lý IPN | Đề xuất |
| [ADR-007](ADR-007-xac-thuc-bang-phien.md) | Xác thực bằng phiên phía máy chủ, quản trị bắt buộc TOTP | Đề xuất |
| [ADR-008](ADR-008-frontend-nextjs.md) | Hai ứng dụng Next.js: Storefront và Admin | Đề xuất |
| [ADR-009](ADR-009-cong-thanh-toan.md) | Port thanh toán, adapter VNPay sandbox và adapter giả lập | Đề xuất |
| [ADR-010](ADR-010-tim-kiem.md) | Tìm kiếm: PostgreSQL ở MVP, OpenSearch ở chặng 3 | Đề xuất |
| [ADR-011](ADR-011-rest-openapi.md) | REST + OpenAPI viết trước | Đề xuất |
| [ADR-012](ADR-012-nginx-cung-origin.md) | Nginx làm điểm vào, Storefront và API cùng origin | Đề xuất |
| [ADR-013](ADR-013-trien-khai.md) | Triển khai: Docker Compose cục bộ, một máy chủ ảo cho demo | Đề xuất |
| [ADR-014](ADR-014-spring-data-jdbc.md) | Spring Data JDBC thay vì JPA | Đề xuất |
