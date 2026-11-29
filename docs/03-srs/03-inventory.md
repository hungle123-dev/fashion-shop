# 03. Inventory: tồn kho và giữ hàng

User story: US-08, US-19, US-33, US-34 · Quy tắc: RULE-INV-01 – 07 · ADR: [ADR-004](../02-architecture/adr/ADR-004-giu-hang-bang-cap-nhat-co-dieu-kien.md)

## 1. Khái niệm

| Đại lượng | Định nghĩa |
|---|---|
| `on_hand` | Tồn kho thực, số món đang nằm trong kho |
| `reserved` | Số món đã giữ cho đơn chưa gửi |
| `available` | `on_hand − reserved`. Không lưu, luôn tính |

Ràng buộc luôn đúng: `reserved ≥ 0` và `on_hand ≥ reserved` (nên `available ≥ 0`).

## 2. Dữ liệu

```sql
CREATE SCHEMA inventory;

CREATE TABLE inventory.stock_item (
  sku_id      uuid        PRIMARY KEY,
  sku_code    varchar(40) NOT NULL UNIQUE,     -- bản sao từ catalog, để tra cứu và CSV
  on_hand     integer     NOT NULL DEFAULT 0,
  reserved    integer     NOT NULL DEFAULT 0,
  stock_version bigint    NOT NULL DEFAULT 0,      -- tăng 1 mỗi lần đổi, gửi kèm StockStatusChanged
  updated_at  timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT stock_non_negative CHECK (reserved >= 0 AND on_hand >= reserved)
);

CREATE TABLE inventory.stock_movement (
  id            uuid        PRIMARY KEY,
  sku_id        uuid        NOT NULL REFERENCES inventory.stock_item(sku_id),
  type          varchar(16) NOT NULL CHECK (type IN
                  ('RECEIVE','ADJUST','RESERVE','RELEASE','SHIP','RETURN')),
  on_hand_delta  integer    NOT NULL,
  reserved_delta integer    NOT NULL,
  on_hand_after  integer    NOT NULL,
  reserved_after integer    NOT NULL,
  reason_code   varchar(24),                     -- bắt buộc với RECEIVE, ADJUST
  note          varchar(500),
  order_id      uuid,                            -- với RESERVE, RELEASE, SHIP, RETURN
  order_number  varchar(13),
  actor_type    varchar(8)  NOT NULL,            -- STAFF, CUSTOMER, SYSTEM
  actor_id      uuid,
  created_at    timestamptz NOT NULL DEFAULT now()
);
CREATE INDEX ON inventory.stock_movement (sku_id, created_at DESC);
```

Loại biến động và tác dụng (khớp bảng 6.5 BRD):

| `type` | Khi nào | `on_hand` | `reserved` |
|---|---|:-:|:-:|
| `RECEIVE` | Admin nhập thêm hàng | + n | = |
| `ADJUST` | Admin kiểm kê, hỏng, mất (đặt giá trị tuyệt đối hoặc trừ) | ± n | = |
| `RESERVE` | Đặt hàng, hoặc khôi phục đơn do thanh toán muộn | = | + n |
| `RELEASE` | Huỷ đơn trước khi gửi | = | − n |
| `SHIP` | Đơn sang `SHIPPED` | − n | − n |
| `RETURN` | Đơn sang `RETURNED` | + n | = |

Lý do điều chỉnh (`reason_code`): `PURCHASE` (Nhập hàng), `STOCKTAKE` (Kiểm kê), `DAMAGED` (Hỏng), `LOST` (Mất), `OTHER` (Khác, bắt buộc `note`).

## 3. Use case cho module khác (`inventory.stock`)

Chỉ module khác gọi, không phải HTTP. Mỗi lệnh một use case trong `inventory.stock.application.port.driving` (SRS 12 mục 6).

| Use case | Gọi bởi | Hành vi |
|---|---|---|
| `ReserveStockUseCase` → `ReservationResult` | ordering | SRS-INV-01 |
| `ReleaseStockUseCase` | ordering | Trừ `reserved`, ghi `RELEASE` |
| `ShipStockUseCase` | ordering | Trừ `on_hand` và `reserved`, ghi `SHIP` |
| `ReceiveReturnUseCase` | ordering | Cộng `on_hand`, ghi `RETURN` |
| `StockQueryUseCase.statusOf(Collection<UUID>)` → `Map<UUID, StockStatus>` | cart, ordering | SRS-INV-05 |
| `StockQueryUseCase.availableOf(Collection<UUID>)` → `Map<UUID, Integer>` | cart | Số khả dụng chính xác |

Lệnh mang `orderId`, `orderNumber`, `actor` (`common.domain` `Actor`) và danh sách dòng `{skuId, quantity}` (dữ liệu thô, SRS 12 SRS-CODE-14): `stock_movement` cần đủ các cột này.

