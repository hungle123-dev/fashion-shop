-- Sản phẩm (mẫu) và danh mục phụ (02-catalog mục 2, RULE-CAT-01).
CREATE TABLE catalog.product (
  id                  uuid          PRIMARY KEY,
  name                varchar(150)  NOT NULL,
  slug                varchar(120)  NOT NULL,       -- sinh từ tên, dùng trong URL (SRS-CAT-06 nên không cần UNIQUE)
  description         text          NOT NULL DEFAULT '',   -- HTML đã lọc, tối đa 10.000 ký tự
  material            varchar(500)  NOT NULL DEFAULT '',
  care                varchar(500)  NOT NULL DEFAULT '',
  primary_category_id uuid          NOT NULL CONSTRAINT product_primary_category_fk REFERENCES catalog.category(id),
  gender              varchar(8)    NOT NULL CHECK (gender IN ('MEN','WOMEN','KIDS','UNISEX')),
  size_chart_id       uuid          REFERENCES catalog.size_chart(id),
  status              varchar(14)   NOT NULL CHECK (status IN ('DRAFT','ACTIVE','DISCONTINUED')),
  ever_published      boolean       NOT NULL DEFAULT false,
  launched_at         timestamptz,                  -- lần đầu ACTIVE, dùng sắp xếp "Mới nhất" (SRS-CAT-16)
  version             integer       NOT NULL DEFAULT 0,
  created_at          timestamptz   NOT NULL DEFAULT now(),
  updated_at          timestamptz   NOT NULL DEFAULT now()
);
-- Khoá ngoại không tự có chỉ mục: cần cho "xoá danh mục khi còn sản phẩm" (SRS-CAT-14) và xoá bảng size (SRS-CAT-18)
CREATE INDEX product_primary_category_idx ON catalog.product (primary_category_id);
CREATE INDEX product_size_chart_idx ON catalog.product (size_chart_id);

CREATE TABLE catalog.product_category (
  product_id  uuid NOT NULL REFERENCES catalog.product(id) ON DELETE CASCADE,
  category_id uuid NOT NULL CONSTRAINT product_category_category_fk REFERENCES catalog.category(id),
  PRIMARY KEY (product_id, category_id)
);
-- Khoá chính bắt đầu bằng product_id; tìm theo category_id cần chỉ mục riêng (SRS-CAT-14)
CREATE INDEX product_category_category_idx ON catalog.product_category (category_id);
