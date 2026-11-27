-- Schema common do Flyway tạo (default-schema), chứa bảng lịch sử Flyway (SRS-GEN-23, SRS 12 mục 2.4).

-- Bảng sự kiện của Spring Modulith 2.2 (SRS-GEN-16 – 18, ADR-005). Chép từ
-- spring-modulith-events-jdbc: schemas/v2/schema-postgresql.sql và schema-postgresql-archive.sql.
-- Tự tạo bằng Flyway (spring.modulith.events.jdbc.schema-initialization.enabled=false) để mọi bảng đều có lịch sử
-- migration; nâng Spring Modulith thì so lại hai file trên và thêm migration mới nếu khác.

-- Sự kiện chưa xử lý xong, mỗi listener giao dịch một dòng
CREATE TABLE event_publication
(
    id                     UUID                     NOT NULL,
    listener_id            TEXT                     NOT NULL,
    event_type             TEXT                     NOT NULL,
    serialized_event       TEXT                     NOT NULL,
    publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
    completion_date        TIMESTAMP WITH TIME ZONE,
    status                 TEXT,
    completion_attempts    INT,
    last_resubmission_date TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY (id)
);
CREATE INDEX event_publication_serialized_event_hash_idx ON event_publication USING hash (serialized_event);
CREATE INDEX event_publication_by_completion_date_idx ON event_publication (completion_date);

-- Sự kiện đã xử lý xong được chuyển sang đây (completion-mode: archive), JOB-08 dọn theo hạn giữ
CREATE TABLE event_publication_archive
(
    id                     UUID                     NOT NULL,
    listener_id            TEXT                     NOT NULL,
    event_type             TEXT                     NOT NULL,
    serialized_event       TEXT                     NOT NULL,
    publication_date       TIMESTAMP WITH TIME ZONE NOT NULL,
    completion_date        TIMESTAMP WITH TIME ZONE,
    status                 TEXT,
    completion_attempts    INT,
    last_resubmission_date TIMESTAMP WITH TIME ZONE,
    PRIMARY KEY (id)
);
CREATE INDEX event_publication_archive_serialized_event_hash_idx
    ON event_publication_archive USING hash (serialized_event);
CREATE INDEX event_publication_archive_by_completion_date_idx ON event_publication_archive (completion_date);
