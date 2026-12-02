-- Đơn vị hành chính 2 cấp: tỉnh → phường/xã (02-catalog mục 9, SRS-LOC-01). Dữ liệu tham chiếu chỉ đọc, do
-- DivisionDatasetJob nạp lúc khởi động từ file seed/locations/<version>.json, không có màn quản trị.
-- Mã theo Quyết định 19/2025/QĐ-TTg: tỉnh 2 chữ số, xã 5 chữ số; cột rộng 10 để chừa chỗ nếu quy ước mã đổi.
CREATE TABLE location.province (
  code       varchar(10)  PRIMARY KEY,
  name       varchar(100) NOT NULL,
  sort_order integer      NOT NULL                      -- thứ tự trong file nạp
);

-- Phường không còn trong file mới thì active = false, không xoá: sổ địa chỉ của khách có thể đang trỏ tới
CREATE TABLE location.ward (
  code          varchar(10)  PRIMARY KEY,
  province_code varchar(10)  NOT NULL REFERENCES location.province(code),
  name          varchar(100) NOT NULL,
  active        boolean      NOT NULL DEFAULT true
);
-- PostgreSQL không tự tạo chỉ mục cho khoá ngoại; API danh sách phường lọc theo tỉnh
CREATE INDEX ward_province_idx ON location.ward (province_code);

-- Mỗi lần nạp một dòng. version dạng yyyy-MM-dd nên so chuỗi cũng đúng thứ tự thời gian
CREATE TABLE location.dataset_version (
  version   varchar(20)  PRIMARY KEY,
  source    varchar(300) NOT NULL,
  loaded_at timestamptz  NOT NULL
);
