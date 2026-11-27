-- Path cũ của danh mục → danh mục hiện giữ nó (SRS-CAT-07, RULE-ADM-06). Lát C2 chỉ đọc; ghi ở lát quản trị (SRS-CAT-08).
CREATE TABLE catalog.category_redirect (
  old_path     varchar(500) PRIMARY KEY,
  category_id  uuid NOT NULL REFERENCES catalog.category(id) ON DELETE CASCADE,   -- xoá danh mục thì bỏ luôn chuyển hướng tới nó
  created_at   timestamptz NOT NULL DEFAULT now()
);

-- Khoá ngoại không tự có chỉ mục: cần khi xoá danh mục (CASCADE tìm theo category_id)
CREATE INDEX ON catalog.category_redirect (category_id);
