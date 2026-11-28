-- Bảng size (02-catalog mục 2, US-32). Lát FS-13a chỉ cần bảng này cho khoá ngoại product.size_chart_id; aggregate
-- SizeChart và luật SRS-CAT-18 làm ở lát dùng tới nó.
CREATE TABLE catalog.size_chart (
  id          uuid         PRIMARY KEY,
  name        varchar(80)  NOT NULL,
  size_system varchar(40)  NOT NULL,                -- ví dụ "Quốc tế", "EU"
  columns     jsonb        NOT NULL,                -- ["Size","Ngực (cm)","Eo (cm)"]
  rows        jsonb        NOT NULL,                -- [["S","86-91","71-76"], ...]
  version     integer      NOT NULL DEFAULT 0,
  updated_at  timestamptz  NOT NULL DEFAULT now()
);
