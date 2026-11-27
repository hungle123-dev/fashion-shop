# ADR-006: Idempotency key cho tạo đơn, tạo thanh toán và xử lý IPN

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Mạng chập chờn khiến trình duyệt gửi lại; cổng thanh toán gửi IPN nhiều lần, sai thứ tự (RULE-CHK-08, RULE-PAY-06, US-19, US-51).

## Quyết định

- `POST /orders` và `POST /orders/{id}/payments` bắt buộc header `Idempotency-Key` (UUID do client sinh mỗi lần bấm).
- Mỗi module cần idempotency (`ordering`, `payment`) có bảng `idempotency_record (key, request_hash, status, response)` trong schema của mình: cùng key cùng nội dung → trả lại kết quả cũ; cùng key khác nội dung → 422.
- Bản ghi được **ghi đầu tiên** trong cùng giao dịch với tác dụng chính. Khoá chính chặn request trùng chạy song song; nếu chỉ đọc trước rồi mới làm, hai request đồng thời đều thấy "chưa có".
- Câu ghi là `INSERT … ON CONFLICT (key) DO NOTHING RETURNING key`. Không chèn được thì `SELECT` bản ghi đã có. Không dùng `INSERT` thường rồi bắt lỗi trùng khoá: trong PostgreSQL lỗi đó huỷ cả giao dịch, không đọc lại được kết quả cũ.
- IPN được chống trùng bằng `UNIQUE (provider, provider_txn_ref)` và máy trạng thái `Payment` chỉ cho chuyển trạng thái hợp lệ.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Chỉ chặn bấm hai lần trên giao diện | Không đủ: lỗi mạng sau khi máy chủ đã xử lý vẫn gây trùng |
| Lưu key trên Redis | Nhanh nhưng không cùng giao dịch với đơn, có khe hở |

## Hệ quả

- Client phải giữ cùng key khi thử lại.
- Bản ghi cũ được dọn sau 24 giờ.
