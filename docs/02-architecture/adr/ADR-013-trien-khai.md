# ADR-013: Triển khai: Docker Compose cục bộ, một máy chủ ảo cho demo

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Phải chạy được toàn bộ bằng một lệnh (NFR-OPS-01). Q5 (demo công khai, chi phí) chưa trả lời, nên dùng mặc định chi phí thấp.

## Quyết định

- Cục bộ: Docker Compose gồm Nginx, Storefront, Admin, backend, PostgreSQL, Redis, MinIO, Mailpit.
- Demo (chặng 3, giả định cho Q5): một máy chủ ảo nhỏ chạy cùng bộ Compose, chứng chỉ thật, CDN cho file tĩnh, sao lưu PostgreSQL + WAL ra lưu trữ ngoài.
- CD từ GitHub Actions: build image, đẩy registry, triển khai bằng SSH.
- Lưu ý khi viết Dockerfile và Compose:
  - Image Temurin JRE **không có sẵn `curl`**, nên healthcheck của backend phải tự cài (`apt-get install -y --no-install-recommends curl`) hoặc dùng cách kiểm tra khác.
  - Image `postgres:18` đổi thư mục dữ liệu: volume gắn vào **`/var/lib/postgresql`**, không còn `/var/lib/postgresql/data`.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Kubernetes | Học được nhiều nhưng nặng cho một người, chi phí cao |
| PaaS (Render, Fly.io, Railway) | Dễ nhưng ít học vận hành, giới hạn ở gói miễn phí |

## Hệ quả

- Rẻ, giống môi trường cục bộ.
- Một máy chủ không đạt được 99,9% một cách tin cậy; báo cáo số đo thật và đường mở rộng (SAD 9.3).
- Nếu Q5 đổi, chỉ ADR này và SAD mục 9.2 thay đổi.
