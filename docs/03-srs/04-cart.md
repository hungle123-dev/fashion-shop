# 04. Cart: giỏ hàng

User story: US-10 – US-13, US-20 #3 · Quy tắc: RULE-INV-02, RULE-CART-01 – 06

Giỏ **không giữ hàng** (RULE-INV-02). Giỏ chỉ lưu SKU và số lượng; giá, tên, tình trạng luôn lấy mới khi đọc (RULE-CART-04).

## 1. Dữ liệu

```sql
CREATE SCHEMA cart;

CREATE TABLE cart.cart (
  id           uuid        PRIMARY KEY,
  customer_id  uuid        UNIQUE,                 -- giỏ tài khoản
  guest_token_hash char(64) UNIQUE,                -- SHA-256 của cookie cart_token, giỏ khách vãng lai
  updated_at   timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT one_owner CHECK ((customer_id IS NULL) <> (guest_token_hash IS NULL))
);

CREATE TABLE cart.cart_line (
  cart_id          uuid    NOT NULL REFERENCES cart.cart(id) ON DELETE CASCADE,
  sku_id           uuid    NOT NULL,
  quantity         integer NOT NULL CHECK (quantity > 0),
  last_seen_price  bigint  NOT NULL,                 -- giá khách thấy lần trước, để báo "Giá đã thay đổi"
  added_at         timestamptz NOT NULL DEFAULT now(),
  PRIMARY KEY (cart_id, sku_id)
);
```

## 2. Nhận diện giỏ

**SRS-CART-01.** Đã đăng nhập: giỏ theo `customerId` trong phiên. Chưa đăng nhập: giỏ theo cookie `cart_token`.

