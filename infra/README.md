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

Backend chạy profile `dev` (FS-13b): Flyway nạp thêm danh mục và bảng size mẫu (`backend/src/main/resources/db/sample/`),
rồi `SampleProductJob` nạp 8 sản phẩm mẫu nếu DB chưa có sản phẩm nào; ảnh mẫu ở `https://shop.localhost/sample/…`.

| Lệnh / thao tác | Kết quả đúng | Kiểm tra gì |
|---|---|---|
| `docker compose logs backend \| grep "sản phẩm mẫu"` | `Đã nạp 8 sản phẩm mẫu` (lần đầu) hoặc `bỏ qua` (lần sau) | Dữ liệu mẫu, không nạp trùng |
| `curl -o /dev/null -w "%{http_code}" https://shop.localhost/sample/ao-thun-co-tron-den-1.webp` | `200` | Ảnh mẫu trong `public/` của storefront |

Job lỗi giữa chừng thì xoá sản phẩm (`DELETE FROM catalog.product`, bảng con xoá theo) hoặc cả dữ liệu dev
(`docker compose down -v`) rồi khởi động lại. DB đã chạy `dev` thì luôn chạy `dev`: bỏ profile, Flyway báo thiếu
migration của `db/sample`.
Menu và trang danh mục cache 60 giây (SRS-FE-05), nên sửa dữ liệu xong có thể phải chờ.

### Mã HTTP của trang danh mục (SRS-FE-24)

Cần có danh mục `nam/giay` đang hiển thị và một dòng `catalog.category_redirect` với `old_path = 'nam/giay-cu'` trỏ tới
nó. Lệnh dưới dùng `curl -s -o /dev/null -w "%{http_code} %{redirect_url}"`:

| URL | Kết quả mong đợi | Kiểm điều gì |
|---|---|---|
| `https://shop.localhost/danh-muc/nam/giay` | `200` | Tìm thấy |
| `https://shop.localhost/danh-muc/nam/giay-cu?size=M&size=L` | `308 https://shop.localhost/danh-muc/nam/giay?size=M&size=L` | Path cũ chuyển hướng vĩnh viễn, giữ query (US-29 #3) |
| URL của danh mục đang ẩn (hoặc có tổ tiên ẩn) | `404` | US-01 #3 |
| `https://shop.localhost/danh-muc/Nam` | `404` | Path sai định dạng là 404, không phải 400 (SRS-CAT-07) |

Mã HTTP chỉ đúng khi trang không stream trước lúc gọi API: không thêm `loading.tsx` hay `<Suspense>` cho trang này.

### Mã HTTP của trang sản phẩm (SRS-FE-24)

Mã 6 ký tự cuối URL được sinh ngẫu nhiên lúc nạp mẫu, mỗi DB một khác. Lấy URL thật trong bảng đọc:
`SELECT url_path FROM catalog.listing_variant WHERE product_name = 'Áo thun cổ tròn cotton'`. Ví dụ dưới dùng
`ao-thun-co-tron-cotton-den-<mã>`, cùng cách gọi curl như trên:

| URL | Kết quả mong đợi | Kiểm điều gì |
|---|---|---|
| `https://shop.localhost/san-pham/ao-thun-co-tron-cotton-den-<mã>` | `200` | Tìm thấy |
| `https://shop.localhost/san-pham/sai-chu-<mã>` | `308` về URL chuẩn | Phần chữ sai vẫn tìm theo mã (SRS-CAT-06) |
| `https://shop.localhost/san-pham/<MÃ VIẾT HOA>?utm=x` | `308` về URL chuẩn, giữ `?utm=x` | Mã không phân biệt hoa thường, giữ query (SRS-FE-04) |
| `https://shop.localhost/san-pham/zzzzzz`, `.../abc` | `404` | Mã không có hoặc sai định dạng |
| URL của sản phẩm nháp (`UPDATE catalog.product SET status = 'DRAFT'`) | `404` sau tối đa 60 giây cache | SRS-CAT-02 |
