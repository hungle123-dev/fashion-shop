# ADR-012: Nginx làm điểm vào, Storefront và API cùng origin

| Mục | Nội dung |
|---|---|
| Trạng thái | Đề xuất |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Muốn dùng cookie phiên an toàn mà không phải cấu hình CORS phức tạp; cần TLS, nén, cache file tĩnh, giới hạn kích thước request.

## Quyết định

- Nginx định tuyến: `shop` → Storefront cho trang, `/api/*` → backend; `admin` → Admin cho trang, `/api/admin/*` → backend.
- Nginx lo TLS, HTTP/2, nén, header bảo mật, cache file tĩnh có hash.
- Không đặt logic nghiệp vụ ở Nginx. Không mở đường dẫn nội bộ (`/internal/*`) của Storefront ra ngoài.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| API ở tên miền riêng + CORS | Cookie phải `SameSite=None`, dễ cấu hình sai |
| API gateway (Spring Cloud Gateway, Kong) | Chưa cần khi chỉ có một backend |

## Hệ quả

- Không cần CORS cho trình duyệt; CSRF xử lý bằng token.
- Nginx là điểm hỏng duy nhất ở bản demo (AR-6).
