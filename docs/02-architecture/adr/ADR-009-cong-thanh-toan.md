# ADR-009: Port thanh toán, adapter VNPay sandbox và adapter giả lập

| Mục | Nội dung |
|---|---|
| Trạng thái | Đã chấp nhận (27/11/2026) |
| Ngày | 25/11/2026 |
| Liên quan | [SAD](../SAD.md) |

## Bối cảnh

Chỉ dùng môi trường thử (CON-02). Cần test tự động các ca khó (IPN trùng, muộn, sai chữ ký) mà sandbox thật khó tái hiện. Muốn đổi cổng mà không sửa lõi (QS-6).

## Quyết định

- Port `PaymentGatewayPort` trong `payment.payment` (`application.port.driven`): tạo yêu cầu thanh toán, kiểm tra thông báo, truy vấn trạng thái, hoàn tiền.
- Adapter `PaymentGatewayVnpayAdapter` (sandbox) cho demo; adapter `PaymentGatewayFakeAdapter` điều khiển được cho test và chạy cục bộ. Tên theo SRS 12 SRS-CODE-07 (cập nhật theo [ADR-015](ADR-015-cau-truc-module-theo-context.md)).
- Kết quả từ IPN và từ tác vụ đối soát đi qua cùng một use case.
- Thời hạn của URL thanh toán đặt bằng hạn giữ hàng của đơn, để giảm thanh toán đến muộn.
- COD không đi qua port này và không tạo `Payment`.
- Trang trình duyệt quay về chỉ hiển thị, không đổi trạng thái.

## Phương án đã cân nhắc

| Phương án | Lý do không chọn |
|---|---|
| Gọi thẳng SDK của cổng trong use case | Nhanh nhưng khó test và khó đổi cổng |
| Stripe test mode | Tài liệu tốt nhưng không phổ biến ở Việt Nam |

## Hệ quả

- Có thể thêm MoMo hay cổng khác chỉ bằng adapter mới.
- Thử VNPay thật ở máy cá nhân cần tunnel để nhận IPN.
