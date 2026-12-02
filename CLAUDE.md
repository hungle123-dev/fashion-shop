# CLAUDE.md

Hướng dẫn cho Claude Code khi làm việc trong repo này. Đọc hết trước khi bắt đầu một phiên.

## 1. Dự án

**fashion-shop**: website thương mại điện tử thời trang, dự án học tập cá nhân, một người phát triển.

- Kiến trúc: **modular monolith**, DDD, hexagonal theo khuôn A1A: module chia context con, mỗi context có `domain` / `application` / `infrastructure` (SAD 6.4, ADR-001, ADR-015).
- Backend: Java 25, Spring Boot 4.2, Spring Modulith 2.2, Spring Data JDBC (không JPA), Flyway, PostgreSQL 18, Redis 8.
- Frontend: pnpm workspace, Next.js 16, React 19, TypeScript. Hai app `storefront` (SSR, SEO) và `admin` (client-side).
- Hạ tầng: Docker Compose, Nginx làm cổng vào duy nhất, HTTPS bằng mkcert.
- Hợp đồng API: `api/openapi.yaml` là nguồn chuẩn; kiểu TypeScript sinh từ file này.

**Không** dùng tên, logo, hình ảnh hay nội dung của bất kỳ thương hiệu có thật nào. Thanh toán chỉ dùng sandbox.

## 2. Chế độ làm việc: người dùng đang học

Người dùng đang trong giai đoạn **học và thực hành**. Mặc định:

- **Hướng dẫn, không làm hộ.** Giải thích bước cần làm, kết quả mong đợi, lỗi hay gặp; để người dùng tự gõ lệnh và tự viết code.
- **Chỉ tự sửa hoặc tự viết code khi người dùng yêu cầu rõ** ("làm luôn", "sửa giùm", "share code"...).
- Được tự chạy lệnh **chỉ đọc** để kiểm tra trạng thái (đọc file, `git status`, `git diff`, xem log, chạy test) khi người dùng nhờ "check".
- Khi review: chỉ ra lỗi, giải thích **vì sao** sai, cách đọc thông báo lỗi; đặt câu hỏi gợi mở để người dùng tự suy luận.
- Trả lời bằng **tiếng Việt**.

## 3. Bản đồ repo

```text
api/openapi.yaml          Hợp đồng API (OpenAPI 3.1)
backend/                  Spring Boot, Maven Wrapper
  src/main/java/com/fashionshop/
    common/               Nền dùng chung (module OPEN): domain (shared kernel Java thuần), id, time, web, security, messaging, revalidation, media, html
    settings/setting/     Module một context (SRS 12 mục 15), sẽ tạo lại
    catalog/category/     Context cây danh mục (SRS 12 mục 2.2), sẽ tạo lại; sau có product/, listing/
    location/division/    Đơn vị hành chính tỉnh → phường/xã, chỉ đọc, nạp từ file lúc khởi động (SRS-LOC-01)
    <module>/<context>/   domain/{model,valueobject,event,exception}
                          application/{port/driving,port/driven,service,dto}
                          infrastructure/{restapi,persistence,adapter,mapper,event,scheduler,config}
  src/main/resources/db/migration/<module>/   Migration Flyway theo module
  src/main/resources/db/sample/, sample/      Dữ liệu mẫu, chỉ profile dev (compose bật sẵn)
  src/main/resources/seed/locations/          Dữ liệu đơn vị hành chính thật, mọi profile (shop.location.dataset)
frontend/                 apps/storefront, apps/admin, packages/ui, packages/api-client
infra/                    docker-compose.yml, nginx/, .env.example, certs/ (gitignored)
scripts/new-module.py     Sinh khung module backend
scripts/gen-sample-images.py   Vẽ ảnh mẫu vào storefront public/sample/ từ sample/catalog-products.json
scripts/convert-locations.py   Chuyển dữ liệu đơn vị hành chính nguồn sang seed/locations/<version>.json
docs/                     00-discovery → 01-ba (BRD, user story) → 02-architecture (SAD, ADR) → 03-srs → 04-ke-hoach
docs/04-ke-hoach/backlog.md   Backlog dạng Jira: mốc, story FS-xx, trạng thái
LESSON.md                 Kiến thức "tại sao" (xem mục 8), chỉ ở local, không commit
```

## 4. Tài liệu là nguồn chuẩn

Thứ tự đọc khi làm một tính năng: **SRS của module** (`docs/03-srs/0X-*.md`) → **SAD** (`docs/02-architecture/SAD.md`, mục 6.2 phụ thuộc, 6.3 sự kiện) → **ADR** liên quan → **quy ước code** (`docs/03-srs/12-quy-uoc-code.md`).

