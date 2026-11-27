# Chạy toàn bộ hệ thống bằng Docker Compose

1. Tạo chứng chỉ cục bộ (một lần, cần [mkcert](https://github.com/FiloSottile/mkcert)):

   ```powershell
   mkcert -install
   mkcert -cert-file infra/certs/local.pem -key-file infra/certs/local-key.pem shop.localhost admin.localhost
   ```

2. Chép `infra/.env.example` thành `infra/.env` và đổi mật khẩu.
3. Chạy:

   ```powershell
   docker compose -f infra/docker-compose.yml up --build
   ```

| Địa chỉ | Là gì |
|---|---|
| https://shop.localhost | Storefront |
| https://admin.localhost | Trang quản trị |
| http://localhost:8025 | Mailpit, xem email gửi đi |

`*.localhost` tự trỏ về máy mình trên trình duyệt hiện đại, không cần sửa file hosts.

Máy ít RAM: build từng image một (`docker compose build backend`, rồi `storefront`, `admin`) trước khi `up -d`.

## Kiểm tra sau khi chạy

`docker compose ps` phải thấy `backend`, `postgres`, `redis`, `mailpit` là `healthy`. Nginx chỉ khởi động khi backend đã
healthy (`depends_on: service_healthy`), nên thấy `nginx` chạy là backend đã sẵn sàng. Trên Windows thêm
`--ssl-no-revoke` cho curl.

| Lệnh | Kết quả mong đợi | Kiểm điều gì |
|---|---|---|
| `curl https://shop.localhost/api/v1/status` | `200`, `{"status":"UP","time":"…Z"}` | Nginx → backend → PostgreSQL |
| Mở `https://shop.localhost` | Thấy chữ `UP` và giờ UTC | Trình duyệt → Nginx → storefront (SSR) → backend |
| `curl -o /dev/null -w "%{http_code} %{redirect_url}" http://shop.localhost/` | `301 https://shop.localhost/` | HTTP chuyển sang HTTPS |
| `curl -o /dev/null -w "%{http_code}" https://shop.localhost/actuator/health` | `404` | Nginx không mở actuator ra ngoài |
| `curl -o /dev/null -w "%{http_code}" https://admin.localhost/` | `200` | App admin |
| `docker compose logs backend \| grep -E "WARN\|ERROR"` | Không có dòng nào | Khởi động sạch, Flyway chạy xong |

Database mới chưa có danh mục nên menu hiện "Chưa có danh mục nào" (chưa có màn hình quản trị FS-44 và dữ liệu mẫu
FS-13). Muốn thử menu thì thêm tay vài dòng `catalog.category` bằng `docker compose exec postgres psql -U shop -d shop`.
Menu cache 60 giây (SRS-FE-05), nên sửa dữ liệu xong có thể phải chờ.
