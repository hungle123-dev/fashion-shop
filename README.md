# Fashion Shop

Dự án học fullstack: website thương mại điện tử thời trang một thương hiệu.
Backend Spring Boot 4 modular monolith (DDD, Hexagonal), frontend Next.js, PostgreSQL.

| Thư mục | Nội dung |
|---|---|
| [docs/](docs/README.md) | Discovery → BRD → SAD/ADR → SRS (đã duyệt) |
| [api/openapi.yaml](api/openapi.yaml) | Hợp đồng API (ADR-011) |
| [backend/](backend) | Spring Boot 4.2, Spring Modulith 2.2, Java 25 |
| [frontend/](frontend) | pnpm workspace: `apps/storefront`, `apps/admin`, `packages/ui`, `packages/api-client` |
| [infra/](infra/README.md) | Docker Compose, Nginx |
| [scripts/](scripts) | `new-module.py`: sinh khung module (SRS-CODE-35) |

## Chạy nhanh

```powershell
cd backend; ./mvnw verify          # unit, kiến trúc, tích hợp (cần Docker)
cd frontend; pnpm install; pnpm dev:storefront
docker compose -f infra/docker-compose.yml up --build   # toàn bộ, xem infra/README.md
```

Cài git hook một lần: `lefthook install` (gitleaks, Spotless, unit test; HOOK-01).