**SRS-CART-02.** `cart_token` là chuỗi ngẫu nhiên 32 byte (base64url), cookie `HttpOnly; Secure; SameSite=Lax; Path=/api/v1; Max-Age=CFG-CART-GUEST-TTL-DAYS`. Database chỉ lưu SHA-256 của nó. Cookie được tạo khi **thêm món lần đầu** (US-10 #5), không tạo khi chỉ xem giỏ.

> `Path=/api/v1` để cookie đi kèm API giỏ, API đặt hàng (biết giỏ nào cần trừ món, SRS-CART-09) và API đăng nhập (gộp giỏ, SRS-CART-07), nhưng không đi kèm request tải trang.

**SRS-CART-03.** Mỗi lần sửa giỏ: cập nhật `updated_at` và gia hạn cookie. JOB-05 xoá giỏ khách có `updated_at` cũ hơn `CFG-CART-GUEST-TTL-DAYS` (RULE-CART-03).

## 3. API

| API | Mô tả |
|---|---|
| `GET /api/v1/cart` | Xem giỏ đã làm giàu dữ liệu (SRS-CART-04). Không có giỏ → giỏ rỗng |
| `POST /api/v1/cart/lines` | Thêm: `{ "skuId": "…", "quantity": 1 }`. Đã có SKU thì cộng dồn |
| `PUT /api/v1/cart/lines/{skuId}` | Đặt số lượng: `{ "quantity": 3 }`. Dùng cả cho "hoàn tác xoá" |
| `DELETE /api/v1/cart/lines/{skuId}` | Xoá dòng |

Mọi API sửa giỏ trả về giỏ đầy đủ như `GET`.

**SRS-CART-04. Response giỏ.**

```json
{
  "lines": [
    {
      "skuId": "…", "skuCode": "AT01-DEN-M",
      "productName": "Áo thun Chạy bộ", "colorName": "Đen", "size": "M",
      "imageUrl": "…", "productUrl": "/san-pham/ao-thun-chay-bo-den-x1a2b3",
      "unitPrice": 450000, "previousPrice": 500000,
      "quantity": 3, "lineTotal": 1350000,
      "maxQuantity": 1,
      "issues": ["QTY_EXCEEDS_AVAILABLE"]
    }
  ],
  "itemCount": 3,
  "subtotal": 1350000,
  "checkoutBlocked": true
}
```

| Trường | Cách tính |
|---|---|
| `unitPrice` | Giá hiện tại của biến thể, qua `SkuQueryUseCase` của `catalog.product` |
| `previousPrice` | Chỉ có khi `last_seen_price ≠ unitPrice` (US-12 #1). Sau khi trả response, cập nhật `last_seen_price = unitPrice` để thông báo chỉ hiện một lần |
| `maxQuantity` | `min(CFG-CART-MAX-QTY-PER-SKU, available)` |
| `issues` | `OUT_OF_STOCK` (available = 0, US-12 #2), `QTY_EXCEEDS_AVAILABLE` (US-12 #3), `DISCONTINUED` (ngừng bán hoặc không còn hiển thị, US-12 #4, RULE-CART-05) |
| `checkoutBlocked` | `true` nếu có dòng nào có `issues` |
| `itemCount` | Tổng số lượng, dùng cho biểu tượng giỏ |

Dòng có SKU đã bị xoá hẳn khỏi catalog: bỏ khỏi giỏ khi đọc.

## 4. Thêm và sửa

**SRS-CART-05.** Kiểm tra khi thêm hoặc đặt số lượng, theo thứ tự, gặp lỗi đầu tiên thì dừng:

| # | Điều kiện | Lỗi |
|---|---|---|
| 1 | `quantity` là số nguyên 1 – 99 | 400 `VALIDATION_FAILED` |
| 2 | SKU tồn tại, biến thể **Đang bán** | 409 `PRODUCT_NOT_PURCHASABLE` |
| 3 | Thêm SKU mới mà giỏ đã có `CFG-CART-MAX-LINES` dòng | 409 `CART_LIMIT_LINES` (US-10 #4) |
| 4 | Số lượng sau cùng > `CFG-CART-MAX-QTY-PER-SKU` | 409 `CART_LIMIT_QTY`, `detail` ghi giới hạn (US-10 #2) |
| 5 | Số lượng sau cùng > `available` | 409 `CART_QTY_EXCEEDS_AVAILABLE`, kèm `available` (US-10 #3) |

Thêm thành công **không** đổi tồn kho (US-10 #1).

**SRS-CART-06.** Hai request sửa cùng giỏ cùng lúc: dùng `SELECT ... FOR UPDATE` trên dòng `cart` trong giao dịch sửa. Không cần `If-Match`.

## 5. Gộp giỏ khi đăng nhập (US-13, RULE-CART-06)

**SRS-CART-07.** `customer` gọi `MergeGuestCartUseCase` của `cart.cart` (lệnh `MergeGuestCartCommand(guestToken, customerId)`) ngay sau khi đăng nhập thành công, trong cùng request:

1. Không có giỏ khách → không làm gì.
2. Với mỗi dòng giỏ khách: cộng vào giỏ tài khoản; cắt số lượng ở `CFG-CART-MAX-QTY-PER-SKU` (US-13 #2). **Không** cắt theo khả dụng ở bước này (giỏ sẽ tự báo `issues`).
3. Nếu tổng số dòng vượt `CFG-CART-MAX-LINES`: giữ dòng của giỏ tài khoản trước, rồi dòng khách mới thêm gần nhất; bỏ phần thừa.
4. Xoá giỏ khách. Response đăng nhập xoá cookie `cart_token`.
5. Trả danh sách thông báo `{ skuId, kind: QTY_CAPPED | LINE_DROPPED }` để frontend hiển thị.

**SRS-CART-08.** Đăng xuất: không đụng giỏ tài khoản; trình duyệt không còn `cart_token` nên thấy giỏ rỗng (US-13 #3).

## 6. Xoá món đã đặt (US-20 #3)

**SRS-CART-09.** Nghe `OrderCreated(orderId, customerId?, guestCartTokenHash?, lines)`: tìm giỏ theo `customerId` hoặc `guestCartTokenHash`, trừ số lượng đã đặt của từng SKU; dòng về 0 thì xoá. Idempotent theo `eventId` (bảng `cart.processed_event(event_id PRIMARY KEY)`).

> Vì sao trừ số lượng chứ không xoá giỏ: khách có thể chỉ đặt một phần giỏ, hoặc đã thêm món mới ở tab khác.