**SRS-INV-11.** `stock_item` **không** được lưu qua repository Spring Data JDBC. Lưu cả aggregate sẽ `UPDATE` mọi cột, kể cả `reserved` đã đọc trước đó, và ghi đè lần giữ hàng đang chạy song song, dẫn tới bán quá. Mọi thay đổi chỉ đi qua câu SQL có điều kiện ở mục này và SRS-INV-07 (ADR-004).

**Phải** được gọi bên trong giao dịch của người gọi (`Propagation.MANDATORY`, ngoại lệ có tên ở SRS 12 SRS-CODE-18). Bốn use case đổi tồn kho không tự kiểm tra trùng: `ordering` đảm bảo mỗi chuyển trạng thái đơn chỉ xảy ra một lần (05-ordering SRS-ORD-20).

**SRS-INV-01. Giữ hàng.**

1. Sắp các dòng theo `sku_id` tăng dần (chống deadlock).
2. Với từng dòng chạy:
   ```sql
   UPDATE inventory.stock_item
      SET reserved = reserved + :qty, stock_version = stock_version + 1, updated_at = now()
    WHERE sku_id = :sku AND on_hand - reserved >= :qty
   RETURNING on_hand, reserved;
   ```
3. Dòng nào không cập nhật được thì đọc `available` hiện tại và đưa vào danh sách thiếu, **vẫn chạy tiếp** các dòng sau.
4. Nếu danh sách thiếu rỗng: ghi một `RESERVE` cho mỗi dòng, trả `Success`. Nếu không: trả `Insufficient(list of {skuId, requested, available})`; **người gọi phải rollback** giao dịch.

**SRS-INV-02.** SKU không có dòng `stock_item` coi như `available = 0`.

## 4. Tạo dòng tồn kho cho SKU mới