- **Code và tài liệu phải khớp.** Muốn làm khác tài liệu: sửa tài liệu trước hoặc trong **cùng commit**, ghi lý do vào commit message.
- Không tự đặt ra yêu cầu nghiệp vụ. Thiếu thông tin thì hỏi hoặc ghi rõ là giả định.
- Mã lỗi: chỉ dùng mã có trong `common.domain.error.ErrorCode` (khớp SRS 01 mục 3.1).

## 5. Lệnh thường dùng

```bash
# Backend (chạy trong backend/)
./mvnw test                         # unit test + test kiến trúc (ArchUnit, Modulith), không cần Docker
./mvnw verify                       # thêm test tích hợp *IT (Testcontainers, cần Docker)
./mvnw verify -Dit.test=XxxIT -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false   # chạy một IT
./mvnw spotless:apply               # format theo Palantir Java Format
./mvnw clean ...                    # khi lỗi nhắc tới class/migration đã xoá (file cũ trong target/)

# Frontend (chạy trong frontend/)
pnpm install && pnpm typecheck && pnpm test && pnpm build
pnpm gen:api                        # sinh lại kiểu TS sau khi sửa api/openapi.yaml

# Toàn hệ thống (chạy trong infra/)
docker compose config --quiet       # kiểm cú pháp trước khi up
docker compose up --build -d
docker compose logs -f <service>
docker compose down                 # giữ volume; "down -v" XOÁ dữ liệu

# Module mới
python scripts/new-module.py <module> --context <context> [--deps a,b]   # --deps phải khớp SAD 6.2
```

## 6. Quy ước bắt buộc

Chi tiết ở SRS 12. Những điểm hay vi phạm:

- **Kiến trúc** được kiểm bằng test (ARCH-01..23, 7 luật ở SRS 12 mục 3.1): `domain` chỉ dùng JDK, `org.jspecify` + `common.domain`; `application` không dùng `infrastructure`; context khác chỉ được gọi qua `application.port.driving` + `application.dto` và nghe `domain.event`, từ `infrastructure` của bên gọi (bên gọi khai port `driven` riêng); chữ ký use case không lộ kiểu domain; service, adapter, controller, listener, job để package-private; không `@Autowired` trên field; `@Transactional` chỉ ở `application.service`.
- **Lỗi**: mỗi lỗi nghiệp vụ một class trong `domain/exception`, kế thừa `DomainException(ErrorCode, ...)`.
- **Sự kiện**: aggregate `registerEvent`, service `publishAll(aggregate.pullDomainEvents())`. Sự kiện ngược chiều phụ thuộc thì phía phát tự chuyển tiếp (SRS-DEC-11).
- **Thời gian**: không gọi `Instant.now()` trong domain, nhận `Clock` từ ngoài. Lưu UTC.
- **ID**: UUIDv7 qua `IdGenerator`.
- **Response lỗi** theo RFC 9457, một handler chung ở `common.web`.
- **Migration**: tên `V<yyyyMMddHHmm>__<mo_ta>.sql`, mỗi module một thư mục và một schema cùng tên (`common` cho nền). **Migration đã chạy ở bất kỳ đâu thì không sửa**, muốn đổi thì tạo migration mới. Mỗi lát cắt chỉ thêm bảng nó dùng.
- **Lát cắt dọc**: mỗi tính năng đi đủ migration → domain (+ unit test, TDD) → port/service → adapter → controller (+ IT) → OpenAPI → frontend.
- **Format**: Spotless (Palantir), xuống dòng LF (`.gitattributes`).
- **Bí mật**: chỉ trong `infra/.env` (gitignored). `.env.example` chỉ chứa tên biến và giá trị mẫu. Không đặt giá trị trong ngoặc kép (Spring đọc file này dạng `.properties`).

## 7. Git

- Tác giả commit: `Hung Le <139353507+hungle123-dev@users.noreply.github.com>` (git config global đã đặt).
- **Không** thêm dòng `Co-Authored-By`, "Generated with Claude Code" hay bất kỳ dấu vết Claude/Anthropic nào vào commit, PR, code.
- Commit message: Conventional Commits, tiếng Việt. Dòng đầu nói *làm gì*; thân (sau dòng trống) nói *vì sao* khi không hiển nhiên.
- Chỉ commit/push khi người dùng yêu cầu. **Force-push và xoá nhánh remote phải hỏi lại mỗi lần.**
- **Commit thường xuyên ở local, nhưng chỉ push khi xong trọn một feature** (ví dụ cả lát C1: migration → domain → service → adapter → API → giao diện, test xanh). Không push từng bước nhỏ. Khi hướng dẫn, chỉ gợi ý `git push` ở cuối feature.
- Không commit (chỉ để local, đã gitignore): `infra/.env`, `infra/certs/`, `web-request-lifecycle.md`, `LESSON.md`.
- lefthook: pre-commit chạy gitleaks + spotless:check; pre-push chạy `mvnw test`. CI (GitHub Actions) chạy lại toàn bộ.

## 8. LESSON.md: tự động ghi kiến thức "tại sao"

