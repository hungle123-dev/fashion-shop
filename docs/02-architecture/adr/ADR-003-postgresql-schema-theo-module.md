# ADR-003: PostgreSQL, mỗi module một schema

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Dữ liệu tiền và hàng cần giao dịch ACID và ràng buộc mạnh. Module phải độc lập về dữ liệu để có thể tách sau này.

## Quyết định

- Một cụm PostgreSQL, mỗi module một schema. Module **không đọc bảng** của module khác, không có khoá ngoại xuyên schema; liên kết bằng giá trị định danh.
- Migration bằng Flyway, mỗi module một thư mục.
- Tiền lưu `bigint` (đồng), thời gian `timestamptz` UTC, khoá chính UUID v7.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Mỗi module một database | Độc lập tối đa nhưng mất giao dịch cục bộ cần cho [ADR-004](ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md) |
| MongoDB hoặc NoSQL | Không hợp với dữ liệu quan hệ và ràng buộc tồn kho |

## Hệ quả

- Có thể dùng `CHECK`, `UNIQUE`, chỉ mục một phần để khoá quy tắc ở database (SAD mục 8.3).
- Báo cáo xuyên module phải đi qua API hoặc bản đọc riêng, không JOIN trực tiếp.
