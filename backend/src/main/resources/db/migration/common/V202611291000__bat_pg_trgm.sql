-- pg_trgm cho tìm kiếm trên catalog.listing_variant.search_text (ADR-010, SRS-CAT-09).
-- Extension cài một lần cho cả database nên đặt ở nền common; ghi rõ schema để không phụ thuộc search_path.
CREATE EXTENSION IF NOT EXISTS pg_trgm WITH SCHEMA common;
