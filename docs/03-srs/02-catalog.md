# 02. Catalog: danh mục, sản phẩm, tìm kiếm (kèm Location)

User story: US-01 – US-09, US-29 – US-32, US-46, US-47 · Quy tắc: RULE-CAT-01 – 08, RULE-ADM-05, 06 · ADR: [ADR-010](../02-architecture/adr/ADR-010-tim-kiem.md)

## 1. Mô hình

```text
Category (cây) ──< Product (mẫu) ──< Variant (màu: giá, ảnh, mã, trang riêng) ──< Sku (size)
```

| Trạng thái | Product | Variant |
|---|---|---|
| `DRAFT` | Nháp, khách không thấy (US-31 #1) | (không có, theo product) |
| `ACTIVE` | Đang bán | Đang bán |
| `DISCONTINUED` | Ngừng bán: trang vẫn mở, không mua được (RULE-CAT-07) | Ngừng bán: không hiện trong ô chọn màu (US-07 #3), trang của nó vẫn mở |

**SRS-CAT-01. Biến thể hiển thị** (dùng cho danh mục, tìm kiếm, ô chọn màu) khi: product `ACTIVE`, variant `ACTIVE`, có ít nhất 1 ảnh, danh mục chính đang hiển thị (RULE-CAT-06).

**SRS-CAT-02. Biến thể mua được** khi hiển thị theo SRS-CAT-01. Trang của biến thể mở được (200) khi product `ACTIVE` hoặc `DISCONTINUED` và variant có ảnh; ngược lại 404.

## 2. Dữ liệu

```sql
CREATE SCHEMA IF NOT EXISTS catalog;   -- migration đầu của module, script new-module.py sinh sẵn

CREATE TABLE catalog.category (
  id              uuid         PRIMARY KEY,
  parent_id       uuid         CONSTRAINT category_parent_fk REFERENCES catalog.category(id),
  name            varchar(80)  NOT NULL,
  slug            varchar(120) NOT NULL,
  path            varchar(500) NOT NULL UNIQUE,      -- 'nam/giay/chay-bo', tính lại khi đổi slug hoặc cha
  depth           smallint     NOT NULL CHECK (depth BETWEEN 0 AND 3),   -- tối đa 4 cấp
  sort_order      integer      NOT NULL DEFAULT 0,
  visible         boolean      NOT NULL DEFAULT true,
  seo_title       varchar(70),
  seo_description varchar(160),
  version         integer      NOT NULL DEFAULT 0,
  created_at      timestamptz  NOT NULL DEFAULT now(),
  updated_at      timestamptz  NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX category_sibling_slug
  ON catalog.category (parent_id, slug) NULLS NOT DISTINCT;   -- danh mục gốc (parent_id NULL) cũng không trùng slug; PostgreSQL 15+

CREATE TABLE catalog.category_redirect (
  old_path     varchar(500) PRIMARY KEY,
  category_id  uuid NOT NULL REFERENCES catalog.category(id) ON DELETE CASCADE,   -- xoá danh mục thì bỏ luôn chuyển hướng tới nó
  created_at   timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ON catalog.category_redirect (category_id);

CREATE TABLE catalog.size_chart (
  id          uuid         PRIMARY KEY,
  name        varchar(80)  NOT NULL,
  size_system varchar(40)  NOT NULL,                -- ví dụ "Quốc tế", "EU"
  columns     jsonb        NOT NULL,                -- ["Size","Ngực (cm)","Eo (cm)"]
  rows        jsonb        NOT NULL,                -- [["S","86-91","71-76"], ...]
  version     integer      NOT NULL DEFAULT 0,
  updated_at  timestamptz  NOT NULL DEFAULT now()
);

CREATE TABLE catalog.product (
  id                  uuid          PRIMARY KEY,
  name                varchar(150)  NOT NULL,
  slug                varchar(120)  NOT NULL,       -- sinh từ tên, dùng trong URL
  description         text          NOT NULL DEFAULT '',   -- HTML đã lọc, tối đa 10.000 ký tự
  material            varchar(500)  NOT NULL DEFAULT '',
  care                varchar(500)  NOT NULL DEFAULT '',
  primary_category_id uuid          NOT NULL CONSTRAINT product_primary_category_fk REFERENCES catalog.category(id),
  gender              varchar(8)    NOT NULL CHECK (gender IN ('MEN','WOMEN','KIDS','UNISEX')),
  size_chart_id       uuid          REFERENCES catalog.size_chart(id),
  status              varchar(14)   NOT NULL CHECK (status IN ('DRAFT','ACTIVE','DISCONTINUED')),
  ever_published      boolean       NOT NULL DEFAULT false,
  launched_at         timestamptz,                  -- lần đầu ACTIVE, dùng sắp xếp "Mới nhất"
  version             integer       NOT NULL DEFAULT 0,
  created_at          timestamptz   NOT NULL DEFAULT now(),
  updated_at          timestamptz   NOT NULL DEFAULT now()
);
CREATE INDEX ON catalog.product (primary_category_id);   -- khoá ngoại không tự có chỉ mục: SRS-CAT-14 kiểm "còn sản phẩm"
CREATE INDEX ON catalog.product (size_chart_id);         -- SRS-CAT-18 kiểm "còn sản phẩm gắn"

CREATE TABLE catalog.product_category (                -- danh mục phụ (RULE-CAT-01)
  product_id  uuid NOT NULL REFERENCES catalog.product(id) ON DELETE CASCADE,
  category_id uuid NOT NULL CONSTRAINT product_category_category_fk REFERENCES catalog.category(id),
  PRIMARY KEY (product_id, category_id)
);
CREATE INDEX ON catalog.product_category (category_id);  -- khoá chính bắt đầu bằng product_id, không dùng được khi tìm theo category_id

CREATE TABLE catalog.variant (
  id               uuid         PRIMARY KEY,
  product_id       uuid         NOT NULL REFERENCES catalog.product(id) ON DELETE CASCADE,
  code             varchar(6)   NOT NULL UNIQUE,      -- SRS-ADD-06, chữ thường + số, không đổi
  color_name       varchar(60)  NOT NULL,             -- "Đen / Trắng"
  color_family     varchar(10)  NOT NULL,             -- SRS-ADD-04
  color_hex        char(7)      NOT NULL,             -- "#111111", cho ô chọn màu
  price            bigint       NOT NULL CHECK (price > 0),
  compare_at_price bigint       CHECK (compare_at_price IS NULL OR compare_at_price > price),  -- RULE-CAT-04
  status           varchar(14)  NOT NULL CHECK (status IN ('ACTIVE','DISCONTINUED')),
  sort_order       integer      NOT NULL DEFAULT 0,
  UNIQUE (product_id, color_name)
);

CREATE TABLE catalog.variant_image (
  id          uuid         PRIMARY KEY,
  variant_id  uuid         NOT NULL REFERENCES catalog.variant(id) ON DELETE CASCADE,
  storage_key varchar(300) NOT NULL,
  alt         varchar(200) NOT NULL CHECK (length(trim(alt)) > 0),   -- US-30 #3, US-06 #5
  width       integer      NOT NULL,
  height      integer      NOT NULL,
  sort_order  integer      NOT NULL
);
CREATE INDEX ON catalog.variant_image (variant_id);

CREATE TABLE catalog.sku (
  id          uuid        PRIMARY KEY,
  variant_id  uuid        NOT NULL REFERENCES catalog.variant(id) ON DELETE CASCADE,
  code        varchar(40) NOT NULL UNIQUE,            -- RULE-CAT-08, không đổi
  size_label  varchar(20) NOT NULL,
  size_sort   integer     NOT NULL,
  created_at  timestamptz NOT NULL DEFAULT now(),
  UNIQUE (variant_id, size_label)
);
```

**SRS-CAT-03.** Nhóm màu (`color_family`): `BLACK` Đen, `WHITE` Trắng, `GREY` Xám, `BEIGE` Be, `BROWN` Nâu, `RED` Đỏ, `PINK` Hồng, `ORANGE` Cam, `YELLOW` Vàng, `GREEN` Xanh lá, `BLUE` Xanh dương, `NAVY` Xanh navy, `PURPLE` Tím, `MULTI` Nhiều màu.

**SRS-CAT-04.** Mã biến thể: 6 ký tự từ `23456789abcdefghjkmnpqrstuvwxyz`, sinh ngẫu nhiên, duy nhất. Mã SKU: `<MÃ BIẾN THỂ VIẾT HOA>-<SIZE>` (bỏ ký tự ngoài chữ, số), ví dụ `X1A2B3-M`, `X1A2B3-42-5`. Cả hai không đổi sau khi tạo.

**SRS-CAT-05.** Giá đặt ở biến thể (RULE-CAT-03, 05). % giảm hiển thị = `floor((compare_at − price) × 100 / compare_at)` (RULE-CAT-04, US-06 #2).

## 3. URL

| Trang | URL | Ghi chú |
|---|---|---|
| Danh mục | `/danh-muc/{path}`, ví dụ `/danh-muc/nam/giay/chay-bo` | |
| Sản phẩm (một màu) | `/san-pham/{productSlug}-{colorSlug}-{variantCode}`, ví dụ `/san-pham/ao-thun-chay-bo-den-x1a2b3` | US-46 #1 |
| Tìm kiếm | `/tim-kiem?q=…` | `noindex` (US-04 #6) |

**SRS-CAT-06. Giải URL sản phẩm** (SRS-DEC-03): lấy 6 ký tự sau dấu gạch cuối cùng làm mã biến thể, không phân biệt hoa thường. Không thấy → 404. Thấy nhưng phần còn lại khác URL chuẩn hiện tại → **chuyển hướng vĩnh viễn** (308, SRS-DEC-10) sang URL chuẩn (US-46 #2). Vì thế đổi tên sản phẩm không cần bảng chuyển hướng.

**SRS-CAT-07. Giải URL danh mục.** Tìm `category.path`; không thấy thì tìm `category_redirect.old_path` → chuyển hướng vĩnh viễn (308, SRS-DEC-10) sang path hiện tại của danh mục đó (US-29 #3); không thấy nữa → 404. Danh mục `visible = false` hoặc có tổ tiên bị ẩn → 404 (US-01 #3).

Chuẩn hoá và kiểm tham số `path` (value object `CategoryPath` của `catalog.category`):

| Đầu vào | Xử lý |
|---|---|
| Thiếu hẳn tham số `path` | 400 `VALIDATION_FAILED` (Spring ném `MissingServletRequestParameterException`, handler chung đổi mã, SRS 12 SRS-CODE-29). Không đặt `@NotBlank`: `path=` rỗng rơi vào dòng 404 dưới |
| Có `/` ở đầu hoặc cuối (`/nam/giay/`) | Bỏ đi rồi xử lý tiếp |
| Rỗng sau khi bỏ `/`, có đoạn rỗng (`nam//giay`), quá 4 đoạn, quá 500 ký tự, đoạn không khớp regex slug (01 mục 8), có chữ hoa | 404 `NOT_FOUND`: path không hợp lệ thì không có danh mục nào ở đó. Không trả 400 vì URL rác (bot, gõ tay) không phải lỗi của client gọi API; frontend chỉ cần xử lý một trường hợp |

`CategoryPath.parse(raw)` trả `Optional<CategoryPath>` (rỗng khi không hợp lệ) thay vì ném lỗi: value object không phải biết chuyện 404. Rỗng thì service ném cùng `CategoryNotFoundException` như khi không thấy danh mục. `record CategoryPath(String value) implements ValueObject`: compact constructor kiểm đúng định dạng đã chuẩn hoá và ném `IllegalArgumentException` (lỗi lập trình), vì chỉ `parse` (dữ liệu từ request) và adapter đọc hoặc mapper (dữ liệu trong DB, dùng `new`; ở C1, C2 là `CategoryReadJdbcAdapter`, chưa cần `CategoryMapper`) dựng nó. Không đổi chữ hoa thành chữ thường: path luôn do hệ thống sinh, có chữ hoa nghĩa là URL không phải của shop.

**SRS-CAT-08.** Đổi slug hoặc cha của danh mục: tính lại `path` cho danh mục và **toàn bộ cây con**; với mỗi path cũ ghi một dòng `category_redirect` (RULE-ADM-06). Mỗi khi một danh mục **hoặc con cháu của nó** nhận path mới (tạo, đổi slug, đổi cha), xoá các dòng chuyển hướng có `old_path` trùng path mới (path đã có chủ mới). Ghi chuyển hướng bằng `INSERT … ON CONFLICT (old_path) DO UPDATE SET category_id = EXCLUDED.category_id`, để một path từng được nhiều danh mục dùng không đụng khoá chính.

## 4. Bảng đọc cho danh sách và tìm kiếm

**SRS-CAT-09.** Bảng `catalog.listing_variant`, mỗi biến thể hiển thị (SRS-CAT-01) một dòng (US-01 #4: một thẻ mỗi màu):

```sql
CREATE TABLE catalog.listing_variant (
  variant_id       uuid PRIMARY KEY,
  product_id       uuid NOT NULL,
  variant_code     varchar(6) NOT NULL,
  url_path         varchar(300) NOT NULL,   -- path trần ao-thun-den-x1a2b3, API ghép /san-pham/
  product_name     varchar(150) NOT NULL,
  color_name       varchar(60) NOT NULL,
  color_family     varchar(10) NOT NULL,
  image_key        varchar(300) NOT NULL,
  image_alt        varchar(200) NOT NULL,
  price            bigint NOT NULL,
  compare_at_price bigint,
  discount_percent smallint NOT NULL,      -- % giảm (SRS-CAT-05), product tính sẵn lúc dựng bảng
  gender           varchar(8) NOT NULL,
  category_ids     uuid[] NOT NULL,        -- danh mục chính, phụ và mọi tổ tiên của chúng
  launched_at      timestamptz NOT NULL,
  color_count      smallint NOT NULL,      -- số màu hiển thị của mẫu, cho nhãn "3 màu"
  sizes            text[] NOT NULL,        -- mọi size theo thứ tự hiển thị, cho facet size (SRS-CAT-11)
  in_stock_sizes   text[] NOT NULL,        -- size còn hàng (SRS-DEC-05); biến thể mới: rỗng (tồn kho 0)
  search_text      text NOT NULL           -- tên + màu + tên danh mục, bỏ dấu, chữ thường
);
CREATE INDEX ON catalog.listing_variant USING gin (category_ids);
CREATE INDEX ON catalog.listing_variant USING gin (in_stock_sizes);
CREATE INDEX ON catalog.listing_variant USING gin (search_text gin_trgm_ops);
CREATE INDEX ON catalog.listing_variant (launched_at DESC, variant_id);
CREATE INDEX ON catalog.listing_variant (price, launched_at DESC);
```

`sizes` và `discount_percent` thêm ở FS-15 (migration riêng). `sizes` cần cho facet size: phải trả cả size hết hàng (count 0) và biết thứ tự size của từng màu, mà `in_stock_sizes` thiếu size hết hàng nên mất thứ tự. `discount_percent` lưu sẵn để công thức SRS-CAT-05 chỉ nằm ở product.

**SRS-CAT-10.** Cập nhật bảng đọc:

- Thay đổi trong catalog (sản phẩm, biến thể, ảnh, danh mục): tính lại các dòng liên quan **trong cùng giao dịch**.
- Nhận `StockStatusChanged(skuId, inStock, stockVersion)` của inventory qua use case `ApplySkuStockStatusUseCase` của `catalog.listing` (inventory chuyển tiếp, SRS-DEC-11). Sự kiện chạy bất đồng bộ nên có thể đến **sai thứ tự** (còn → hết → còn trong vài giây). Catalog lưu trạng thái mới nhất trong `catalog.sku_stock_state (sku_id PRIMARY KEY, variant_id, size_label, in_stock boolean, stock_version bigint, updated_at)`, chỉ áp sự kiện có `stockVersion` lớn hơn bản đang lưu (`INSERT … ON CONFLICT DO UPDATE … WHERE stock_version < EXCLUDED.stock_version`), rồi tính lại `in_stock_sizes` của biến thể từ bảng này, theo thứ tự `sizes`. `variant_id`, `size_label` chép từ SKU lúc nhận sự kiện (SKU không đổi biến thể, size), để tính được mà không nạp sản phẩm. Đổi thật thì phát `ListingStockChanged` (tag `variant:<code>`) để làm mới trang sản phẩm. SKU không còn trong catalog, hoặc biến thể chưa lên danh sách: ghi log hoặc chỉ lưu trạng thái, không ném lỗi.
- Lệnh quản trị `POST /api/admin/v1/catalog/listing-rebuild` dựng lại toàn bộ từ bảng catalog (quyền `CATALOG_MANAGE`); `in_stock_sizes` tính từ `sku_stock_state`, không giữ giá trị cũ trong bảng đọc: sự kiện tồn kho có thể tới trước khi biến thể có dòng (lúc khởi động), khi đó trạng thái chỉ nằm ở `sku_stock_state`. Muốn đồng bộ lại cả tồn kho thì chạy thêm lệnh phát lại trạng thái bên inventory (03-inventory SRS-INV-10).
- Khoá: lần áp tồn kho lấy `LOCK TABLE listing_variant IN ROW EXCLUSIVE MODE` trước tiên, lệnh dựng lại lấy `EXCLUSIVE`, nên hai việc không chen nhau giữa lúc đọc `sku_stock_state` và lúc ghi. Các lần áp tồn kho không chặn nhau, nhưng khoá dòng biến thể (`SELECT … FOR UPDATE`) **trước** khi đọc `sku_stock_state`: hai SKU của cùng biến thể đổi trạng thái cùng lúc thì lần sau chờ lần trước commit rồi đọc thấy cả trạng thái của lần trước, không ghi đè mất size.

> Catalog **không** gọi inventory, vì inventory đã gọi catalog (`SkuQueryUseCase` lấy tên sản phẩm cho màn quản trị tồn kho). Gọi cả hai chiều sẽ tạo vòng phụ thuộc mà test kiến trúc chặn.
>
> Vì lý do đó, catalog cũng **không** import kiểu `StockStatusChanged` của inventory: phụ thuộc kiểu qua sự kiện cũng tính là vòng (SRS-DEC-11). Inventory **tự chuyển tiếp**: listener trong `inventory.stock.infrastructure.event` nghe chính `StockStatusChanged`, rồi gọi `ApplySkuStockStatusUseCase` với `ApplySkuStockStatusCommand(eventId, skuId, inStock, stockVersion)` (03-inventory SRS-INV-06). Vẫn chạy sau commit, giao dịch riêng, có gửi lại.

Bỏ dấu: chuẩn hoá NFD, bỏ dấu kết hợp, `đ` → `d`, chữ thường. Cùng một hàm Java dùng cho `search_text` và từ khoá tìm kiếm.

## 5. API công khai

| API | Mô tả |
|---|---|
| `GET /api/v1/categories/tree` | Cây danh mục hiển thị: `id`, `name`, `path`, `children`, theo `sort_order` rồi `name`, `id` (US-01 #1) |
| `GET /api/v1/categories/resolve?path=nam/giay` | SRS-CAT-07. Trả danh mục, `breadcrumb`, danh mục con, SEO. Chuyển hướng → `{ "redirectTo": "/danh-muc/…" }` |
| `GET /api/v1/listings` | SRS-CAT-11 |
| `GET /api/v1/variants/{code}` | SRS-CAT-13 |
| `GET /api/v1/sitemap-entries` | Danh mục hiển thị, biến thể mở được (SRS-CAT-02, trừ `DISCONTINUED`), kèm `updatedAt` |

API nào thuộc context nào (SRS 12 SRS-CODE-36). Chiều phụ thuộc `listing → product → category` quyết định chỗ đặt: API cần dữ liệu của nhiều context đặt ở context phía trên cùng, để không sinh vòng (ARCH-20).

| Context | API |
|---|---|
| `category` | `categories/tree`, `categories/resolve` |
| `listing` | `listings`, `variants/{code}` (cần `listing_variant.in_stock_sizes`, xem SRS-CAT-13), `sitemap-entries` (cần cả danh mục và biến thể) |
| `product` | API quản trị sản phẩm, biến thể, SKU, bảng size (mục 7) |

**Hình dạng `categories/resolve`** (SRS-CAT-07):

```json
// 200, tìm thấy. breadcrumb tính từ gốc đến chính nó; children là danh mục con đang hiển thị, theo sort_order rồi name, id
// seoTitle, seoDescription chưa đặt thì bỏ khỏi body (01 mục 2)
{ "id": "…", "name": "Giày", "path": "nam/giay", "seoTitle": "…", "seoDescription": "…",
  "breadcrumb": [ { "name": "Nam", "path": "nam" }, { "name": "Giày", "path": "nam/giay" } ],
  "children":   [ { "id": "…", "name": "Chạy bộ", "path": "nam/giay/chay-bo", "children": [] } ] }

// 200, path cũ trong category_redirect
{ "redirectTo": "/danh-muc/nam/giay" }
```

- Không thấy, hoặc danh mục (hay tổ tiên) đang ẩn → 404 `NOT_FOUND`.
- Danh mục đích của chuyển hướng đang ẩn → 404, không trả `redirectTo` (chuyển hướng tới trang 404 không có ích).
- Thiếu tham số `path` → 400 `VALIDATION_FAILED`; `path` sai định dạng → 404 (SRS-CAT-07).
- `seoTitle`, `seoDescription` trả nguyên giá trị đã lưu, chưa đặt thì bỏ trường; giá trị mặc định do frontend dựng (10-frontend SRS-FE-16).
- **Quy ước path:** mọi trường `path` trong API catalog (cây, resolve, breadcrumb, `children`, `colors`) là **path trần** của danh mục hoặc sản phẩm (`nam/giay`), không có tiền tố route. Frontend ghép route (`/danh-muc/`, `/san-pham/`). Riêng `redirectTo`, `canonicalPath`, `items[].url` (SRS-CAT-11) và `productUrl` (`SkuView`) là URL trang đầy đủ, vì frontend dùng thẳng để chuyển hướng, đặt thẻ canonical hoặc làm link.
- Trong ứng dụng, kết quả là `CategoryResolutionView`: `sealed interface` với hai record `Found(…)` và `Redirect(String redirectTo)`, toàn kiểu JDK. OpenAPI: response 200 là `CategoryResolution` = `oneOf [CategoryFound, CategoryRedirect]`; `CategoryFound` bắt buộc `id`, `name`, `path`, `breadcrumb` (mảng `CategoryLink`), `children` (mảng `CategoryNode`, tái dùng schema của cây, mỗi con có `children: []`); `CategoryRedirect` bắt buộc `redirectTo`, `additionalProperties: false`. 400, 404 là `application/problem+json`, schema `Problem`. Controller trả `ResponseEntity<?>` với hai record `CategoryResolutionResponse`, `CategoryRedirectResponse` trong `uidto.response` (không trả sealed interface, để Jackson ghi đúng kiểu thật; `CategoryControllerTest` kiểm hình dạng hai nhánh).
- Sắp theo `name` dùng `java.text.Collator` tiếng Việt (`Collator.getInstance(Locale.of("vi"))`), để "Áo" đứng cạnh "Ao" chứ không xuống cuối.

**Thiết kế lát C1, C2** (context `catalog.category`, theo SRS 12 SRS-CODE-17 ngoại lệ "đọc có luật nghiệp vụ"):

| Thành phần | Chữ ký |
|---|---|
| `CategoryId` | `record CategoryId(UUID value) implements ValueObject` |
| `CategoryPath` | `record CategoryPath(String value)`; `static Optional<CategoryPath> parse(String raw)` theo bảng chuẩn hoá ở SRS-CAT-07 |
| `CategorySeo` | `record CategorySeo(@Nullable String title, @Nullable String description) implements ValueObject` |
| `CategoryOutline` | `record CategoryOutline(CategoryId id, @Nullable CategoryId parentId, String name, CategoryPath path, int sortOrder, boolean visible, CategorySeo seo) implements ValueObject`: một dòng `category`, đủ cho cả cây và `resolve` |
| `CategoryTree` | `final class` bất biến `implements ValueObject` (ngoại lệ SRS 12 SRS-CODE-11). `static CategoryTree from(List<CategoryOutline>)` chỉ giữ danh mục hiển thị và có mọi tổ tiên hiển thị (SRS-CAT-07), sắp con theo `sortOrder`, `name` (Collator), `id`. Truy vấn: `List<CategoryNode> roots()`, `Optional<CategoryOutline> findByPath(CategoryPath)`, `Optional<CategoryOutline> findById(CategoryId)`, `List<CategoryOutline> breadcrumbOf(CategoryId)` (từ gốc tới nó), `List<CategoryOutline> childrenOf(CategoryId)`. `record CategoryNode(CategoryOutline outline, List<CategoryNode> children) implements ValueObject` trong `domain.valueobject` |
| `CategoryReadPort` | `List<CategoryOutline> findAllOutlines()`: `SELECT id, parent_id, name, path, sort_order, visible, seo_title, seo_description FROM catalog.category` (không lọc, không sắp: domain lo). `Optional<CategoryId> findRedirect(CategoryPath oldPath)`: `SELECT category_id FROM catalog.category_redirect WHERE old_path = :oldPath` |
| `CategoryNotFoundException` | Constructor nhận `String` (path thô, cắt còn 100 ký tự trong `detail`), vì nhánh `parse` rỗng không có `CategoryPath`. Mã `NOT_FOUND` |
| `CategoryQueryUseCase` | `List<CategoryNodeView> tree()`; `CategoryResolutionView resolve(String path)` |
| Dto | `CategoryNodeView(UUID id, String name, String path, List<CategoryNodeView> children)`; `CategoryResolutionView.Found(UUID id, String name, String path, @Nullable String seoTitle, @Nullable String seoDescription, List<CategoryLinkView> breadcrumb, List<CategoryNodeView> children)` với `children` của từng con rỗng; `CategoryLinkView(String name, String path)`; `CategoryResolutionView.Redirect(String redirectTo)` |
| `CategoryQueryService.resolve` | `CategoryPath.parse` rỗng → `CategoryNotFoundException`. Nạp `findAllOutlines()` → `CategoryTree.from` → `findByPath`: có thì dựng `Found`. Không có thì `findRedirect`: có id và `tree.findById(id)` có (đích còn hiển thị) thì dựng `Redirect("/danh-muc/" + path)`; còn lại `CategoryNotFoundException`. Ghép `/danh-muc/` ở service vì `redirectTo` là URL trang (quy ước path ở trên) |

Cây nhỏ (vài trăm danh mục) nên nạp toàn bộ mỗi lần; frontend cache 60 giây (10-frontend). Không cache phía backend ở MVP.

Test của lát C1, C2 (SRS-TST-01, SRS 12 mục 12):

| Test | Kiểm |
|---|---|
| `CategoryPathTest` | Từng dòng của bảng chuẩn hoá SRS-CAT-07 |
| `CategoryTreeTest` | `US01_AC1_…` sắp theo `sortOrder`, Collator, `id`; `US01_AC3_…` danh mục ẩn kéo cả nhánh; breadcrumb từ gốc; `findById` của danh mục ẩn → rỗng |
| `CategoryQueryServiceTest` (port giả) | Path rác → `CategoryNotFoundException`; chuyển hướng tới đích ẩn → `CategoryNotFoundException`; chuyển hướng hợp lệ → `Redirect("/danh-muc/…")` |
| `CategoryReadJdbcAdapterIT` | Đọc outline (SEO null), `findRedirect` |
| `CategoryControllerTest` | 400 khi thiếu `path` (Problem có `code`), 404 Problem, hình dạng hai nhánh, bỏ `seoTitle` khi null |
| `CategoryApiIT` | `US29_AC3_…` path cũ trả `redirectTo`; cây đầy đủ qua HTTP |

**SRS-CAT-11. Danh sách** (US-01 – 05):

`GET /api/v1/listings?category_path=giay&q=&size=M&size=L&color=BLACK&price_min=500000&price_max=1000000&gender=WOMEN&subcategory=chay-bo&sort=NEWEST&page=1&per_page=24`

| Tham số | Ý nghĩa |
|---|---|
| `category_path` | Danh mục đang xem; gồm sản phẩm của nó và mọi danh mục con (US-01 #2). Không có thì tìm trên mọi danh mục |
| `q` | Từ khoá (SRS-CAT-12). Cần ít nhất một trong `category_path`, `q` |
| `size` (lặp) | Biến thể có **ít nhất một** size đã chọn **còn hàng** (`in_stock_sizes && :sizes`, US-02 #1, #2) |
| `color` (lặp) | `color_family` thuộc tập đã chọn |
| `price_min`, `price_max` | `price` trong khoảng, tính cả hai đầu (US-02 #7) |
| `gender` (lặp) | `WOMEN` khớp `WOMEN` hoặc `UNISEX`; `MEN` khớp `MEN` hoặc `UNISEX`; `KIDS` chỉ khớp `KIDS` (US-02 #8) |
| `subcategory` (lặp) | slug danh mục con trực tiếp của `category_path` |
| `sort` | `NEWEST` (mặc định khi không có `q`, US-03 #1), `PRICE_ASC`, `PRICE_DESC`, `RELEVANCE` (chỉ khi có `q`, mặc định khi có `q`, SRS-CAT-12). Thứ tự phụ: `launched_at DESC`, rồi `variant_id` (US-03 #2) |

Giữa các nhóm là "và", trong một nhóm là "hoặc" (US-02 #2, #3).

Response:

```json
{
  "items": [ { "variantCode": "x1a2b3", "url": "/san-pham/…", "productName": "…", "colorName": "Đen",
               "imageUrl": "…", "imageAlt": "…", "price": 750000, "compareAtPrice": 1000000,
               "discountPercent": 25, "colorCount": 3 } ],
  "page": 1, "perPage": 24, "totalItems": 100, "totalPages": 5,
  "facets": {
    "size":   [ { "value": "M", "count": 40 } ],
    "color":  [ { "value": "BLACK", "label": "Đen", "count": 12 } ],
    "gender": [ { "value": "WOMEN", "count": 30 } ],
    "subcategory": [ { "value": "chay-bo", "label": "Chạy bộ", "count": 18 } ],
    "price":  { "min": 250000, "max": 3500000 }
  }
}
```

**Số đếm của mỗi lựa chọn** tính với mọi bộ lọc đang áp dụng **trừ** nhóm của chính nó (để chọn thêm size vẫn thấy số đúng). Lựa chọn có `count = 0` vẫn trả về để frontend hiển thị bị vô hiệu (US-02 #4). Thứ tự size ghép từ thứ tự size của các màu (xem dưới).

- **Lựa chọn của từng nhóm** lấy từ mọi dòng của danh mục, bỏ qua bộ lọc: `size` là mọi giá trị trong cột `sizes` (cả size hết hàng ở mọi màu, `count = 0`); `color` theo thứ tự 14 nhóm màu (SRS-CAT-03), `label` tiếng Việt; `gender` theo thứ tự `MEN`, `WOMEN`, `KIDS`, không có `label` (frontend dịch); `subcategory` là **mọi** danh mục con trực tiếp đang hiển thị theo thứ tự admin đặt, `value` là slug, `label` là tên; không có `category_path` thì `[]`.
- **Có `q`:** "mọi dòng" ở trên là mọi dòng khớp từ khoá (và danh mục, nếu có). Từ khoá thu hẹp phạm vi chứ không phải một nhóm lọc, nên số đếm của mọi nhóm đều tính trong phạm vi đó.
- **Đếm `gender`:** đếm theo giá trị thô rồi cộng `UNISEX` vào cả `MEN` và `WOMEN` (cùng luật với bộ lọc). Lựa chọn có mặt khi danh mục có hàng nó khớp.
- **`facets.price`:** `min`, `max` của các dòng khớp mọi bộ lọc trừ giá; không có dòng nào thì bỏ trường.
- **Thứ tự size:** `size_sort` chỉ là vị trí size trong danh sách của **từng màu** (bắt đầu từ 0 ở mỗi màu), không phải thứ tự chung. Lấy vị trí nhỏ nhất thì sai: màu Đen S, M, L, XL và màu Navy M, L, XL cho S và M cùng vị trí đầu. Cách làm: mỗi màu cho các cặp "đứng trước" (S trước M, M trước L…), ghép lại thành đồ thị và **sắp xếp tô-pô** (`SizeOrder` trong domain listing). Khi nhiều size cùng lấy được thì ưu tiên size vừa mới lấy được, rồi size xuất hiện trước (chuỗi size nhiều màu dùng nhất đứng trước), để nhóm size áo, quần, giày đi liền nhau. Dữ liệu mâu thuẫn tạo vòng thì phá vòng bằng size xuất hiện sớm nhất.
- **`items[].imageUrl`:** hiện mọi ảnh là ảnh mẫu khoá `sample/…`, Storefront phục vụ tĩnh, nên API ghép `/` + khoá. Đổi sang URL của `common.media` khi có (SRS-CAT-17).

**Kiểm dữ liệu vào** (sai → 400 `VALIDATION_FAILED`, kèm `errors[].field`):

| Tham số | Luật |
|---|---|
| `category_path`, `q` | Cần ít nhất một trong hai. `category_path` có mà sai định dạng, không có hoặc đang ẩn → 404 `NOT_FOUND`, như `categories/resolve`. `q`: xem SRS-CAT-12 |
| `size` | Tối đa 20 giá trị, mỗi giá trị 1 – 20 ký tự |
| `color`, `gender`, `sort` | Đúng tên hằng (`gender` không nhận `UNISEX`; `sort=RELEVANCE` cần `q`). Frontend tự bỏ giá trị lạ khi đọc URL của khách, nên giá trị lạ tới API là lỗi phía gọi |
| `price_min`, `price_max` | Số nguyên ≥ 0, `price_min ≤ price_max` |
| `subcategory` | Tối đa 20 giá trị, mỗi giá trị 1 – 100 ký tự. Slug **không phải** con trực tiếp đang hiển thị thì **bỏ qua** (không 400): URL cũ còn slug của danh mục đã đổi tên hay đã ẩn vẫn ra kết quả. Không có `category_path` thì bỏ qua cả nhóm |
| `page`, `per_page` | `page` 1 – 10.000; `per_page` 1 – 48, mặc định 24 (SRS 01 mục 2). `page` vượt `totalPages` → 200, `items` rỗng, vẫn có `totalItems` và `facets` |

Giới hạn số giá trị lặp để một URL bịa không dựng được câu SQL quá lớn.

**Thiết kế** (context `catalog.listing`): `ListingController` nhận `ListingRequest` (`@ModelAttribute`, `@BindParam` cho tên `snake_case`) → `ListingQueryUseCase.listings(ListingQuery)`. Service lấy `CategoryScope` qua `CategoryScopePort` (adapter gọi `CategoryQueryUseCase.findVisibleByPath`, SRS-CODE-37), dựng `ListingCriteria.of(scope, filter)` (giải slug, mở rộng `UNISEX`), đọc `ListingReadPort.findPage` và `countFacets`, ghép facet bằng `ListingFacetPolicy`. Adapter dựng SQL theo nhóm lọc đang bật; facet dùng CTE gắn cờ khớp từng nhóm cho mỗi dòng (`m_size`, `m_color`…) rồi `count(*) FILTER (WHERE <mọi cờ trừ cờ của nhóm>)`.

**SRS-CAT-12. Tìm kiếm** (US-04):

1. Bỏ khoảng trắng đầu cuối, cắt còn 100 ký tự (US-04 #5), rồi chuẩn hoá. Rỗng **sau khi chuẩn hoá** (chỉ khoảng trắng, hay chỉ dấu kết hợp như `\u0301`) → 400 `VALIDATION_FAILED` (frontend đã chặn, US-04 #4): nếu để lọt, từ khoá không còn từ nào và trả về cả catalog.
2. Bỏ dấu, chữ thường (`SearchText.normalize`), tách theo khoảng trắng, bỏ từ trùng, tối đa 8 từ (`SearchTerms` trong domain listing).
3. Một biến thể khớp khi `search_text` chứa **mọi** từ (`ILIKE '%từ%'`, dùng chỉ mục trigram). Ký tự `\`, `%`, `_` trong từ được thoát: khách gõ "50%" không biến `%` thành ký tự đại diện.
4. Có `q` mà không chọn `sort`: `RELEVANCE`, sắp theo độ giống (`similarity(search_text, :q)` giảm dần, `:q` là các từ ghép bằng khoảng trắng), rồi mới nhất, rồi `variant_id`.
5. Dùng chung bộ lọc, sắp xếp, chia trang với SRS-CAT-11 (US-04 #2). Từ khoá thu hẹp phạm vi, facet tính trong phạm vi đó (SRS-CAT-11).
6. Không có kết quả: Storefront gợi ý các danh mục cấp 1 lấy từ `categories/tree` (US-04 #3), không cần API riêng.

**SRS-CAT-13. Chi tiết biến thể** `GET /api/v1/variants/{code}`:

```json
{
  "variantCode": "x1a2b3", "canonicalPath": "/san-pham/ao-thun-chay-bo-den-x1a2b3",
  "status": "ACTIVE", "purchasable": true,
  "product": { "id": "…", "name": "Áo thun Chạy bộ", "description": "<p>…</p>",
               "material": "…", "care": "…", "gender": "UNISEX" },
  "colorName": "Đen", "colorHex": "#111111",
  "price": 750000, "compareAtPrice": 1000000, "discountPercent": 25,
  "images": [ { "url": "…", "alt": "…", "width": 1600, "height": 2000 } ],
  "colors": [ { "variantCode": "x1a2b3", "colorName": "Đen", "colorHex": "#111111", "path": "…", "current": true } ],
  "skus": [ { "skuId": "…", "size": "S" }, { "skuId": "…", "size": "M" } ],
  "sizeChart": { "name": "…", "columns": [ … ], "rows": [ … ] },
  "breadcrumb": [ { "name": "Nam", "path": "nam" } ],
  "anySizeInStock": true
}
```

- `colors` chỉ gồm biến thể hiển thị (US-07 #1, #3) cộng biến thể hiện tại.
- Mã không phân biệt hoa thường (SRS-CAT-06); `variantCode` và `canonicalPath` luôn chữ thường. Mã sai định dạng, không có, sản phẩm nháp, biến thể chưa có ảnh: cùng 404 `NOT_FOUND`, không lộ lý do (không lộ sản phẩm nháp).
- Danh mục chính đang ẩn (giả định, BRD chưa nói): trang vẫn mở theo SRS-CAT-02, `purchasable = false` vì biến thể không còn hiển thị, `breadcrumb` rỗng vì link sẽ dẫn vào trang danh mục 404.
- Luật "biến thể hiển thị" dùng chung một hàm với bảng đọc (`ListingPolicy.isVisible`), để màu hiện ở trang danh mục và màu trong ô chọn màu không lệch nhau.
- `skus` sắp theo `size_sort`. Tình trạng còn hàng **không** có ở đây; frontend gọi `GET /api/v1/stock` (03-inventory SRS-INV-05).
- `sizeChart` không có thì bỏ trường (US-09 #2).
- `status = DISCONTINUED` → `purchasable = false` (US-06 #3).
- `anySizeInStock` lấy từ `listing_variant.in_stock_sizes` (khác rỗng). Chỉ dùng cho dữ liệu có cấu trúc `Product` (US-47 #1); giao diện chọn size vẫn dùng `GET /api/v1/stock`. Khi áp trạng thái tồn kho mới (`ApplySkuStockStatusUseCase`), `listing` phát sự kiện mang tag `variant:<code>` để trang được làm mới (mục 8).

## 6. Use case cho module khác

| Use case (`catalog.product`) | Gọi bởi | Trả về |
|---|---|---|
| `SkuQueryUseCase.skus(Collection<UUID> skuIds)` → `Map<UUID, SkuView>` | cart, ordering, inventory, listing | `skuId`, `skuCode`, `size`, `variantId`, `variantCode`, `productName`, `colorName`, `imageUrl`, `productUrl`, `price`, `purchasable` (sản phẩm và biến thể cùng `ACTIVE`). SKU không có thì không có trong kết quả, không ném lỗi |
| `SkuQueryUseCase.allSkuIds()` → `List<UUID>` | inventory (dữ liệu mẫu dev) | Id mọi SKU, mọi trạng thái |

## 7. Quản trị

Quyền: `CATALOG_VIEW`, `CATALOG_MANAGE` (08-quan-tri). Mọi API sửa theo SRS-GEN-12 (`If-Match`) và phát sự kiện cho `audit`.

| API | Mô tả |
|---|---|
| `GET/POST /api/admin/v1/categories`, `GET/PUT/DELETE /api/admin/v1/categories/{id}` | CRUD danh mục |
| `PUT /api/admin/v1/categories/{id}/position` | `{ "parentId": "…", "sortOrder": 3 }`: đổi cha và thứ tự |
| `GET/POST /api/admin/v1/products`, `GET/PUT/DELETE /api/admin/v1/products/{id}` | CRUD mẫu |
| `PUT /api/admin/v1/products/{id}/status` | `{ "status": "ACTIVE" }` (SRS-CAT-16) |
| `POST /api/admin/v1/products/{id}/variants`, `PUT/DELETE …/variants/{variantId}` | Màu |
| `POST …/variants/{variantId}/skus`, `DELETE …/skus/{skuId}` | Size |
| `PUT …/variants/{variantId}/images` | Danh sách ảnh theo thứ tự: `[ { "uploadId" hoặc "imageId", "alt" } ]` (kéo thả, US-30 #3) |
| `POST /api/admin/v1/uploads/images` | Của `common.media` (SRS-GEN-25), xử lý theo SRS-CAT-17 |
| `GET/POST /api/admin/v1/size-charts`, `GET/PUT/DELETE /api/admin/v1/size-charts/{id}` | Bảng size (US-32) |

**SRS-CAT-14. Kiểm tra danh mục** (US-29):

| Điều kiện | Lỗi |
|---|---|
| Slug trùng với danh mục cùng cha | 409 `SLUG_TAKEN` (#2) |
| Cha mới là chính nó hoặc con cháu của nó | 409 `CATEGORY_CYCLE` (#5) |
| Độ sâu sau khi chuyển > 4 cấp | 400 `VALIDATION_FAILED` |
| Xoá khi còn danh mục con, hoặc còn sản phẩm (chính hoặc phụ) | 409 `CATEGORY_NOT_EMPTY`, gợi ý ẩn (#4, RULE-ADM-05) |

**SRS-CAT-15. Tạo và sửa sản phẩm** (US-30):

- Tạo mẫu kèm màu và size trong một request được: `{ product…, "variants": [ { color…, price, "sizes": ["S","M","L","XL"] } ] }`. Mỗi size sinh một SKU theo SRS-CAT-04 và phát `SkuCreated` (US-30 #1).
- `compare_at_price ≤ price` → 400 `VALIDATION_FAILED` trường `compareAtPrice` (#2).
- `description` được lọc bằng `HtmlSanitizer` dùng chung (SRS-GEN-26).
- Xoá SKU chỉ khi sản phẩm chưa từng `ACTIVE` (`ever_published = false`). Xoá mẫu cũng vậy (RULE-ADM-05). Đã từng bán thì chỉ được `DISCONTINUED`.
- Sửa giá chỉ ảnh hưởng đơn đặt sau đó, vì đơn lưu ảnh chụp (#4).

**SRS-CAT-16. Đổi trạng thái** (US-31):

| Chuyển | Điều kiện | Lỗi |
|---|---|---|
| `DRAFT → ACTIVE` | Có ít nhất 1 biến thể `ACTIVE`, mỗi biến thể `ACTIVE` có ít nhất 1 ảnh và 1 SKU | 409 `PRODUCT_MISSING_IMAGE` (#2) |
| `ACTIVE → DISCONTINUED`, `DISCONTINUED → ACTIVE` | Như trên với chiều về `ACTIVE` | |
| `ACTIVE → DRAFT` | Không cho nếu `ever_published` (link đã công khai) | 409 `INVALID_STATE_TRANSITION` |

Lần đầu `ACTIVE`: đặt `launched_at = now()`, `ever_published = true`.

**SRS-CAT-17. Xử lý ảnh tải lên** (do `common.media` hiện thực, SRS-GEN-25). `multipart/form-data`, một file, tối đa 10 MB. Chỉ nhận JPEG, PNG, WebP (kiểm tra theo nội dung file, không theo đuôi). Cạnh ngắn ≥ 800 px. Backend bỏ metadata EXIF, thu cạnh dài về tối đa 2400 px, lưu WebP chất lượng 85 vào lưu trữ S3 với khoá `products/<uuid>.webp`, trả `{ "uploadId", "url", "width", "height" }`. Gắn ảnh vào biến thể thì gọi `MediaStore.attach`; ảnh không được gắn trong 24 giờ thì bị xoá. Kích thước hiển thị theo màn hình do Next.js tối ưu (10-frontend). Ảnh của dữ liệu mẫu dev (FS-13b) không qua kho ảnh: khoá có tiền tố `sample/` (`sample/<tên>-1.webp`) là file tĩnh của storefront, phục vụ tại `/sample/…`; nơi ghép URL ảnh (FS-14, FS-18) phải xử lý tiền tố này.

**SRS-CAT-18. Bảng size.** `columns` 2 – 10 cột, `rows` 1 – 30 dòng, mỗi ô tối đa 30 ký tự. Xoá khi còn sản phẩm gắn → 409 `SIZE_CHART_IN_USE` (US-32 #2).

## 8. Sự kiện phát ra

| Sự kiện | Người nghe |
|---|---|
| `SkuCreated(skuId, skuCode)` | inventory (SRS-INV-03) |
| `CategoryChanged` (`catalog.category`), `ProductChanged` (`catalog.product`), kèm người thực hiện, trước và sau | audit (implements `AuditableEvent`); `common` làm mới cache Storefront (implements `CacheTagsChanged`); `listing` cập nhật bảng đọc cùng giao dịch (SRS-CAT-10) |
| `SizeChartChanged` (`catalog.product`) | audit (implements `AuditableEvent`); `common` làm mới cache (implements `CacheTagsChanged`) |
| `ListingRebuilt` (`catalog.listing`) | audit (implements `AuditableEvent`); `common` làm mới cache (implements `CacheTagsChanged`) |
| `ListingStockChanged(tags)` (`catalog.listing`) | `common` làm mới cache Storefront (implements `CacheTagsChanged`), tag `variant:<code>` |

Làm mới cache không có sự kiện riêng của catalog: sự kiện nào làm trang Storefront cũ thì `implements common.domain.event.CacheTagsChanged` và tự trả tag, khớp tag ở 10-frontend mục 2. Tag theo **id** hoặc **mã biến thể** (không đổi khi đổi tên), không theo path (đổi slug thì path cũ không còn ai làm mới):

| Sự kiện | Tag |
|---|---|
| `CategoryChanged` | `category-tree`, `category:<id>`, `listing`, `sitemap` |
| `ProductChanged` | `variant:<code>` của mọi biến thể, `listing`, `sitemap` |
| `SizeChartChanged` | `variant:<code>` của mọi biến thể thuộc các sản phẩm đang gắn bảng size đó |
| `ListingStockChanged` | `variant:<code>`. Không phát `listing`: trang danh sách tự hết hạn sau 60 giây, tránh làm mới hàng loạt mỗi lần tồn kho đổi |
| `ListingRebuilt` | `listing`, `sitemap` |

Listener trong `common` gọi Storefront (01 SRS-GEN-30). Lý do: ba context của catalog và module `content` đều cần việc này, mà domain của context này không được dùng sự kiện của context khác (SRS 12 luật 3).

Trong nội bộ catalog (SRS 12 SRS-CODE-36): `listing` nghe `CategoryChanged`, `ProductChanged` bằng `@EventListener` cùng giao dịch và đọc dữ liệu cần thiết qua use case `driving` của `category`, `product`. Truy vấn đã chốt ở FS-14: `ProductQueryUseCase.findAllForListing()` (mọi sản phẩm, mọi trạng thái; luật SRS-CAT-01 do `listing` áp vì cần cả danh mục) và `CategoryQueryUseCase.tree()` (cây đã bỏ danh mục ẩn). Cập nhật từng phần sẽ thêm truy vấn theo id; chiều gọi không đổi.

Use case catalog cho module khác gọi khi chuyển tiếp sự kiện (SRS-DEC-11):

| Use case | Ai gọi |
|---|---|
| `catalog.listing` `ApplySkuStockStatusUseCase` | Listener của inventory khi phát `StockStatusChanged` (SRS-CAT-10) |

## 9. Location: đơn vị hành chính

Module `location`, dữ liệu tham chiếu chỉ đọc (RULE-CHK-02, DEP-03).

```sql
CREATE SCHEMA location;
CREATE TABLE location.province (code varchar(10) PRIMARY KEY, name varchar(100) NOT NULL, sort_order integer NOT NULL);
CREATE TABLE location.ward (
  code          varchar(10) PRIMARY KEY,
  province_code varchar(10) NOT NULL REFERENCES location.province(code),
  name          varchar(100) NOT NULL,
  active        boolean NOT NULL DEFAULT true
);
CREATE TABLE location.dataset_version (version varchar(20) PRIMARY KEY, source varchar(300) NOT NULL, loaded_at timestamptz NOT NULL);
```

**SRS-LOC-01.** Dữ liệu nằm trong `backend/src/main/resources/seed/locations/<version>.json` kèm nguồn, `<version>` dạng `yyyy-MM-dd` (ngày dữ liệu có hiệu lực); thuộc tính `shop.location.dataset` trỏ tới file đang dùng. Đặt trong classpath chứ không ở `infra/seed` như bản trước: image backend build từ thư mục `backend/` nên không thấy `infra/`, còn classpath thì có sẵn trong jar, trong IT và CI (FS-20). File sinh bằng `scripts/convert-locations.py`. Khi khởi động (mọi profile), nếu phiên bản trong file mới hơn `dataset_version` thì nạp lại: thêm mã mới, sửa tên; mã không còn trong file thì đặt `active = false`, **không xoá** (sổ địa chỉ của khách có thể đang dùng). Đơn hàng không bị ảnh hưởng vì lưu tên tại lúc đặt. `resolve` chỉ nhận phường `active`; địa chỉ đã lưu trỏ tới phường không còn hoạt động thì checkout yêu cầu chọn lại. File sai (mã trùng, sai định dạng, tên rỗng) hoặc thiếu một tỉnh đang có trong database thì ứng dụng **không khởi động**: bảng `province` không có cột `active` nên không tắt được tỉnh, cần người xử lý. Nguồn dữ liệu: Quyết định 19/2025/QĐ-TTg (mã tỉnh 2 chữ số, mã xã 5 chữ số) cùng các nghị quyết sửa đổi, lấy qua bản chuyển sẵn có giấy phép MIT (SAD OPEN-4).

| API | Mô tả |
|---|---|
| `GET /api/v1/locations/provinces` | Danh sách tỉnh, thành phố. `Cache-Control: public, max-age=86400` |
| `GET /api/v1/locations/provinces/{code}/wards` | Phường, xã **đang hoạt động** của tỉnh đó (US-14 #2), sắp theo tên tiếng Việt (Collator), trùng tên thì theo mã. Tỉnh không có hoặc mã sai định dạng → 404. `Cache-Control: public, max-age=86400` như danh sách tỉnh |

Module khác dùng use case `DivisionQueryUseCase.resolve(provinceCode, wardCode)` của `location.division` → tên tỉnh, tên phường nếu phường thuộc tỉnh; ngược lại rỗng.
