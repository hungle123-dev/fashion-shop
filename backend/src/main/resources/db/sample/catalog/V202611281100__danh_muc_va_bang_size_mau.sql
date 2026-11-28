-- Dữ liệu mẫu cho dev (FS-13b). Thư mục db/sample chỉ được Flyway quét ở profile dev (application-dev.yml).
-- Danh mục và bảng size không phát sự kiện nào nên nạp thẳng bằng SQL; sản phẩm phải phát SkuCreated nên đi qua
-- use case (SampleProductJob).
--
-- ON CONFLICT DO NOTHING: DB đã có danh mục trùng path hoặc trùng slug cùng cha (nhập tay trước đây) thì giữ dòng cũ.
-- Vì vậy parent_id lấy theo path của cha, không theo id cố định, và SampleProductJob tìm danh mục theo path.

INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order)
VALUES ('019ac000-0000-7000-8000-0000000000c1', NULL, 'Nam', 'nam', 'nam', 0, 0)
ON CONFLICT DO NOTHING;

INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order)
VALUES ('019ac000-0000-7000-8000-0000000000c2', NULL, 'Nữ', 'nu', 'nu', 0, 1)
ON CONFLICT DO NOTHING;

INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order)
SELECT c.id, p.id, c.name, c.slug, p.path || '/' || c.slug, p.depth + 1, c.sort_order
FROM (VALUES
        ('019ac000-0000-7000-8000-0000000000c3'::uuid, 'nam', 'Áo thun',    'ao-thun',    0),
        ('019ac000-0000-7000-8000-0000000000c4'::uuid, 'nam', 'Quần short', 'quan-short', 1),
        ('019ac000-0000-7000-8000-0000000000c5'::uuid, 'nam', 'Giày',       'giay',       2),
        ('019ac000-0000-7000-8000-0000000000c6'::uuid, 'nu',  'Đầm',        'dam',        0),
        ('019ac000-0000-7000-8000-0000000000c7'::uuid, 'nu',  'Áo',         'ao',         1)
     ) AS c (id, parent_path, name, slug, sort_order)
JOIN catalog.category p ON p.path = c.parent_path
ON CONFLICT DO NOTHING;

INSERT INTO catalog.category (id, parent_id, name, slug, path, depth, sort_order)
SELECT '019ac000-0000-7000-8000-0000000000c8', p.id, 'Chạy bộ', 'chay-bo', p.path || '/chay-bo', p.depth + 1, 0
FROM catalog.category p
WHERE p.path = 'nam/giay'
ON CONFLICT DO NOTHING;

-- Bảng size (SRS-CAT-18: 2 – 10 cột, 1 – 30 dòng, ô tối đa 30 ký tự). Id cố định vì sample/catalog-products.json
-- trỏ tới chúng.
INSERT INTO catalog.size_chart (id, name, size_system, columns, rows)
VALUES
  ('019ac000-0000-7000-8000-0000000000a1', 'Áo nam', 'Quốc tế',
   '["Size", "Ngực (cm)", "Dài áo (cm)"]',
   '[["S", "86 - 91", "68"], ["M", "91 - 96", "70"], ["L", "96 - 101", "72"], ["XL", "101 - 106", "74"]]'),
  ('019ac000-0000-7000-8000-0000000000a2', 'Quần short nam', 'Số eo',
   '["Size", "Eo (cm)", "Mông (cm)"]',
   '[["29", "74", "94"], ["30", "76", "96"], ["31", "79", "99"], ["32", "81", "101"]]'),
  ('019ac000-0000-7000-8000-0000000000a3', 'Giày', 'EU',
   '["EU", "Chiều dài bàn chân (cm)"]',
   '[["39", "24.5"], ["40", "25"], ["41", "26"], ["42", "26.5"], ["43", "27.5"]]'),
  ('019ac000-0000-7000-8000-0000000000a4', 'Nữ', 'Quốc tế',
   '["Size", "Ngực (cm)", "Eo (cm)", "Mông (cm)"]',
   '[["S", "80 - 84", "62 - 66", "86 - 90"], ["M", "84 - 88", "66 - 70", "90 - 94"], ["L", "88 - 92", "70 - 74", "94 - 98"]]')
ON CONFLICT DO NOTHING;
