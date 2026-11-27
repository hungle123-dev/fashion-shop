# ADR-007: Xác thực bằng phiên phía máy chủ, quản trị bắt buộc TOTP

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Storefront và API cùng origin ([ADR-012](ADR-012-nginx-cung-origin.md)). Cần thu hồi phiên ngay khi đổi mật khẩu hay khoá tài khoản (NFR-SEC-*).

## Quyết định

- Spring Security + Spring Session lưu ở Redis, cookie `HttpOnly`, `Secure`, `SameSite=Lax`, có token CSRF.
- Hai realm tách biệt: khách hàng (`customer`) và quản trị (`staff`), cookie và thời hạn khác nhau.
- Quản trị bắt buộc TOTP, đăng nhập ở tên miền admin riêng.
- Mật khẩu băm bằng Argon2id (hoặc bcrypt).

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| JWT lưu ở localStorage | Dễ bị XSS đánh cắp, khó thu hồi |
| Keycloak / dịch vụ định danh ngoài | Học được OIDC nhưng thêm một thành phần lớn. Có thể làm ở chặng sau |

## Hệ quả

- Backend vẫn không giữ trạng thái trong bộ nhớ, scale ngang được vì phiên nằm ở Redis.
- App di động sau này cần thêm luồng token riêng.
