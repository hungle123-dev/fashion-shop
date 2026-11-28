-- Cấu hình nghiệp vụ CFG- (08-quan-tri mục 3). Định nghĩa (kiểu, mặc định, khoảng hợp lệ) nằm ở enum SettingKey;
-- bảng chỉ giữ giá trị hiện tại. value là chuỗi để một cột chứa được mọi kiểu.
CREATE TABLE settings.setting (
  code        varchar(40)  PRIMARY KEY,
  value       varchar(40)  NOT NULL,
  updated_by  uuid,                                  -- null: giá trị mặc định do migration chèn
  updated_at  timestamptz  NOT NULL DEFAULT now(),
  version     integer      NOT NULL DEFAULT 0
);

-- Giá trị mặc định theo 01-quy-uoc-chung mục 9. Tiền tính bằng đồng. SettingPersistenceAdapterIT kiểm khớp SettingKey.
INSERT INTO settings.setting (code, value) VALUES
  ('CFG-INV-LOW-STOCK',           '3'),
  ('CFG-CART-MAX-QTY-PER-SKU',    '5'),
  ('CFG-CART-MAX-LINES',          '20'),
  ('CFG-CART-GUEST-TTL-DAYS',     '30'),
  ('CFG-SHIP-STANDARD-FEE',       '30000'),
  ('CFG-SHIP-FREE-THRESHOLD',     '1000000'),
  ('CFG-SHIP-ETA-MIN-DAYS',       '2'),
  ('CFG-SHIP-ETA-MAX-DAYS',       '5'),
  ('CFG-PAY-COD-MAX',             '5000000'),
  ('CFG-PAY-ONLINE-HOLD-MINUTES', '15');