**SRS-INV-03.** Nghe `SkuCreated(skuId, skuCode)` từ catalog: `INSERT ... ON CONFLICT DO NOTHING` với `on_hand = 0` (US-30 #1).

## 5. Tình trạng còn hàng

**SRS-INV-04.** Trạng thái hiển thị của SKU (RULE-INV-07):

| `StockStatus` | Điều kiện |
|---|---|
| `OUT_OF_STOCK` | `available ≤ 0` |
| `LOW_STOCK` | `0 < available ≤ CFG-INV-LOW-STOCK` |
| `IN_STOCK` | còn lại |

**SRS-INV-05.** API công khai, không cache (dùng cho trang sản phẩm, SAD 7.3):

`GET /api/v1/stock?sku_id=<uuid>&sku_id=<uuid>…` (tối đa 50)

```json
{ "items": [ { "skuId": "…", "status": "LOW_STOCK" }, { "skuId": "…", "status": "OUT_OF_STOCK" } ] }
```

Không trả số lượng chính xác ra API này. SKU không tồn tại bị bỏ qua: inventory không gọi catalog cho API này, nên "không tồn tại" nghĩa là chưa có dòng `stock_item`; frontend coi SKU vắng mặt là hết hàng (SRS-INV-02). Thiếu `sku_id`, quá 50 hay không phải UUID → 400 `VALIDATION_FAILED`; `sku_id` trùng được gộp, kết quả theo thứ tự gửi lên. Header `Cache-Control: no-store`.

> Trang sản phẩm có danh sách `skuId` từ catalog nên gọi thẳng API này. Catalog không gọi inventory (tránh vòng phụ thuộc, xem 02-catalog SRS-CAT-10).

**SRS-INV-06.** Mỗi khi một thao tác làm SKU đổi giữa `available > 0` và `available = 0`, phát `StockStatusChanged(skuId, inStock, stockVersion)`. Mọi câu cập nhật `stock_item` đều tăng `stock_version`. Catalog nhận (qua chuyển tiếp bên dưới) để cập nhật bảng đọc lọc size và làm mới cache trang (SRS-DEC-05). Chỉ phát khi qua ngưỡng 0, không phát cho mọi thay đổi. Catalog không được import kiểu của inventory (inventory vốn đã phụ thuộc `catalog`), nên inventory **tự chuyển tiếp**: listener ở `infrastructure.event` nghe chính `StockStatusChanged` rồi gọi `ApplySkuStockStatusUseCase` của `catalog.listing` (SRS-DEC-11, 02-catalog SRS-CAT-10).

## 6. Quản trị tồn kho

Quyền: `INVENTORY_VIEW` (xem), `INVENTORY_ADJUST` (sửa). Xem 08-quan-tri.

| API | Mô tả |
|---|---|
| `GET /api/admin/v1/stock?sku_code=&status=&page=` | Danh sách SKU: mã SKU, tên sản phẩm, màu, size, `onHand`, `reserved`, `available`, trạng thái. Lọc theo **tiền tố mã SKU** và trạng thái; tên sản phẩm của trang kết quả lấy từ `SkuQueryUseCase` của `catalog.product`. Inventory không lưu tên nên không lọc theo tên được: tìm theo tên thì làm ở màn sản phẩm, từ đó mở tồn kho từng SKU |
| `POST /api/admin/v1/stock/{skuId}/adjustments` | SRS-INV-07 |
| `GET /api/admin/v1/stock/{skuId}/movements?from=&to=&type=&cursor=` | Lịch sử (US-34) |
| `POST /api/admin/v1/stock/imports/preview` | SRS-INV-09, nhận file CSV |
| `POST /api/admin/v1/stock/imports/{previewId}/apply` | SRS-INV-09 |

**SRS-INV-10. Phát lại trạng thái.** `POST /api/admin/v1/stock/status-broadcast` (quyền `INVENTORY_ADJUST`): phát `StockStatusChanged` cho **mọi** SKU theo trạng thái hiện tại, theo lô 500. Dùng khi dựng lại bảng đọc của catalog.

**SRS-INV-07. Điều chỉnh** (US-33). Use case `AdjustStockUseCase` có từ FS-17 (dữ liệu mẫu dev nhập hàng qua nó); API quản trị và `StockAdjusted` thêm ở FS-49. Trước câu cập nhật, khoá dòng (`SELECT … FOR UPDATE`) để biết tồn ngay trước khi đổi, cần cho việc xét qua mốc 0 (SRS-INV-06). Request:

```json
{ "mode": "DELTA", "quantity": 5, "reasonCode": "PURCHASE", "note": "Lô 12/2026" }
```

| `mode` | Ý nghĩa | Câu lệnh |
|---|---|---|
| `DELTA` | Cộng hoặc trừ `quantity` (khác 0) | `SET on_hand = on_hand + :q WHERE sku_id = :s AND on_hand + :q >= reserved` |
| `SET` | Đặt `on_hand = quantity` (≥ 0) | `SET on_hand = :q WHERE sku_id = :s AND reserved <= :q` |

- `reasonCode` bắt buộc (US-33 #3); `PURCHASE` chỉ đi với `DELTA` dương và ghi loại `RECEIVE`, còn lại ghi `ADJUST`.
- SKU chưa có dòng `stock_item` (sự kiện `SkuCreated` xử lý bất đồng bộ, có thể chưa tới): chạy `INSERT … ON CONFLICT DO NOTHING` với `on_hand = 0` trước câu cập nhật, cùng giao dịch. SKU không tồn tại trong catalog (`SkuQueryUseCase` không trả) → 404 `NOT_FOUND`.
- Không cập nhật được dòng nào → 409 `STOCK_BELOW_RESERVED` (US-33 #2).
- Câu lệnh nguyên tử nên chạy đồng thời với giữ hàng vẫn đúng (US-33 #4).
- Phát `StockAdjusted` (cho `audit`) và `StockStatusChanged` nếu qua ngưỡng 0.

**SRS-INV-08. Lịch sử** (US-34): trả `createdAt`, `type`, `onHandDelta`, `reservedDelta`, `onHandAfter`, `reservedAfter`, `reasonCode`, `note`, `orderNumber` hoặc tên nhân viên. Mới nhất trước.

**SRS-INV-09. Nhập CSV** (US-33 #5, Should).

- File UTF-8, có dòng tiêu đề `sku_code,quantity,reason_code,note`, tối đa 5.000 dòng. Mỗi dòng là một điều chỉnh `DELTA`.
- `preview` kiểm tra từng dòng (SKU có tồn tại, số nguyên khác 0, lý do hợp lệ, kết quả không nhỏ hơn `reserved` tại thời điểm xem trước), lưu kết quả 30 phút trong Redis, trả `previewId`, danh sách dòng hợp lệ (tồn trước, tồn sau) và dòng lỗi (lý do).
- `apply` áp dụng các dòng hợp lệ, **mỗi dòng một giao dịch riêng** với câu lệnh có điều kiện ở SRS-INV-07; dòng nào lúc áp dụng không còn hợp lệ thì báo lỗi riêng dòng đó. Trả tổng kết số dòng thành công và lỗi.

## 7. Sự kiện phát ra

| Sự kiện | Người nghe |
|---|---|
| `StockStatusChanged(skuId, inStock, stockVersion)` | Chính inventory chuyển tiếp sang `ApplySkuStockStatusUseCase` của `catalog.listing` (SRS-INV-06, SRS-DEC-11) |
| `StockAdjusted` (implements `AuditableEvent`) | audit (SRS-INV-07) |
| `StockStatusBroadcastRequested` (implements `AuditableEvent`) | audit: nhân viên chạy lệnh phát lại trạng thái (SRS-INV-10) |
