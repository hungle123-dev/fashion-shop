-- Cây danh mục (02-catalog mục 2). Lát C1 chỉ đọc bảng này; category_redirect thêm ở lát C2 (SRS-CAT-07).
CREATE TABLE catalog.category (
  id              uuid         PRIMARY KEY,
  parent_id       uuid         CONSTRAINT category_parent_fk REFERENCES catalog.category(id),
  name            varchar(80)  NOT NULL,
  slug            varchar(120) NOT NULL,
  path            varchar(500) NOT NULL UNIQUE,      -- 'nam/giay/chay-bo', tính lại khi đổi slug hoặc cha (SRS-CAT-08)
  depth           smallint     NOT NULL CHECK (depth BETWEEN 0 AND 3),   -- tối đa 4 cấp
  sort_order      integer      NOT NULL DEFAULT 0,
  visible         boolean      NOT NULL DEFAULT true,
  seo_title       varchar(70),
  seo_description varchar(160),
  version         integer      NOT NULL DEFAULT 0,
  created_at      timestamptz  NOT NULL DEFAULT now(),
  updated_at      timestamptz  NOT NULL DEFAULT now()
);

-- Anh em không trùng slug; NULLS NOT DISTINCT để các danh mục gốc (parent_id NULL) cũng không trùng (PostgreSQL 15+)
CREATE UNIQUE INDEX category_sibling_slug
  ON catalog.category (parent_id, slug) NULLS NOT DISTINCT;
