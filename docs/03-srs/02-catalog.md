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
CREATE SCHEMA catalog;

CREATE TABLE catalog.category (
  id              uuid         PRIMARY KEY,
  parent_id       uuid         REFERENCES catalog.category(id),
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
  category_id  uuid NOT NULL REFERENCES catalog.category(id),
  created_at   timestamptz NOT NULL DEFAULT now()
);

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
  primary_category_id uuid          NOT NULL REFERENCES catalog.category(id),
  gender              varchar(8)    NOT NULL CHECK (gender IN ('MEN','WOMEN','KIDS','UNISEX')),
  size_chart_id       uuid          REFERENCES catalog.size_chart(id),
  status              varchar(14)   NOT NULL CHECK (status IN ('DRAFT','ACTIVE','DISCONTINUED')),
  ever_published      boolean       NOT NULL DEFAULT false,
  launched_at         timestamptz,                  -- lần đầu ACTIVE, dùng sắp xếp "Mới nhất"
  version             integer       NOT NULL DEFAULT 0,
  created_at          timestamptz   NOT NULL DEFAULT now(),
  updated_at          timestamptz   NOT NULL DEFAULT now()
);

CREATE TABLE catalog.product_category (                -- danh mục phụ (RULE-CAT-01)
  product_id  uuid NOT NULL REFERENCES catalog.product(id) ON DELETE CASCADE,
  category_id uuid NOT NULL REFERENCES catalog.category(id),
  PRIMARY KEY (product_id, category_id)
);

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

**SRS-CAT-08.** Đổi slug hoặc cha của danh mục: tính lại `path` cho danh mục và **toàn bộ cây con**; với mỗi path cũ ghi một dòng `category_redirect` (RULE-ADM-06). Nếu path mới trùng một `old_path` đang có thì xoá dòng chuyển hướng đó.

## 4. Bảng đọc cho danh sách và tìm kiếm

