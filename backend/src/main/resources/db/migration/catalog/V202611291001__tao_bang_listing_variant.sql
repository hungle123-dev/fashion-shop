-- Bảng đọc cho danh sách và tìm kiếm, mỗi biến thể hiển thị (SRS-CAT-01) một dòng (SRS-CAT-09, 10).
-- Không có khoá ngoại sang bảng gốc: bảng chỉ là bản sao do context listing tính lại và dựng lại toàn bộ.
CREATE TABLE catalog.listing_variant (
  variant_id       uuid         PRIMARY KEY,
  product_id       uuid         NOT NULL,
  variant_code     varchar(6)   NOT NULL,
  url_path         varchar(300) NOT NULL,
  product_name     varchar(150) NOT NULL,
  color_name       varchar(60)  NOT NULL,
  color_family     varchar(10)  NOT NULL,
  image_key        varchar(300) NOT NULL,
  image_alt        varchar(200) NOT NULL,
  price            bigint       NOT NULL,
  compare_at_price bigint,
  gender           varchar(8)   NOT NULL,
  category_ids     uuid[]       NOT NULL,   -- danh mục chính, phụ và mọi tổ tiên của chúng
  launched_at      timestamptz  NOT NULL,
  color_count      smallint     NOT NULL,   -- số màu hiển thị của mẫu, cho nhãn "3 màu"
  in_stock_sizes   text[]       NOT NULL,   -- size còn hàng (SRS-DEC-05)
  search_text      text         NOT NULL    -- tên + màu + tên danh mục, bỏ dấu, chữ thường
);
CREATE INDEX listing_variant_category_ids_idx ON catalog.listing_variant USING gin (category_ids);
CREATE INDEX listing_variant_in_stock_sizes_idx ON catalog.listing_variant USING gin (in_stock_sizes);
CREATE INDEX listing_variant_search_text_idx ON catalog.listing_variant USING gin (search_text common.gin_trgm_ops);
CREATE INDEX listing_variant_launched_idx ON catalog.listing_variant (launched_at DESC, variant_id);
CREATE INDEX listing_variant_price_idx ON catalog.listing_variant (price, launched_at DESC);
