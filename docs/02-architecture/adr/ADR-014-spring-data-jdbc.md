# ADR-014: Spring Data JDBC thay vì JPA

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) OPEN-3, [SRS](../../03-srs/README.md) SRS-DEC-01 |

## Bối cảnh

SAD để ngỏ lựa chọn lớp lưu trữ (OPEN-3). Các yêu cầu ảnh hưởng: domain không phụ thuộc framework ([ADR-015](ADR-015-cau-truc-module-theo-context.md), thay ADR-002), aggregate được nạp và lưu nguyên khối, câu lệnh cập nhật có điều kiện cho tồn kho và trạng thái ([ADR-004](ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md)), bảng đọc cho danh sách sản phẩm.

## Quyết định

- **Spring Data JDBC** cho repository của aggregate (`Order`, `Payment`, `Product`, `Customer`...). Bản ghi lưu trữ và repository nằm trong `infrastructure/persistence/{entity,repository}`, mapper sang đối tượng domain ở `infrastructure/mapper`, hiện thực port ở `infrastructure/adapter` (cập nhật theo [ADR-015](ADR-015-cau-truc-module-theo-context.md)).
- **`JdbcClient`** (SQL viết tay) cho: giữ hàng và điều chỉnh tồn kho, chuyển trạng thái có điều kiện, `FOR UPDATE SKIP LOCKED`, bảng đọc `listing_variant`, truy vấn lọc và đếm.
- Không dùng JPA/Hibernate.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| JPA (Hibernate) | Phổ biến, nhưng có lazy loading, dirty checking, cache cấp 1: dễ sinh truy vấn ngầm và lỗi khó thấy, ngược với cách nghĩ theo aggregate. Vẫn phải viết SQL tay cho các câu có điều kiện |
| jOOQ | SQL an toàn kiểu rất tốt, nhưng phải sinh code từ schema và thêm một công cụ nữa |
| Chỉ dùng `JdbcClient` | Nhiều code lặp cho CRUD đơn giản |

## Hệ quả

- Mỗi repository lưu cả aggregate một lần, không có truy vấn ngầm.
- Phải viết mapper giữa bản ghi lưu trữ và domain.
- SQL có điều kiện nằm rõ ràng trong adapter, dễ đọc, dễ test với Testcontainers.
