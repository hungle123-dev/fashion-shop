-- Khoá tác vụ hẹn giờ của ShedLock (SRS-GEN-19): mỗi tác vụ một dòng theo tên. Bản nào ghi được lock_until thì chạy,
-- bản khác thấy khoá còn hạn thì bỏ lượt đó. DDL PostgreSQL theo tài liệu ShedLock; dùng giờ của database
-- (usingDbTime) nên cột không cần múi giờ.
CREATE TABLE shedlock
(
    name       VARCHAR(64)  NOT NULL,
    lock_until TIMESTAMP    NOT NULL,
    locked_at  TIMESTAMP    NOT NULL,
    locked_by  VARCHAR(255) NOT NULL,
    PRIMARY KEY (name)
);
