# ADR-005: Transactional outbox bằng Spring Modulith, chưa dùng message broker

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Email và các phản ứng giữa module (thanh toán → đơn, đơn → hoàn tiền) không được mất và không được chạy khi giao dịch gốc rollback (NFR-REL-02, US-21).

## Quyết định

- Sự kiện domain được ghi vào bảng event publication của Spring Modulith **trong cùng giao dịch** với thay đổi.
- Người nghe (`@ApplicationModuleListener`) chạy bất đồng bộ sau commit. Spring Modulith **mặc định không tự gửi lại** sự kiện chưa xong, kể cả khi khởi động lại (`spring.modulith.events.republish-outstanding-events-on-restart` mặc định `false`, và không nên bật khi chạy nhiều bản backend). Cách gửi lại dùng mô hình trạng thái của Spring Modulith 2.x:
  - **Staleness monitor** (`spring.modulith.events.staleness.published`, `.processing`, `.resubmitted`) đánh dấu `FAILED` cho sự kiện kẹt quá thời hạn, kể cả sự kiện mất khỏi hàng đợi khi tắt máy.
  - Tác vụ hẹn giờ (ShedLock) gọi `FailedEventPublications.resubmit(ResubmissionOptions…withMinAge(…))` để chỉ gửi lại sự kiện **đã thất bại**. Không gửi lại mọi sự kiện "chưa xong" bằng `IncompleteEventPublications`, vì sẽ gửi trùng sự kiện đang chờ trong hàng đợi.
  - Dừng sau N lần: `spring.modulith.events.resubmission.abandon-after-attempts`.
  - Dọn sự kiện đã xong: `spring.modulith.events.completion-mode` (`UPDATE` / `DELETE` / `ARCHIVE`) cùng tác vụ dọn dẹp.
  - Chi tiết ở SRS 01 SRS-GEN-18.
- Người nghe phải idempotent (ví dụ `notification.sent_email UNIQUE (event_id, template)`).
- Chưa dùng Kafka hay RabbitMQ.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Gửi email trực tiếp trong use case | Mất email khi lỗi, hoặc gửi email cho đơn đã rollback |
| Kafka / RabbitMQ ngay từ đầu | Thêm thành phần vận hành, chưa cần khi chỉ có một ứng dụng |
| Debezium CDC | Mạnh nhưng nặng cho MVP |

## Hệ quả

- Không thêm hạ tầng. Có thể chuyển sang broker sau bằng cách cấu hình externalization của Spring Modulith.
- Giao hàng theo kiểu "ít nhất một lần", nên mọi người nghe phải chịu được trùng.
