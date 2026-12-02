# Backlog và kế hoạch (dạng Jira)

| Mục | Nội dung |
|---|---|
| Phiên bản | 0.1 |
| Cập nhật | 27/11/2026 |
| Nguồn | [User story](../01-ba/user-stories.md) (51 US, 12 epic), [discovery brief mục 3.3](../00-discovery/02-discovery-brief.md) (chặng), [SAD 6.2](../02-architecture/SAD.md) (phụ thuộc module), [SRS](../03-srs/README.md) |

Tài liệu này chỉ **sắp thứ tự và chia việc**. Yêu cầu nằm ở user story và SRS; ở đây không thêm yêu cầu mới. Cập nhật cột Trạng thái khi xong việc, trong cùng commit với code.

## 1. Quy ước

| Khái niệm Jira | Ở dự án này |
|---|---|
| **Epic** | Epic EP01 – EP12 của user story, cộng `EP00 Nền móng` (kỹ thuật) |
| **Story** | Một **lát cắt dọc** (SRS 12 mục 6): có thể gồm một hoặc vài US, hoặc một phần US |
| **Task** | Một bước trong lát (xem mục 2) |
| **Key** | `FS-<số>`, không đổi khi sắp lại thứ tự |
| **Ưu tiên** | Theo user story: `Must`, `Should`. Việc kỹ thuật ghi `Nền` |
| **Điểm** | Ước lượng tương đối (1, 2, 3, 5, 8). 1 điểm ≈ lát nhỏ cỡ C1. Chỉ để so sánh, không phải cam kết |
| **Trạng thái** | `Done`, `In Progress`, `To Do`, `Blocked` |
| **Mốc** (Sprint/Release) | M1 – M6 thuộc MVP (chặng 1, 2); M7 trở đi là chặng 3, 4 |

