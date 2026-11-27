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

