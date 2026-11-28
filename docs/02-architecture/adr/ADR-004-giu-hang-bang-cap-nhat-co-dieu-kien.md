# ADR-004: Giữ hàng bằng cập nhật có điều kiện trong giao dịch

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Không được bán quá tồn kho kể cả khi 1.000 người cùng mua 10 món cuối (S3, US-19 #3, RULE-INV-04). Giữ hàng xảy ra khi đặt hàng, không phải khi thêm vào giỏ.

## Quyết định

Trong cùng một giao dịch với việc tạo đơn:

```sql
UPDATE inventory.stock_item
SET reserved = reserved + :qty, stock_version = stock_version + 1
WHERE sku_id = :sku AND on_hand - reserved >= :qty;
```

- `stock_item` **không** được lưu qua repository Spring Data JDBC ([ADR-014](ADR-014-spring-data-jdbc.md)). Lưu cả aggregate sẽ `UPDATE` mọi cột, kể cả `reserved` đã đọc trước đó, và ghi đè lần giữ hàng đang chạy song song, dẫn tới bán quá. Mọi thay đổi tồn kho (giữ, nhả, gửi, nhận trả, điều chỉnh) chỉ đi qua câu SQL có điều kiện.

- Số dòng cập nhật = 0 nghĩa là dòng đó thiếu hàng. Chạy hết các dòng để gom đủ danh sách SKU thiếu cho khách, rồi rollback toàn bộ đơn.
- Các SKU được cập nhật theo thứ tự mã cố định để tránh deadlock.
- Thêm `CHECK (reserved >= 0 AND on_hand >= reserved)` làm lưới an toàn cuối.
- `ordering` gọi `ReserveStockUseCase` của `inventory.stock` (`application.port.driving`) qua adapter của chính ordering, chấp nhận dùng chung giao dịch (AR-1; cập nhật theo [ADR-015](ADR-015-cau-truc-module-theo-context.md)).

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Khoá bi quan `SELECT ... FOR UPDATE` rồi kiểm tra | Đúng nhưng nhiều câu lệnh hơn, giữ khoá lâu hơn |
| Khoá lạc quan bằng `version` và thử lại | Nhiều lần thử lại khi tranh chấp cao |
| Giữ hàng trên Redis (DECR) | Rất nhanh nhưng phải đồng bộ hai nơi lưu, dễ lệch. Để dành cho flash sale chặng 4 |
| Saga giữa hai dịch vụ | Cần khi đã tách dịch vụ, quá phức tạp cho monolith |

## Hệ quả

- Đúng đắn được đảm bảo bởi database, kiểm chứng bằng test đồng thời với Testcontainers.
- Một dòng SKU nóng có thể thành nút thắt khi flash sale (AR-2).
