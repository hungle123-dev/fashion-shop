-- Trạng thái còn hàng mới nhất của từng SKU, nhận từ inventory (SRS-CAT-10). Là nguồn của
-- listing_variant.in_stock_sizes: áp sự kiện và dựng lại bảng đọc đều tính từ bảng này.
-- variant_id, size_label chép từ catalog.sku lúc nhận sự kiện (SKU không đổi biến thể, không đổi size, RULE-CAT-08),
-- để tính in_stock_sizes của một biến thể mà không phải nạp sản phẩm.
-- Không khoá ngoại tới catalog.sku: sản phẩm sửa thì SKU bị xoá rồi chèn lại (SRS-CODE-25), khoá ngoại sẽ chặn.
CREATE TABLE catalog.sku_stock_state (
  sku_id        uuid        PRIMARY KEY,
  variant_id    uuid        NOT NULL,
  size_label    varchar(20) NOT NULL,
  in_stock      boolean     NOT NULL,
  stock_version bigint      NOT NULL,                -- chỉ áp sự kiện có version lớn hơn (sự kiện có thể tới sai thứ tự)
  updated_at    timestamptz NOT NULL
);
CREATE INDEX sku_stock_state_variant_idx ON catalog.sku_stock_state (variant_id);