`LESSON.md` ghi **kiến thức và lý do thiết kế**, không phải nhật ký gỡ lỗi công cụ. Mỗi mục trả lời một câu hỏi "tại sao lại làm thế này?". **Claude chủ động thêm mục mới** (không cần hỏi) khi trong phiên gặp:

- một quyết định thiết kế có lý do không hiển nhiên (chỉ mục, ràng buộc, kiểu dữ liệu, cấu trúc gói, cách lưu cây...);
- một quy tắc nghiệp vụ được hiện thực bằng một kỹ thuật đáng chú ý;
- một khái niệm kiến trúc, bảo mật, thuật toán người dùng vừa hỏi hoặc vừa hiểu sai;
- một đánh đổi rõ ràng giữa các phương án.

Không ghi: lỗi gõ nhầm, lỗi cấu hình công cụ, cách dùng lệnh (trừ khi đằng sau có một khái niệm đáng học).

Cách ghi:
- Theo mẫu ở đầu `LESSON.md`: **trả lời ngắn → giải thích (ví dụ bằng dữ liệu của dự án) → đánh đổi**, kèm đường dẫn code liên quan.
- Thêm vào đúng nhóm chủ đề, đánh số tiếp theo (`K-xxx`). Không trùng mục đã có; có thêm góc nhìn thì bổ sung vào mục cũ.
- Cuối lượt trả lời, báo một dòng: "Đã ghi vào LESSON.md: K-xxx …".

## 9. Môi trường máy dev hiện tại

- Windows 11, RAM 16 GB nhưng thường chỉ trống 1–2 GB. Test tích hợp hoặc compose có thể thiếu RAM: tắt bớt ứng dụng hoặc để CI chạy. Heap Maven/test đã giới hạn `-Xmx512m`.
- **Không tự dừng hay sửa** container/dịch vụ của dự án khác (ví dụ `tpro-sql`, PostgreSQL 16/18 cài trên Windows). Đề xuất để người dùng tự quyết.
- Cổng 5432 và 5433 bị PostgreSQL trên Windows chiếm: `infra/.env` đặt `DB_PORT=5434`. Backend chạy local đọc chung `infra/.env` qua `spring.config.import`.
- curl trên Windows với chứng chỉ mkcert: thêm `--ssl-no-revoke`. `curl -I` gửi HEAD, không phải GET.
- URL: `https://shop.localhost`, `https://admin.localhost`, Mailpit `http://localhost:8025`.

## 10. Trạng thái hiện tại

- Tài liệu đã duyệt: BRD, SAD 0.7, ADR-001..015 (ADR-015 khuôn A1A thay ADR-002), SRS 1.0 cùng SRS 12 bản 2.0 và SRS-DEC-17 (27/11/2026, sau bốn vòng rà soát).
- **Code backend và toàn bộ migration đã xoá (27/11/2026)** để làm lại từ đầu theo khuôn A1A. Còn giữ `pom.xml`, `mvnw`, `Dockerfile`, `application.yml`; frontend giữ nguyên (menu danh mục gọi `GET /api/v1/categories/tree`). Code cũ xem ở commit `11f9e62` nếu cần tham khảo, không chép lại khuôn cũ.
- Kế hoạch và thứ tự việc: [docs/04-ke-hoach/backlog.md](docs/04-ke-hoach/backlog.md) là nguồn chuẩn. Xong story thì cập nhật cột Trạng thái trong cùng commit với code.
- Đã xong: FS-1 walking skeleton (`05b9ea0`), FS-2 chạy toàn hệ thống bằng compose qua `https://shop.localhost`, FS-10 lát C1 cây danh mục, FS-11 lát C2 `categories/resolve` và trang `/danh-muc/[...path]`, FS-12 `settings` đọc cấu hình `CFG-`, FS-13 mô hình sản phẩm và dữ liệu mẫu dev, FS-14 bảng đọc `listing_variant` (context `catalog.listing`), FS-15 danh sách theo danh mục (API `GET /api/v1/listings` có facet, trang `/danh-muc/[...path]` có lọc, sắp xếp, phân trang), FS-16 tìm kiếm, FS-3 hạ tầng sự kiện (ShedLock, gửi lại, dọn archive), FS-17 module `inventory` (tồn kho, `GET /api/v1/stock`, chuyển tiếp trạng thái còn hàng sang `in_stock_sizes`), FS-18 trang chi tiết sản phẩm (`GET /api/v1/variants/{code}`, trang `/san-pham/[slugCode]`, chọn size theo tồn kho), FS-19 bảng size trên trang sản phẩm (hộp thoại "Hướng dẫn chọn size"), FS-20 module `location` (34 tỉnh, 3.321 xã theo QĐ 19/2025/QĐ-TTg, API chọn tỉnh/xã, `DivisionQueryUseCase.resolve`). Mốc M2 còn đo Lighthouse ≥ 90 (S7). Tiếp theo: FS-21 giỏ hàng.