**Definition of Done** của một story: theo [SRS README](../03-srs/README.md#định-nghĩa-hoàn-thành-definition-of-done). Tóm tắt: mọi tiêu chí chấp nhận có test `USxx_ACy_…`, khớp `openapi.yaml`, test kiến trúc xanh, màn hình đủ trạng thái tải/lỗi/rỗng và dùng được ở 360 px, thao tác quản trị có nhật ký, CI xanh.

**Git:** mỗi story một nhánh `feat/<module>-<việc>` (SRS-CODE-09), commit từng task ở local, push khi story Done.

## 2. Task mẫu của một story (lát cắt dọc)

Mỗi story backend có đủ các task dưới đây, bỏ task không áp dụng (ví dụ lát chỉ đọc không có sự kiện):

| # | Task | Kết quả |
|---|---|---|
| T1 | Đọc SRS module, SAD 6.2/6.3, chốt tên class theo SRS 12 mục 4 | Không còn câu hỏi mở |
| T2 | Migration `V<yyyyMMddHHmm>__…sql` (chỉ bảng lát này dùng) | Flyway chạy được |
| T3 | Domain + unit test (TDD) | `*Test` xanh |
| T4 | Port `driving`/`driven`, dto, service | Use case gọi được bằng port giả |
| T5 | Adapter lưu trữ / gọi module khác + `*AdapterIT` | IT xanh trên Testcontainers |
| T6 | Controller + `*ControllerTest` (`@WebMvcTest`) | Mã lỗi đúng SRS-GEN mục 3 |
| T7 | `api/openapi.yaml`, `pnpm gen:api` | Kiểu TS sinh lại |
| T8 | Frontend (trang, trạng thái tải/lỗi/rỗng, 360 px, axe) | Chạy được qua `https://shop.localhost` |
| T9 | `…ApiIT` / E2E cho tiêu chí chấp nhận | Mọi `USxx_ACy` có test |
| T10 | Cập nhật bảng này, `LESSON.md` nếu có điều đáng học | Story Done, push |

## 3. Bảng tổng quan

| Mốc | Mục tiêu | Epic chính | Story | Điểm | Trạng thái |
|---|---|---|:-:|:-:|---|
| M1 | Nền móng chạy được | EP00 | 3 | 7 | **Done** 3/3 |
| M2 | Khách xem được danh mục, sản phẩm | EP01, EP02, EP11 (một phần) | 11 | 30 | 11/11 Done, chưa đo Lighthouse (S7) |
| M3 | Khách mua được hàng (COD + online) | EP03, EP04, EP05, EP12 | 13 | 44 | To Do |
| M4 | Tài khoản khách | EP06 | 6 | 17 | To Do |
| M5 | Quản trị | EP07 – EP10 | 14 | 47 | To Do |
| M6 | SEO, tuân thủ, hoàn thiện MVP | EP11 | 5 | 12 | To Do |
| M7+ | Scale, vận hành, mở rộng (chặng 3, 4) | — | xem mục 10 | — | Chưa chia |

Thứ tự mốc theo phụ thuộc: phải có sản phẩm (M2) mới có giỏ (M3); trang quản trị cần đăng nhập quản trị (FS-40) trước mọi màn hình quản trị. Dữ liệu mẫu (FS-13) thay cho màn hình quản trị trong M2 – M4.

---

## 4. M1 – Nền móng (EP00)

| Key | Loại | Tiêu đề | Tham chiếu | Ưu tiên | Điểm | Phụ thuộc | Trạng thái |
|---|---|---|---|---|:-:|---|---|
| FS-1 | Story | Walking skeleton backend: `common`, migration `common`, ARCH-01..23, `GET /api/v1/status` | SRS 12 mục 2.4, 2.5, 13 | Nền | 3 | — | **Done** (`05b9ea0`) |
| FS-2 | Story | Chạy toàn hệ thống bằng một lệnh: compose up, Nginx → storefront/admin → backend, trang status hiển thị qua `https://shop.localhost` | SAD, ADR-013 | Nền | 2 | FS-1 | **Done** (`feat/infra-compose`) |
| FS-3 | Story | Hạ tầng sự kiện: ShedLock (bảng `common.shedlock`), JOB-04 gửi lại sự kiện lỗi, JOB-08 dọn archive. Làm cùng lát đầu tiên có `@ApplicationModuleListener` (FS-17) | SRS-GEN-16 – 19, JOB-04, JOB-08 | Nền | 2 | FS-1 | **Done** (`feat/inventory-stock`) |

Task của FS-2: `docker compose config --quiet`; build image backend; kiểm healthcheck `/actuator/health/readiness`; CI (`ci.yml`) chạy `mvnw verify` và `pnpm build` xanh. Cách kiểm lại bằng tay: [infra/README.md](../../infra/README.md) mục "Kiểm tra sau khi chạy".

---

## 5. M2 – Xem hàng (EP01, EP02)

| Key | Loại | Tiêu đề | Tham chiếu | Ưu tiên | Điểm | Phụ thuộc | Trạng thái |
|---|---|---|---|---|:-:|---|---|
| FS-10 | Story | **C1** Cây danh mục: `GET /api/v1/categories/tree`, menu storefront | US-01 #1, #3; 02-catalog mục 5, thiết kế C1/C2 | Must | 2 | FS-1 | **Done** (`feat/catalog-category-tree`) |
| FS-11 | Story | **C2** Giải URL danh mục `GET /api/v1/categories/resolve`, trang `/danh-muc/[...path]`, chuyển hướng path cũ | SRS-CAT-07, US-29 #3, US-46 | Must | 3 | FS-10 | **Done** (`feat/catalog-category-resolve`) |
| FS-12 | Story | `settings`: đọc cấu hình `CFG-` qua use case (chưa có màn hình sửa) | 08-quan-tri mục 3, SRS 12 mục 15 | Must | 2 | FS-1 | **Done** (`feat/settings-doc-cau-hinh`) |
| FS-13 | Story | Mô hình sản phẩm: `product`, `variant`, `sku`, ảnh, bảng size; script dữ liệu mẫu cho dev | 02-catalog mục 2, SRS-CAT-01 – 05; S4 | Must | 5 | FS-10 | Done |
| FS-14 | Story | Bảng đọc `listing_variant`, dựng lại toàn bộ (SRS-CAT-10) | SRS-CAT-09, 10 | Must | 3 | FS-13 | **Done** (`feat/catalog-listing-variant`) |
| FS-15 | Story | Danh sách theo danh mục: lọc, sắp xếp, chia trang | US-01, US-02, US-03, US-05; SRS-CAT-11; SRS-FE-06 | Must | 5 | FS-11, FS-14 | **Done** (`feat/catalog-listings`) |
| FS-16 | Story | Tìm kiếm | US-04; SRS-CAT-12 | Must | 2 | FS-15 | **Done** (`feat/catalog-search`) |
| FS-17 | Story | `inventory.stock`: bảng tồn kho, tạo dòng khi có SKU mới (nghe `SkuCreated`), tình trạng còn hàng `GET` công khai | SRS-INV-02 – 06; US-08 | Must | 3 | FS-13, FS-3 | **Done** (`feat/inventory-stock`) |
| FS-18 | Story | Trang chi tiết sản phẩm: chi tiết biến thể, chuyển màu, chọn size và tình trạng | US-06, US-07, US-08; SRS-CAT-06, 13; SRS-INV-05 | Must | 3 | FS-14, FS-17 | **Done** (`feat/product-detail`) |
| FS-19 | Story | Bảng size trên trang sản phẩm | US-09; SRS-CAT-18 | Should | 1 | FS-18 | **Done** (`feat/size-chart`) |
| FS-20 | Story | `location`: nạp đơn vị hành chính từ file có phiên bản, API chọn tỉnh/xã | 02-catalog mục 9, SRS-LOC-01 | Must | 1 | FS-1 | **Done** (`feat/location-division`) |

Task của FS-13, chia hai phần:

- **13a** (xong, `feat/catalog-product-model`): migration 6 bảng; domain `catalog.product` (luật SRS-CAT-03 – 05, 15, 16, sinh mã biến thể và mã SKU, `SkuCreated`); `CreateProductUseCase`; lưu bằng Spring Data JDBC (bảng con lồng hai tầng). Chưa có API: tạo sản phẩm qua REST cần đăng nhập quản trị (FS-40).
- **13b** (xong): profile `dev` (compose bật sẵn). Danh mục và bảng size mẫu nạp bằng SQL ở `db/sample/` vì không phát sự kiện; sản phẩm nạp bằng `SampleProductJob` qua use case (tạo → gắn ảnh → `ACTIVE`) để phát `SkuCreated`. Thêm `ChangeProductStatusUseCase`, `ReplaceVariantImagesUseCase`, `ProductQueryUseCase`, `CategoryQueryUseCase.findIdByPath`. Ảnh mẫu tự vẽ bằng `scripts/gen-sample-images.py` vào `frontend/apps/storefront/public/sample/`. Aggregate `SizeChart` để sang FS-48, nơi có luật SRS-CAT-18.

Task của FS-14 (xong, `feat/catalog-listing-variant`): migration bật `pg_trgm` (`common`) và bảng `listing_variant`; context `catalog.listing` (dựng bằng script) với `ListingPolicy` (luật biến thể hiển thị SRS-CAT-01, `category_ids` gồm tổ tiên, `color_count`, `search_text` bỏ dấu qua `SearchText`), `RebuildListingUseCase` (khoá bảng, giữ `in_stock_sizes`, xoá rồi ghi lại trong một giao dịch). Đọc dữ liệu qua `ProductQueryUseCase.findAllForListing` (mới) và `CategoryQueryUseCase.tree` (có sẵn). URL chuẩn của biến thể tính ở product (`VariantPath`) vì SRS-CAT-13 và `SkuQueryUseCase` cũng cần. Dev: `SampleListingJob` dựng lại mỗi lần khởi động, sau `SampleProductJob`. Để lại: controller `listing-rebuild` và sự kiện `ListingRebuilt` (FS-40, cùng audit); cập nhật từng phần theo `ProductChanged`/`CategoryChanged` (khi có use case sửa); `sku_stock_state` và `ApplySkuStockStatusUseCase` (FS-17).

Task của FS-15, chia hai phần:

- **15a** (xong, `feat/catalog-listings`): API `GET /api/v1/listings` ở context `catalog.listing`. Migration thêm cột `sizes`, `discount_percent` (facet size cần cả size hết hàng; công thức % giảm chỉ ở product). Category thêm `CategoryQueryUseCase.findVisibleByPath` (trả `Optional`, không ném lỗi của category). Domain: `ListingFilter` → `ListingCriteria` (giải slug danh mục con, mở rộng UNISEX qua `GenderFilter`), `ListingFacetPolicy` (nhãn màu, cộng UNISEX vào Nam và Nữ, mọi danh mục con), `ColorFamily` bản riêng kèm test so khớp với product, `SizeOrder` ghép thứ tự size từ các màu (sắp xếp tô-pô, vì `size_sort` chỉ là vị trí trong từng màu). SQL facet dùng CTE cờ `m_*`. Bắt buộc `category_path` (tìm kiếm không danh mục để FS-16).
- **15b** (xong): trang `/danh-muc/[...path]` dùng API. `lib/listing-params.ts` đổi qua lại URL tiếng Việt ↔ bộ lọc ↔ query API, bỏ qua giá trị lạ (Vitest). Lưới thẻ, phân trang và trạng thái rỗng render trên server. Bộ lọc: thẻ bộ lọc đang áp dụng trên lưới (khảo sát mục 2.3) và ngăn kéo "Lọc & Sắp xếp" chọn trên bản nháp, đếm trực tiếp bằng TanStack Query, bấm "Xem N sản phẩm" mới đổi URL (`router.replace` trong `useTransition`, lưới mờ khi chờ). Bố cục ngăn kéo là bản tạm, nâng cấp khi đối chiếu được giao diện trang tham chiếu. Canonical và `noindex` theo SRS-FE-07. Cài Tailwind CSS 4 và Vitest cho storefront (SRS 10, SRS 11 đã chọn từ trước). Ảnh `unoptimized` tới khi có `common.media`.

Task của FS-16 (`feat/catalog-search`):

- **16a**: `GET /api/v1/listings` nhận `q`, `category_path` thành tuỳ chọn (cần ít nhất một). Domain `SearchTerms` (cắt 100 ký tự, bỏ dấu, tối đa 8 từ, bỏ trùng); từ khoá nằm trong **phạm vi** (WHERE của CTE facet), không phải một nhóm lọc. `ILIKE` thoát `\ % _`. Cách sắp `RELEVANCE` (`common.similarity`), chỉ hợp lệ khi có `q`, mặc định khi có `q`. Không có danh mục thì facet `subcategory` rỗng. Bỏ API `categories/featured` (trùng gốc của `categories/tree`).
- **16b**: trang `/tim-kiem` (không cache, `noindex`), ô tìm kiếm dạng form thuần ở header và trang 404, gợi ý danh mục cấp 1 khi không có kết quả. Thanh lọc, ngăn kéo, lưới dùng chung với trang danh mục qua `ListingScope` (`category` hoặc `search`).

Task của FS-17, làm cùng FS-3 (`feat/inventory-stock`):

- **17a**: FS-3. ShedLock (`common.shedlock`, `common.scheduling`), `EventRepublishJob` (JOB-04: gửi lại sự kiện lỗi quá `min-age`, báo một lần sự kiện bị bỏ), `EventArchiveCleanupJob` (JOB-08: xoá archive quá 7 ngày).
- **17b**: module `inventory` (`allowedDependencies` common, catalog, settings). Bảng `stock_item`, `stock_movement`; `CatalogEventListener` nghe `SkuCreated` tạo dòng tồn 0; `AdjustStockUseCase` (SRS-INV-07: cập nhật có điều kiện, `FOR UPDATE` lấy tồn trước, lịch sử, phát `StockStatusChanged` khi qua mốc 0); `GET /api/v1/stock?sku_id=` (không cache). Product: `SkuQueryUseCase.skus`, `allSkuIds`. Dev: `SampleStockJob` nhập tồn mẫu (có SKU hết hàng, sắp hết, còn nhiều). Màn quản trị điều chỉnh tồn để lại FS-40 trở đi.
- **17c**: `catalog.sku_stock_state`, `ApplySkuStockStatusUseCase` (bỏ sự kiện cũ theo `stock_version`, tính lại `in_stock_sizes`, phát `ListingStockChanged`); `StockEventListener` của inventory chuyển tiếp (SRS-DEC-11); dựng lại bảng đọc tính `in_stock_sizes` từ `sku_stock_state`. Kết quả: trang danh mục lọc size có kết quả.

Task của FS-18 (`feat/product-detail`):

- **18a**: `GET /api/v1/variants/{code}` ở `catalog.listing`, hỏi product qua `ProductDetailPort` (product thêm `ProductQueryUseCase.findByVariantCode`). Domain: `VariantCode.parse` (không phân biệt hoa thường), `ProductDetailSnapshot.openableVariant` (SRS-CAT-02), `VariantPagePolicy` (ô chọn màu, `purchasable`, breadcrumb); tách `ListingPolicy.isVisible` dùng chung với bảng đọc. `anySizeInStock` đọc `in_stock_sizes`. Mọi trường hợp không mở được đều 404.
- **18b**: trang `/san-pham/[slugCode]` render trên máy chủ, không `loading.tsx`: mã sai, nháp → 404; phần chữ sai, mã viết hoa → 308 giữ query. Ảnh vuốt ngang (scroll-snap) và phóng to trong `<dialog>`; giá gạch ngang, nhãn giảm; ô màu là link; mô tả, chất liệu, bảo quản; metadata, canonical, JSON-LD `Product`, `BreadcrumbList`. Cache tag `variant:<code>`, `category-tree` (bỏ `product:<id>`, xem SRS 10 bảng route).
- **18c**: `PurchasePanel` trên trình duyệt gọi `GET /api/v1/stock` (`no-store`): SKU vắng hoặc hết thì gạch ngang, `aria-disabled`; nhãn "Sắp hết"; mọi size hết thì nút "Hết hàng"; chưa chọn size thì báo và focus nhóm size; lỗi tải thì vẫn chọn được, có nút thử lại. Không mua được thì không có nút. Thêm vào giỏ thật để FS-21 (hiện thông báo tạm).

Task của FS-19 (`feat/size-chart`):

- **19a**: product đọc bảng size đang gắn qua `SizeChartReadPort` (`JdbcClient`, `jsonb` đọc dạng chữ rồi Jackson đổi sang `List`), trả kèm `ProductDetailView`; listing chuyển tiếp thành `sizeChart` của `GET /api/v1/variants/{code}`, vắng mặt khi chưa gắn. Chỉ đọc: aggregate `SizeChart` và luật SRS-CAT-18 để FS-48.
- **19b**: `SizeChartDialog` (nút "Hướng dẫn chọn size", `<dialog>`, `<table>` có `caption` và `th scope`), đặt ngoài `PurchasePanel` để màu không mua được vẫn xem được.

Task của FS-20 (`feat/location-division`): module `location`, context `division`, chỉ phụ thuộc `common`. Dữ liệu từ Quyết định 19/2025/QĐ-TTg qua bản chuyển MIT (SAD OPEN-4), sinh bằng `scripts/convert-locations.py` vào `backend/src/main/resources/seed/locations/2026-09-20.json` (34 tỉnh, 3.321 xã). Đổi so với SRS bản trước: file nằm trong classpath thay vì `infra/seed` (image backend không thấy `infra/`). `DivisionDatasetJob` (mọi profile) đọc file → `LoadDivisionDatasetUseCase`: `DivisionDataset` kiểm toàn file trước khi ghi, khoá `dataset_version`, file không mới hơn thì bỏ qua, file thiếu tỉnh đang có thì dừng khởi động, upsert theo lô, tắt phường không còn trong file (không xoá, có lại thì bật lại). `WardSelectionPolicy`: chỉ phường `active`, sắp Collator tiếng Việt. API `GET /api/v1/locations/provinces`, `…/provinces/{code}/wards` (cache một ngày, tỉnh lạ 404); `DivisionQueryUseCase.resolve` cho ordering, customer. Chưa có giao diện: ô chọn tỉnh/xã làm cùng trang checkout (FS-24/25).

**Mốc M2 xong khi:** từ menu vào danh mục, lọc, tìm, mở trang sản phẩm, chọn màu/size thấy tình trạng còn hàng; Lighthouse ≥ 90 trên trang danh mục (S7).

---

## 6. M3 – Mua hàng (EP03, EP04, EP05, EP12)

| Key | Loại | Tiêu đề | Tham chiếu | Ưu tiên | Điểm | Phụ thuộc | Trạng thái |
|---|---|---|---|---|:-:|---|---|
| FS-21 | Story | Giỏ hàng: thêm, sửa, xoá, giỏ khách vãng lai bằng `cart_token`, giỏ luôn cập nhật | US-10, US-11, US-12; SRS-CART-01 – 06 | Must | 5 | FS-18, FS-12 | To Do |
| FS-22 | Story | Phiên khách: `SessionPrincipalResolver`, `SessionWriter`, Spring Session Redis | SRS 12 mục 2.5 (`common.security`), SRS-GEN-05 – 08 | Nền | 2 | FS-1 | To Do |
| FS-23 | Story | `inventory`: giữ, nhả hàng (`ReserveStockUseCase`…), chống bán quá | SRS-INV-01, 11; ARCH-06; S3 | Must | 3 | FS-17 | To Do |
| FS-24 | Story | Báo giá checkout: phí ship, tổng tiền, kiểm tra giỏ | US-16; SRS-ORD-04; 05-ordering mục 3.1 | Must | 3 | FS-21, FS-20 | To Do |
| FS-25 | Story | Đặt hàng COD không cần tài khoản, idempotency, mã đơn | US-14, US-17, US-19; SRS-ORD-05 – 10 | Must | 5 | FS-24, FS-23, FS-22 | To Do |
| FS-26 | Story | Trang xác nhận đơn, xoá món đã đặt khỏi giỏ | US-20; SRS-FE-13; SRS-CART-09 | Must | 2 | FS-25 | To Do |
| FS-27 | Story | `notification`: email xác nhận đơn (Mailpit), chống gửi trùng | US-21; SRS-NTF-01 – 06 | Must | 3 | FS-25, FS-3 | To Do |
| FS-28 | Story | Thanh toán online: adapter giả lập + VNPay sandbox, IPN, trang quay về | US-18; SRS-PAY-01 – 08, 14 | Must | 8 | FS-25 | To Do |
| FS-29 | Story | Tự huỷ đơn quá hạn thanh toán (JOB-01), đối soát (JOB-02) | US-50; SRS-ORD-15; SRS-PAY-09 | Must | 3 | FS-28 | To Do |
| FS-30 | Story | Thanh toán đến muộn, hoàn tiền tự động (JOB-03) | US-51; SRS-PAY-10 – 12; SRS-ORD-16 | Must | 3 | FS-29 | To Do |
| FS-31 | Story | Tra cứu đơn bằng mã + email | US-22; SRS-ORD-11, 12 | Must | 2 | FS-25 | To Do |
| FS-32 | Story | Khách tự huỷ đơn | US-23; SRS-ORD-14; SRS 12 mục 14 (lát mẫu) | Should | 2 | FS-31 | To Do |
| FS-33 | Task | Test E2E luồng mua hàng; test đồng thời chống bán quá; test gửi lặp không trùng đơn | S3, S8; 11-kiem-thu | Must | 3 | FS-25, FS-28 | To Do |

**Mốc M3 xong khi:** khách vãng lai mua được bằng COD và bằng VNPay sandbox, nhận email, tra cứu được đơn; FS-33 xanh trong CI. Đây là **MVP chặng 2 phần khách**.

---

## 7. M4 – Tài khoản khách (EP06)

| Key | Loại | Tiêu đề | Tham chiếu | Ưu tiên | Điểm | Phụ thuộc | Trạng thái |
|---|---|---|---|---|:-:|---|---|
| FS-34 | Story | Đăng ký và xác thực email | US-24; SRS-ACC-01 – 05 | Must | 3 | FS-22, FS-27 | To Do |
| FS-35 | Story | Đăng nhập, đăng xuất, khoá tạm khi sai nhiều lần | US-25; SRS-ACC-06 – 09, 15 | Must | 3 | FS-34 | To Do |
| FS-36 | Story | Quên và đặt lại mật khẩu | US-26; SRS-ACC-10 – 12 | Must | 2 | FS-35 | To Do |
| FS-37 | Story | Hồ sơ, đổi mật khẩu, sổ địa chỉ | US-27; SRS-ACC-13, 14 | Should | 3 | FS-35, FS-20 | To Do |
| FS-38 | Story | Lịch sử đơn; checkout dùng địa chỉ đã lưu | US-28, US-15; SRS-ORD-13 | Should | 3 | FS-37, FS-25 | To Do |
| FS-39 | Story | Gộp giỏ khi đăng nhập | US-13; SRS-CART-07, 08 | Should | 3 | FS-35, FS-21 | To Do |

---

## 8. M5 – Quản trị (EP07 – EP10)

| Key | Loại | Tiêu đề | Tham chiếu | Ưu tiên | Điểm | Phụ thuộc | Trạng thái |
|---|---|---|---|---|:-:|---|---|
| FS-40 | Story | `staff`: đăng nhập quản trị, TOTP bắt buộc, mã khôi phục, quản trị viên đầu tiên | US-44 (một phần); SRS-ADM-01 – 06, 09 | Must | 5 | FS-22 | To Do |
| FS-41 | Story | Tài khoản quản trị, vai trò, mời, khoá; quản trị viên cuối cùng | US-44; SRS-ADM-07, 08 | Must | 3 | FS-40 | To Do |
| FS-42 | Story | `audit`: nhật ký thao tác (nghe `AuditableEvent`), màn hình xem | US-45; SRS-ADM-13 – 15 | Must | 3 | FS-40, FS-3 | To Do |
| FS-43 | Story | Khung app admin: layout, phân quyền theo quyền, `If-Match`/412 | SRS-FE-21, 22 | Must | 2 | FS-40 | To Do |
| FS-44 | Story | Quản lý danh mục (tạo, sửa, chuyển cha, xoá, chuyển hướng path) | US-29; SRS-CAT-08, 14 | Must | 3 | FS-43, FS-42 | To Do |
| FS-45 | Story | `common.media`: tải ảnh, xử lý ảnh, JOB-07 dọn ảnh chưa gắn | SRS-GEN-25; SRS-CAT-17 | Must | 3 | FS-43 | To Do |
| FS-46 | Story | Tạo và sửa sản phẩm, biến thể, SKU, ảnh | US-30; SRS-CAT-15 | Must | 5 | FS-44, FS-45 | To Do |
| FS-47 | Story | Trạng thái hiển thị sản phẩm; `common.revalidation` làm mới cache storefront | US-31; SRS-CAT-16; SRS-GEN-30; SRS-FE-05 | Must | 3 | FS-46 | To Do |
| FS-48 | Story | Quản lý bảng size | US-32; SRS-CAT-18 | Should | 2 | FS-46 | To Do |
| FS-49 | Story | Điều chỉnh tồn kho, lịch sử tồn kho (nhập CSV là Should) | US-33, US-34; SRS-INV-07 – 10 | Must | 3 | FS-43, FS-23 | To Do |
| FS-50 | Story | Danh sách, tìm đơn; xác nhận đơn (cả hàng loạt) | US-35, US-36; SRS-ORD-17, 18 | Must | 3 | FS-43, FS-25 | To Do |
| FS-51 | Story | Cập nhật giao hàng, giao thất bại và nhận lại hàng, nhân viên huỷ đơn | US-37, US-38, US-39; SRS-ORD-19, 20 | Must | 5 | FS-50 | To Do |
| FS-52 | Story | Hoàn tiền (gồm hoàn thủ công) | US-40; SRS-PAY-13 | Must | 2 | FS-51, FS-30 | To Do |
| FS-53 | Story | `content`: banner trang chủ, trang tĩnh (`common.html` lọc HTML); `settings`: màn hình sửa cấu hình | US-41, US-42, US-43; SRS-ADM-10 – 12 | Must | 5 | FS-45, FS-12 | To Do |

**Mốc M5 xong khi:** mọi thao tác quản trị đi qua TOTP, có kiểm quyền (ARCH-05) và có bản ghi nhật ký (DoD mục 5).

---

## 9. M6 – SEO, tuân thủ, hoàn thiện MVP (EP11)

| Key | Loại | Tiêu đề | Tham chiếu | Ưu tiên | Điểm | Phụ thuộc | Trạng thái |
|---|---|---|---|---|:-:|---|---|
| FS-60 | Story | URL thân thiện, canonical, mã HTTP đúng cho SEO | US-46; SRS-FE-07, 24 | Must | 2 | FS-11, FS-18 | To Do |
| FS-61 | Story | Metadata, dữ liệu có cấu trúc, sitemap, robots | US-47; SRS-FE-16 – 18 | Must | 3 | FS-60 | To Do |
| FS-62 | Story | Đồng ý cookie | US-48; SRS-FE-19 | Must | 2 | FS-2 | To Do |
| FS-63 | Story | Đo lường (GA4 sau khi đồng ý) | US-49; SRS-FE-20 | Should | 2 | FS-62 | To Do |
| FS-64 | Task | Rà soát MVP: JOB-05, JOB-06 dọn dữ liệu; README; Lighthouse, axe toàn trang; quét bảo mật CI | JOB-05, 06; S7; NFR-A11Y-01 | Must | 3 | M3 – M5 | To Do |

**MVP xong** khi M1 – M6 Done (discovery brief mục 3.3: chặng 1 + chặng 2).

---

## 10. Sau MVP (chặng 3, 4) – chưa chia story

Ghi lại để không quên; sẽ chia story khi bắt đầu chặng, sau khi có tài liệu cho phần đó.

| Epic dự kiến | Nội dung (discovery brief mục 3.3) | Bằng chứng cần có |
|---|---|---|
| EP13 Hiệu năng và cache | Cache, CDN, tìm kiếm full-text | Load test S1, S2, S5, S6 trước/sau tối ưu |
| EP14 Vận hành | Log có cấu trúc (SRS-GEN-20), metrics, tracing, dashboard, triển khai cloud | Dashboard, link demo, uptime S11 |
| EP15 Mở rộng | Voucher, đánh giá, wishlist, đổi trả, flash sale có hàng đợi | Thêm module không sửa lõi (S9) |

## 11. Việc đang mở (không thuộc story nào)

| Key | Việc | Ghi chú |
|---|---|---|
| FS-90 | ~~Quyết định có tạo lại `LESSON.md`~~ **Done** | Tạo lại ở local (gitignored), giữ CLAUDE.md mục 8 |
| FS-91 | Log console chưa in `requestId` | Làm trong EP14 hoặc sớm hơn nếu cần gỡ lỗi |
| FS-92 | Test E2E mã HTTP trang danh mục và trang sản phẩm (SRS-FE-24: không có → 404, path cũ hay URL sản phẩm sai phần chữ → 308) | Chưa có công cụ E2E; hiện kiểm bằng curl ở [infra/README.md](../../infra/README.md). Làm cùng FS-33 |
