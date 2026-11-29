-- Hai cột cho API danh sách (SRS-CAT-09, 11; FS-15).
-- sizes: mọi size của màu theo thứ tự hiển thị. Facet size cần cả size hết hàng (hiện mờ, count 0) và thứ tự theo
--   size_sort nhỏ nhất; in_stock_sizes thiếu size hết hàng nên vị trí trong mảng bị lệch, không dùng để sắp được.
-- discount_percent: % giảm tính sẵn lúc dựng bảng bằng luật của product (SRS-CAT-05), listing không chép lại công thức.
-- DEFAULT chỉ để thêm cột vào bảng đã có dòng; bỏ ngay sau đó để mọi lệnh ghi phải điền đủ. Lệnh dựng lại điền giá trị
-- thật (SampleListingJob chạy mỗi lần khởi động dev).
ALTER TABLE catalog.listing_variant
  ADD COLUMN sizes            text[]   NOT NULL DEFAULT '{}',
  ADD COLUMN discount_percent smallint NOT NULL DEFAULT 0;

ALTER TABLE catalog.listing_variant
  ALTER COLUMN sizes DROP DEFAULT,
  ALTER COLUMN discount_percent DROP DEFAULT;
