-- SRS 08 mục 3. Giá trị mặc định theo SRS 01 mục 9.
CREATE SCHEMA settings;

CREATE TABLE settings.setting (
  code        varchar(40)  PRIMARY KEY,
  value       varchar(40)  NOT NULL,
  updated_by  uuid,
  updated_at  timestamptz  NOT NULL DEFAULT now(),
  version     integer      NOT NULL DEFAULT 0
);

INSERT INTO settings.setting (code, value) VALUES
  ('CFG-INV-LOW-STOCK', '3'),
  ('CFG-CART-MAX-QTY-PER-SKU', '5'),
  ('CFG-CART-MAX-LINES', '20'),
  ('CFG-CART-GUEST-TTL-DAYS', '30'),
  ('CFG-SHIP-STANDARD-FEE', '30000'),
  ('CFG-SHIP-FREE-THRESHOLD', '1000000'),
  ('CFG-SHIP-ETA-MIN-DAYS', '2'),
  ('CFG-SHIP-ETA-MAX-DAYS', '5'),
  ('CFG-PAY-COD-MAX', '5000000'),
  ('CFG-PAY-ONLINE-HOLD-MINUTES', '15');
