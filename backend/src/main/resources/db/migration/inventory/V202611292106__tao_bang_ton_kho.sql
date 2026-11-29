-- Tồn kho theo SKU và lịch sử biến động (03-inventory mục 2, SRS-INV-02 – 07).
-- available = on_hand - reserved không lưu, luôn tính. Ràng buộc CHECK là lưới cuối: câu cập nhật có điều kiện
-- (ADR-004) đã chặn trước, nhưng lỗi code nào để lọt cũng không làm tồn âm.
CREATE TABLE inventory.stock_item (
  sku_id        uuid        PRIMARY KEY,
  sku_code      varchar(40) NOT NULL UNIQUE,           -- bản sao từ catalog, để tra cứu và CSV
  on_hand       integer     NOT NULL DEFAULT 0,
  reserved      integer     NOT NULL DEFAULT 0,
  stock_version bigint      NOT NULL DEFAULT 0,        -- tăng 1 mỗi lần đổi, gửi kèm StockStatusChanged
  updated_at    timestamptz NOT NULL DEFAULT now(),
  CONSTRAINT stock_non_negative CHECK (reserved >= 0 AND on_hand >= reserved)
);

CREATE TABLE inventory.stock_movement (
  id             uuid        PRIMARY KEY,
  sku_id         uuid        NOT NULL REFERENCES inventory.stock_item(sku_id),
  type           varchar(16) NOT NULL CHECK (type IN ('RECEIVE','ADJUST','RESERVE','RELEASE','SHIP','RETURN')),
  on_hand_delta  integer     NOT NULL,
  reserved_delta integer     NOT NULL,
  on_hand_after  integer     NOT NULL,
  reserved_after integer     NOT NULL,
  reason_code    varchar(24),                          -- bắt buộc với RECEIVE, ADJUST
  note           varchar(500),
  order_id       uuid,                                 -- với RESERVE, RELEASE, SHIP, RETURN
  order_number   varchar(13),
  actor_type     varchar(8)  NOT NULL,                 -- STAFF, CUSTOMER, SYSTEM
  actor_id       uuid,
  created_at     timestamptz NOT NULL DEFAULT now()
);
-- Lịch sử một SKU, mới nhất trước (SRS-INV-08); cũng là chỉ mục cho khoá ngoại sku_id
CREATE INDEX stock_movement_sku_created_idx ON inventory.stock_movement (sku_id, created_at DESC);
