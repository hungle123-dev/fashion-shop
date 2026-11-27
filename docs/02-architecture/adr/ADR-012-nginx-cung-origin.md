# ADR-012: Nginx làm điểm vào, Storefront và API cùng origin

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Muốn dùng cookie phiên an toàn mà không phải cấu hình CORS phức tạp; cần TLS, nén, cache file tĩnh, giới hạn kích thước request.

## Quyết định

- Nginx định tuyến: `shop` → Storefront cho trang, `/api/*` → backend; `admin` → Admin cho trang, `/api/admin/*` → backend.
- Nginx lo TLS, HTTP/2, nén, header bảo mật, cache file tĩnh có hash.
- Không đặt logic nghiệp vụ ở Nginx. Không mở đường dẫn nội bộ (`/internal/*`) của Storefront ra ngoài.
- Cấu hình cần đúng ngay từ đầu:
  - **Header bảo mật** đặt trong một file `include` dùng chung, mỗi dòng `add_header … always;`. Không có `always` thì trang lỗi 4xx, 5xx không có HSTS. File này include ở **mọi** `location`, vì `add_header` khai trong một `location` sẽ xoá hết khai báo ở cấp trên.
  - **DNS của Docker:** `resolver 127.0.0.11 valid=10s;` và `proxy_pass` dùng **biến không kèm URI** (`set $api http://backend:8080; proxy_pass $api;`). Nếu không, Nginx giữ IP cũ của container sau khi triển khai lại. Thêm `/` hay URI sau biến thì Nginx thay toàn bộ đường dẫn.
  - **Storefront:** `proxy_buffering off;` để HTML render từng phần của Next.js không bị giữ lại.
  - **Địa chỉ khách:** Nginx là lớp ngoài cùng nên **ghi đè** `X-Forwarded-For $remote_addr` (SRS 01 mục 7).
  - **Kích thước request:** `client_max_body_size 1m` mặc định, riêng đường dẫn tải ảnh khoảng `12m` (dư cho phần mở rộng của multipart, SRS 01 mục 2).

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| API ở tên miền riêng + CORS | Cookie phải `SameSite=None`, dễ cấu hình sai |
| API gateway (Spring Cloud Gateway, Kong) | Chưa cần khi chỉ có một backend |

## Hệ quả

- Không cần CORS cho trình duyệt; CSRF xử lý bằng token.
- Nginx là điểm hỏng duy nhất ở bản demo (AR-6).
