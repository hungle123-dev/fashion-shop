# ADR-008: Hai ứng dụng Next.js: Storefront và Admin

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

SEO là yêu cầu chính của trang công khai (TC-01, NFR-SEO-01). Trang quản trị không cần SEO và có nhu cầu tương tác khác.

## Quyết định

- **Storefront**: Next.js App Router. Trang chủ, danh mục, sản phẩm, trang tĩnh render phía máy chủ và cache theo tag; backend gọi revalidate khi dữ liệu đổi. Tồn kho, giỏ, checkout, tài khoản chạy trên trình duyệt.
- **Admin**: Next.js chủ yếu chạy phía trình duyệt, TanStack Query.
- Dùng chung design system, kiểu sinh từ OpenAPI.
- Frontend không chứa logic nghiệp vụ, không truy cập database.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Một app chung cho cả hai | Ít code hơn nhưng bundle, bảo mật và triển khai dính nhau |
| SPA thuần (Vite + React) | Kém SEO cho trang công khai |

## Hệ quả

- HTML nhanh và tốt cho SEO; dữ liệu nhạy thời gian không bị cache sai.
- Phải quản lý hai luồng build và hai container.