**SRS-CAT-09.** Bảng `catalog.listing_variant`, mỗi biến thể hiển thị (SRS-CAT-01) một dòng (US-01 #4: một thẻ mỗi màu):

```sql
CREATE TABLE catalog.listing_variant (
  variant_id       uuid PRIMARY KEY,
  product_id       uuid NOT NULL,
  variant_code     varchar(6) NOT NULL,
  url_path         varchar(300) NOT NULL,
  product_name     varchar(150) NOT NULL,
  color_name       varchar(60) NOT NULL,
  color_family     varchar(10) NOT NULL,
  image_key        varchar(300) NOT NULL,
  image_alt        varchar(200) NOT NULL,
  price            bigint NOT NULL,
  compare_at_price bigint,
  gender           varchar(8) NOT NULL,
  category_ids     uuid[] NOT NULL,        -- danh mục chính, phụ và mọi tổ tiên của chúng
  launched_at      timestamptz NOT NULL,
  color_count      smallint NOT NULL,      -- số màu hiển thị của mẫu, cho nhãn "3 màu"
  in_stock_sizes   text[] NOT NULL,        -- size còn hàng (SRS-DEC-05)
  search_text      text NOT NULL           -- tên + màu + tên danh mục, bỏ dấu, chữ thường
);
CREATE INDEX ON catalog.listing_variant USING gin (category_ids);
CREATE INDEX ON catalog.listing_variant USING gin (in_stock_sizes);
CREATE INDEX ON catalog.listing_variant USING gin (search_text gin_trgm_ops);
CREATE INDEX ON catalog.listing_variant (launched_at DESC, variant_id);
CREATE INDEX ON catalog.listing_variant (price, launched_at DESC);
```

**SRS-CAT-10.** Cập nhật bảng đọc:

- Thay đổi trong catalog (sản phẩm, biến thể, ảnh, danh mục): tính lại các dòng liên quan **trong cùng giao dịch**.
- Nghe `StockStatusChanged(skuId, inStock, stockVersion)` từ inventory. Sự kiện chạy bất đồng bộ nên có thể đến **sai thứ tự** (còn → hết → còn trong vài giây). Catalog lưu trạng thái mới nhất trong `catalog.sku_stock_state (sku_id PRIMARY KEY, in_stock boolean, stock_version bigint)`, chỉ áp sự kiện có `stockVersion` lớn hơn bản đang lưu, rồi tính lại `in_stock_sizes` của biến thể từ bảng này.
- Lệnh quản trị `POST /api/admin/v1/catalog/listing-rebuild` dựng lại toàn bộ từ bảng catalog (quyền `CATALOG_MANAGE`), **giữ nguyên** `in_stock_sizes` đang có. Muốn đồng bộ lại cả tồn kho thì chạy thêm lệnh phát lại trạng thái bên inventory (03-inventory SRS-INV-10).

> Catalog **không** gọi `inventory.api`, vì inventory đã gọi `catalog.api` (lấy tên sản phẩm cho màn quản trị tồn kho). Gọi cả hai chiều sẽ tạo vòng phụ thuộc mà test kiến trúc chặn.
>
> Vì lý do đó, catalog cũng **không** import kiểu `StockStatusChanged` của inventory: phụ thuộc kiểu qua sự kiện cũng tính là vòng (SRS-DEC-11). Catalog khai interface `catalog.api.events.SkuStockStatusChanged` (`eventId`, `skuId`, `inStock`, `stockVersion`) và listener nhận interface này. `StockStatusChanged` của inventory `implements` nó (03-inventory SRS-INV-06).

Bỏ dấu: chuẩn hoá NFD, bỏ dấu kết hợp, `đ` → `d`, chữ thường. Cùng một hàm Java dùng cho `search_text` và từ khoá tìm kiếm.

## 5. API công khai

| API | Mô tả |
|---|---|
| `GET /api/v1/categories/tree` | Cây danh mục hiển thị: `id`, `name`, `path`, `children`, theo `sort_order` (US-01 #1) |
| `GET /api/v1/categories/resolve?path=nam/giay` | SRS-CAT-07. Trả danh mục, `breadcrumb`, danh mục con, SEO. Chuyển hướng → `{ "redirectTo": "/danh-muc/…" }` |
| `GET /api/v1/listings` | SRS-CAT-11 |
| `GET /api/v1/variants/{code}` | SRS-CAT-13 |
| `GET /api/v1/categories/featured` | Danh mục cấp 1, dùng cho gợi ý khi tìm không có kết quả (US-04 #3) |
| `GET /api/v1/sitemap-entries` | Danh mục hiển thị, biến thể mở được (SRS-CAT-02, trừ `DISCONTINUED`), kèm `updatedAt` |

**Hình dạng `categories/resolve`** (SRS-CAT-07):

```json
// 200, tìm thấy. breadcrumb tính từ gốc đến chính nó; children là danh mục con đang hiển thị, theo sort_order
{ "id": "…", "name": "Giày", "path": "nam/giay", "seoTitle": null, "seoDescription": null,
  "breadcrumb": [ { "name": "Nam", "path": "nam" }, { "name": "Giày", "path": "nam/giay" } ],
  "children":   [ { "id": "…", "name": "Chạy bộ", "path": "nam/giay/chay-bo" } ] }

// 200, path cũ trong category_redirect
{ "redirectTo": "/danh-muc/nam/giay" }
```

- Không thấy, hoặc danh mục (hay tổ tiên) đang ẩn → 404 `NOT_FOUND`.
- Danh mục đích của chuyển hướng đang ẩn → 404, không trả `redirectTo` (chuyển hướng tới trang 404 không có ích).
- Thiếu tham số `path` → 400 `VALIDATION_FAILED`.
- `seoTitle`, `seoDescription` trả nguyên giá trị đã lưu (có thể `null`); giá trị mặc định do frontend dựng (10-frontend SRS-FE-16).

**SRS-CAT-11. Danh sách** (US-01 – 05):

`GET /api/v1/listings?category_path=giay&q=&size=M&size=L&color=BLACK&price_min=500000&price_max=1000000&gender=WOMEN&subcategory=chay-bo&sort=NEWEST&page=1&per_page=24`

| Tham số | Ý nghĩa |
|---|---|
| `category_path` | Danh mục đang xem; gồm sản phẩm của nó và mọi danh mục con (US-01 #2) |
| `q` | Từ khoá (SRS-CAT-12). Cần ít nhất một trong `category_path`, `q` |
| `size` (lặp) | Biến thể có **ít nhất một** size đã chọn **còn hàng** (`in_stock_sizes && :sizes`, US-02 #1, #2) |
| `color` (lặp) | `color_family` thuộc tập đã chọn |
| `price_min`, `price_max` | `price` trong khoảng, tính cả hai đầu (US-02 #7) |
| `gender` (lặp) | `WOMEN` khớp `WOMEN` hoặc `UNISEX`; `MEN` khớp `MEN` hoặc `UNISEX`; `KIDS` chỉ khớp `KIDS` (US-02 #8) |
| `subcategory` (lặp) | slug danh mục con trực tiếp của `category_path` |
| `sort` | `NEWEST` (mặc định, US-03 #1), `PRICE_ASC`, `PRICE_DESC`. Thứ tự phụ: `launched_at DESC`, rồi `variant_id` (US-03 #2) |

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

**Số đếm của mỗi lựa chọn** tính với mọi bộ lọc đang áp dụng **trừ** nhóm của chính nó (để chọn thêm size vẫn thấy số đúng). Lựa chọn có `count = 0` vẫn trả về để frontend hiển thị bị vô hiệu (US-02 #4). Thứ tự size theo `size_sort` nhỏ nhất của size đó.

**SRS-CAT-12. Tìm kiếm** (US-04):

1. Bỏ khoảng trắng đầu cuối; rỗng → 400 (frontend đã chặn, US-04 #4). Cắt còn 100 ký tự (US-04 #5).
2. Bỏ dấu, chữ thường, tách theo khoảng trắng, tối đa 8 từ.
3. Một biến thể khớp khi `search_text` chứa **mọi** từ (`ILIKE '%từ%'`, dùng chỉ mục trigram).
4. Có `q` mà không chọn `sort`: sắp theo độ giống (`similarity(search_text, :q)` giảm dần), rồi mới nhất.
5. Dùng chung bộ lọc, sắp xếp, chia trang với SRS-CAT-11 (US-04 #2).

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
  "breadcrumb": [ { "name": "Nam", "path": "/danh-muc/nam" } ]
}
```

- `colors` chỉ gồm biến thể hiển thị (US-07 #1, #3) cộng biến thể hiện tại.
- `skus` sắp theo `size_sort`. Tình trạng còn hàng **không** có ở đây; frontend gọi `GET /api/v1/stock` (03-inventory SRS-INV-05).
- `sizeChart` không có thì bỏ trường (US-09 #2).
- `status = DISCONTINUED` → `purchasable = false` (US-06 #3).
- `anySizeInStock` lấy từ `listing_variant.in_stock_sizes` (khác rỗng). Chỉ dùng cho dữ liệu có cấu trúc `Product` (US-47 #1); giao diện chọn size vẫn dùng `GET /api/v1/stock`. Khi nhận `StockStatusChanged`, catalog phát `CatalogContentChanged` với tag `variant:<code>` để trang được làm mới.

## 6. catalog.api cho module khác

| Phương thức | Gọi bởi | Trả về |
|---|---|---|
| `Map<SkuId, SkuView> skus(Collection<SkuId>)` | cart, ordering, inventory (admin) | `skuCode`, `size`, `variantCode`, `productName`, `colorName`, `imageUrl`, `productUrl`, `price`, `purchasable` |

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
| `POST /api/admin/v1/uploads/images` | Của `platform.media` (SRS-GEN-25), xử lý theo SRS-CAT-17 |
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

**SRS-CAT-17. Xử lý ảnh tải lên** (do `platform.media` hiện thực, SRS-GEN-25). `multipart/form-data`, một file, tối đa 10 MB. Chỉ nhận JPEG, PNG, WebP (kiểm tra theo nội dung file, không theo đuôi). Cạnh ngắn ≥ 800 px. Backend bỏ metadata EXIF, thu cạnh dài về tối đa 2400 px, lưu WebP chất lượng 85 vào lưu trữ S3 với khoá `products/<uuid>.webp`, trả `{ "uploadId", "url", "width", "height" }`. Gắn ảnh vào biến thể thì gọi `MediaStore.attach`; ảnh không được gắn trong 24 giờ thì bị xoá. Kích thước hiển thị theo màn hình do Next.js tối ưu (10-frontend).

**SRS-CAT-18. Bảng size.** `columns` 2 – 10 cột, `rows` 1 – 30 dòng, mỗi ô tối đa 30 ký tự. Xoá khi còn sản phẩm gắn → 409 `SIZE_CHART_IN_USE` (US-32 #2).

## 8. Sự kiện phát ra

| Sự kiện | Người nghe |
|---|---|
| `SkuCreated(skuId, skuCode)` | inventory (SRS-INV-03) |
| `CatalogContentChanged(tags)` | chính catalog: gọi Storefront làm mới cache theo tag (10-frontend SRS-FE-05) |
| `CategoryChanged`, `ProductChanged`, `SizeChartChanged` (kèm người thực hiện, trước và sau) | audit |

Interface sự kiện catalog **nghe** (khai trong `catalog.api.events`, module khác implements, SRS-DEC-11):

| Interface | Do sự kiện nào implements |
|---|---|
| `SkuStockStatusChanged` | `inventory.api.events.StockStatusChanged` (SRS-CAT-10) |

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

**SRS-LOC-01.** Dữ liệu nằm trong `infra/seed/locations/<version>.json` kèm nguồn. Khi khởi động, nếu phiên bản trong file mới hơn `dataset_version` thì nạp lại: thêm mã mới, sửa tên; mã không còn trong file thì đặt `active = false`, **không xoá** (sổ địa chỉ của khách có thể đang dùng). Đơn hàng không bị ảnh hưởng vì lưu tên tại lúc đặt. `resolve` chỉ nhận phường `active`; địa chỉ đã lưu trỏ tới phường không còn hoạt động thì checkout yêu cầu chọn lại. Nguồn dữ liệu là OPEN-4 của SAD.

| API | Mô tả |
|---|---|
| `GET /api/v1/locations/provinces` | Danh sách tỉnh, thành phố. `Cache-Control: public, max-age=86400` |
| `GET /api/v1/locations/provinces/{code}/wards` | Phường, xã của tỉnh đó (US-14 #2) |

`location.api.resolve(provinceCode, wardCode)` → tên tỉnh, tên phường nếu phường thuộc tỉnh; ngược lại rỗng.
