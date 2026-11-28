-- Biến thể (màu), ảnh, SKU (size) (02-catalog mục 2, SRS-CAT-03 – 05).
CREATE TABLE catalog.variant (
  id               uuid         PRIMARY KEY,
  product_id       uuid         NOT NULL REFERENCES catalog.product(id) ON DELETE CASCADE,
  code             varchar(6)   NOT NULL UNIQUE,      -- SRS-CAT-04, chữ thường + số, không đổi
  color_name       varchar(60)  NOT NULL,             -- "Đen / Trắng"
  color_family     varchar(10)  NOT NULL,             -- SRS-CAT-03
  color_hex        char(7)      NOT NULL,             -- "#111111", cho ô chọn màu
  price            bigint       NOT NULL CHECK (price > 0),
  compare_at_price bigint       CHECK (compare_at_price IS NULL OR compare_at_price > price),  -- RULE-CAT-04
  status           varchar(14)  NOT NULL CHECK (status IN ('ACTIVE','DISCONTINUED')),
  sort_order       integer      NOT NULL DEFAULT 0,
  UNIQUE (product_id, color_name)                     -- cũng là chỉ mục cho khoá ngoại product_id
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
CREATE INDEX variant_image_variant_idx ON catalog.variant_image (variant_id);

CREATE TABLE catalog.sku (
  id          uuid        PRIMARY KEY,
  variant_id  uuid        NOT NULL REFERENCES catalog.variant(id) ON DELETE CASCADE,
  code        varchar(40) NOT NULL UNIQUE,            -- RULE-CAT-08, không đổi
  size_label  varchar(20) NOT NULL,
  size_sort   integer     NOT NULL,
  created_at  timestamptz NOT NULL DEFAULT now(),
  UNIQUE (variant_id, size_label)                     -- cũng là chỉ mục cho khoá ngoại variant_id
);
