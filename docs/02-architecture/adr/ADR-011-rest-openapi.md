# ADR-011: REST + OpenAPI viết trước

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Frontend và backend do cùng một người viết nhưng ở hai ngôn ngữ; cần hợp đồng rõ để không lệch (NFR-MNT-01).

## Quyết định

- REST JSON, đường dẫn có phiên bản `/api/v1`, `/api/admin/v1`, `/api/webhooks`.
- File OpenAPI là nguồn sự thật, viết trước khi code; sinh kiểu TypeScript cho frontend, kiểm tra backend khớp hợp đồng trong CI.
- Lỗi theo RFC 9457 Problem Details kèm mã lỗi nghiệp vụ ổn định.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| GraphQL | Linh hoạt cho frontend nhưng khó cache HTTP, thêm độ phức tạp |
| Code-first sinh OpenAPI từ controller | Nhanh hơn nhưng hợp đồng dễ thay đổi ngoài ý muốn |

## Hệ quả

- Cache HTTP và công cụ chuẩn dùng được ngay.
- Phải giữ file OpenAPI cập nhật; CI bắt lệch.
