CREATE TABLE catalog.category_redirect (
  old_path     varchar(500) PRIMARY KEY,
  category_id  uuid NOT NULL REFERENCES catalog.category(id),
  created_at   timestamptz NOT NULL DEFAULT now()
);
