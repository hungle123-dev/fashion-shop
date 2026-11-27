# ADR-010: Tìm kiếm: PostgreSQL ở MVP, OpenSearch ở chặng 3

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Cần tìm tiếng Việt có dấu và không dấu, lọc theo nhiều thuộc tính có số đếm. MVP muốn ít thành phần (Q6).

## Quyết định

- MVP: PostgreSQL với `pg_trgm`, chỉ mục GIN trên cột `search_text` đã bỏ dấu sẵn; lọc bằng truy vấn trên bảng đọc tối ưu. **Bỏ dấu ở ứng dụng** (NFD, bỏ dấu kết hợp, `đ` → `d`, chữ thường; xem SRS 02 mục 4), cùng một hàm cho dữ liệu và từ khoá. Không dùng `unaccent()` trong chỉ mục vì hàm này không `IMMUTABLE`.
- Chặng 3: chuyển sang OpenSearch (analyzer tiếng Việt, aggregations cho bộ lọc), đồng bộ qua sự kiện thay đổi của catalog (`ProductChanged`, `CategoryChanged`) và `StockStatusChanged` từ inventory.
- Truy vấn tìm kiếm nằm sau port `ProductSearch` để thay adapter không ảnh hưởng nơi gọi.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| OpenSearch ngay từ MVP | Thêm thành phần lớn trước khi cần |
| Meilisearch / Typesense | Đơn giản hơn nhưng ít phổ biến trong doanh nghiệp |

## Hệ quả

- MVP đủ dùng ở quy mô nhỏ; S4 (100.000 SKU) được kiểm chứng ở chặng 3.
- Chặng 3 phải xử lý đồng bộ dữ liệu cuối cùng nhất quán.
