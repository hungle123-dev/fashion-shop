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
