# Discovery brief: Dự án e-commerce thời trang (học và portfolio)

| Mục | Nội dung |
|---|---|
| Giai đoạn | Discovery |
| Phiên bản | 1.1 |
| Trạng thái | **Hoàn tất (25/11/2026).** Q5, Q7 chuyển sang bước Architecture |
| Website tham chiếu | adidas.com.vn ([báo cáo khảo sát](01-khao-sat-adidas-vn.md)) |
| Cập nhật | 25/11/2026 |

### Lịch sử thay đổi

| Phiên bản | Thay đổi |
|---|---|
| 0.1 | Website bán hàng thật cho sản phẩm của chủ dự án |
| 0.2 | Bỏ câu hỏi về sản phẩm, chuyển sang nền tảng một shop có thể scale |
| 0.3 | Mục tiêu thật là học và làm portfolio. Không bán hàng thật |
| 1.0 | Học cả 11 năng lực theo chặng, không nhắm vị trí. Đóng Discovery |
| 1.1 | Sau rà soát: thêm S11, S12. Bỏ đoạn "chọn 4–5 điểm nhấn" đã lỗi thời. Đánh dấu mục 5, 6 đã chấp nhận. Bổ sung dòng Nội dung vào bảng phạm vi |

---

## 1. Discovery để làm gì?

Discovery trả lời câu hỏi **"Nên xây cái gì, cho ai, vì sao, và trong giới hạn nào?"** trước khi viết requirement chi tiết hay thiết kế hệ thống.

```text
Discovery  →  BA / Requirement  →  Solution Architecture  →  SRS cho dev  →  Build
(đang ở đây)   (BRD, user story)    (SAD, ADR)                (đặc tả chi tiết)
```

Với dự án portfolio, **chính bộ tài liệu theo quy trình này cũng là một phần giá trị cần thể hiện**.

### Điều kiện kết thúc Discovery

- [x] Mục đích dự án đã rõ: học, không nhắm vị trí cụ thể (Q1)
- [x] Năng lực cần học đã rõ: cả V1–V11, theo chặng (Q2, mục 3.3)
- [x] Mục tiêu scale và cách chứng minh: dùng đề xuất ở mục 5
- [x] Phạm vi MVP: chặng 1 + chặng 2, chi tiết ở mục 6
- [x] Ràng buộc nhân lực và thời gian đã rõ: một người, không hạn chót (Q3, Q4)
- [ ] Chi phí hạ tầng và demo công khai (Q5): chuyển sang bước Architecture
- [ ] Công nghệ đã quen và muốn học (Q7): chuyển sang bước Architecture

---

## 2. Tầm nhìn

> Xây một website thương mại điện tử thời trang, trải nghiệm lấy cảm hứng từ adidas.com.vn, **để học và để chứng minh năng lực thiết kế, xây dựng và vận hành một hệ thống có thể scale**. Mọi tuyên bố về hiệu năng và chất lượng đều phải có **bằng chứng** (số đo, test, tài liệu).

### Những gì đã chốt

| # | Thông tin | Trạng thái |
|---|---|---|
| K1 | **Dự án cá nhân để học và làm portfolio.** Không bán hàng thật | ✅ Thay cho "bán hàng thật" ở bản 0.1 |
| K2 | Mô hình một shop, một thương hiệu (D2C). Không multi-tenant, không sàn | ✅ |
| K3 | Tối ưu cho thời trang (màu, size), mô hình sản phẩm cho phép mở rộng ngành | ✅ |
| K4 | Trải nghiệm lấy cảm hứng từ adidas.com.vn | ✅ |
| K5 | "Scale" gồm chịu tải lớn, dễ thêm tính năng, nhiều đội có thể cùng phát triển | ✅ |
| K6 | Đề xuất kỹ thuật: Next.js (SEO) và backend Java theo DDD, Hexagonal, Clean Architecture | ⚠️ Xác nhận ở bước Architecture |

### Hệ quả của K1

| Trước (bán thật) | Bây giờ (học và portfolio) |
|---|---|
| Thanh toán, vận chuyển thật | Dùng **môi trường thử** của cổng thanh toán và hãng vận chuyển, hoặc giả lập |
| Thủ tục pháp lý, hoá đơn, thuế | Ngoài phạm vi. Chỉ làm trang chính sách mẫu và cookie consent để thể hiện sự chỉn chu |
| Tải thật từ khách hàng | Tải được **giả lập bằng load test**, kết quả được công bố |
| Nhiều đội thật | Thường là một người làm. "Nhiều đội" được thể hiện qua **ranh giới module được kiểm tra tự động** |
| Ưu tiên ra mắt nhanh | Ưu tiên **chiều sâu kỹ thuật** ở vài luồng quan trọng hơn là nhiều tính năng nông |
| Dữ liệu sản phẩm thật | Dữ liệu mẫu tự sinh. **Không dùng tên, logo, ảnh của adidas** (vấn đề bản quyền và thương hiệu) |

---

## 3. "Show value": chứng minh điều gì, cho ai?

### 3.1. Đối tượng xem

Dự kiến là nhà tuyển dụng và người phỏng vấn kỹ thuật. Họ thường chỉ dành vài phút cho một portfolio, nên cần:

- **README** cho thấy ngay giá trị: ảnh, sơ đồ kiến trúc, link demo, số liệu nổi bật.
- **Demo chạy được**, hoặc chạy bằng một lệnh `docker compose up`.
- **Bằng chứng** thay vì lời nói: báo cáo load test, độ phủ test, dashboard giám sát.

### 3.2. Năng lực muốn chứng minh (đề xuất)

| ID | Năng lực | Bằng chứng |
|---|---|---|
| V1 | Quy trình phần mềm bài bản | Bộ tài liệu Discovery → BRD → SAD/ADR → SRS, có truy vết yêu cầu đến code và test |
| V2 | Thiết kế domain (DDD) | Bounded context, aggregate, sự kiện domain trong module Đặt hàng và Tồn kho |
| V3 | Kiến trúc sạch, module rõ ràng | Hexagonal, test kiến trúc tự động (ArchUnit hoặc Spring Modulith) |
| V4 | Xử lý đồng thời đúng | Không bán quá tồn kho khi hàng nghìn người cùng mua món cuối, có test chứng minh |
| V5 | Độ tin cậy | Idempotency, outbox pattern, xử lý webhook thanh toán gửi lặp hoặc sai thứ tự |
| V6 | Hiệu năng và scale | Cache, CDN, chỉ mục tìm kiếm, load test có báo cáo trước và sau tối ưu |
| V7 | SEO và hiệu năng frontend | Next.js SSR/ISR, dữ liệu có cấu trúc, điểm Lighthouse và Core Web Vitals |
| V8 | Vận hành | Docker, CI/CD, log, metrics, tracing, dashboard |
| V9 | Bảo mật | Xác thực, phân quyền, giới hạn tần suất, kiểm tra input, quét bảo mật trong CI |
| V10 | Chất lượng | Unit test, integration test với database thật (Testcontainers), test E2E luồng mua hàng |
| V11 | Trải nghiệm và giao diện chất lượng | Design system, responsive, accessibility (WCAG 2.2 AA), trạng thái loading, lỗi, rỗng đầy đủ |

**Không thể làm tất cả thật sâu cùng lúc**, nên các năng lực được học theo chặng ở mục 3.3.

### 3.3. Lộ trình học: cả 11 năng lực, chia theo chặng

**Quyết định:** cả V1–V11 đều trong phạm vi và đều quan trọng ngang nhau. Dự án không nhắm tới một vị trí cụ thể.

Vì một người không thể làm sâu 11 thứ cùng lúc, các năng lực được **xếp theo chặng**. Chặng sau xây trên nền của chặng trước. Mỗi chặng kết thúc bằng bản chạy được, README cập nhật và bằng chứng.

| Chặng | Nội dung chính | Năng lực học sâu | Bằng chứng khi xong chặng |
|---|---|---|---|
| **0. Tài liệu** | Discovery → BRD → SAD/ADR → SRS | V1 | Bộ tài liệu có truy vết yêu cầu |
| **1. Nền móng và danh mục** | Khung dự án, Docker Compose, CI. Danh mục, trang sản phẩm, tìm và lọc cơ bản. Design system | V3, V7, V10, V11 | Chạy toàn bộ bằng một lệnh. Test kiến trúc trong CI. Lighthouse ≥ 90 |
| **2. Mua hàng** | Giỏ, đặt hàng, tồn kho, thanh toán thử, email, tài khoản, admin | V2, V4, V5, V9 | Test chống bán quá. Test idempotency và webhook. Test E2E luồng mua |
| **3. Scale và vận hành** | Cache, CDN, tìm kiếm full-text, log, metrics, tracing, triển khai cloud | V6, V8 | Báo cáo load test trước và sau tối ưu. Dashboard. Link demo |
| **4. Mở rộng** | Voucher, đánh giá, wishlist, đổi trả, flash sale có hàng đợi | Đào sâu thêm V2, V4, V6 | Thêm module mới không sửa lõi (S9) |

- **MVP** = chặng 1 + chặng 2: đã mua được hàng từ đầu đến cuối.
- Các mục ở cột "Giai đoạn 2" và "Để sau" của mục 6 được làm trong chặng 3 và 4. Phạm vi chi tiết của MVP nằm trong [BRD](../01-ba/BRD.md#3-phạm-vi).
- V10 (test) và V9 (bảo mật) không chỉ nằm ở một chặng: chặng nào cũng phải có test và kiểm tra bảo mật cho phần mới làm.

---

## 4. Ngoài phạm vi

| Nội dung | Lý do |
|---|---|
| Bán hàng thật, thanh toán thật | Dự án học (K1) |
| Pháp lý, thuế, hoá đơn điện tử thật | Dự án học (K1) |
| Nhiều shop, sàn nhiều người bán | Một shop (K2) |
| Marketing, nghiên cứu khách hàng | Không phục vụ mục tiêu học kỹ thuật |
| Dùng thương hiệu, ảnh, nội dung của adidas | Bản quyền và thương hiệu. Chỉ tham khảo trải nghiệm |

---

## 5. Mục tiêu scale và cách chứng minh

Các mức dưới đây là **mục tiêu thiết kế**, được chứng minh bằng load test trên môi trường có cấu hình công bố rõ. Một máy cá nhân hay một VPS nhỏ khó đạt mức cao nhất. Khi đó báo cáo ghi rõ đạt được bao nhiêu, nút thắt ở đâu và hệ thống sẽ scale thế nào.

| ID | Chỉ số | Mục tiêu | Cách chứng minh |
|---|---|---|---|
| S1 | Lượt đọc trang danh mục, sản phẩm | 1.000 request/giây | Load test bằng k6 hoặc Gatling, báo cáo trong repo |
| S2 | Đặt hàng đồng thời | 50 đơn/giây | Load test luồng checkout |
| S3 | Không bán quá tồn kho | 0 lần, kể cả khi 1.000 người cùng mua 10 sản phẩm cuối | Test đồng thời tự động |
| S4 | Số SKU | 100.000 | Script sinh dữ liệu mẫu |
| S5 | API đọc (p95) | ≤ 300 ms ở mức tải S1 | Báo cáo load test |
| S6 | Đặt hàng (p95) | ≤ 1 giây ở mức tải S2 | Báo cáo load test |
| S7 | Frontend trên điện thoại | Lighthouse ≥ 90, LCP ≤ 2,5 s, CLS ≤ 0,1 | Báo cáo Lighthouse |
| S8 | Đơn hàng không mất hay trùng | 0 đơn mất, 0 đơn trùng khi gửi lặp | Test idempotency và test sự cố |
| S9 | Thêm tính năng không sửa lõi | Thêm module mới (ví dụ Wishlist) không sửa module Đặt hàng | Lịch sử commit và test kiến trúc |
| S10 | Ranh giới module | Không có phụ thuộc trái quy tắc | Test kiến trúc chạy trong CI |
| S11 | Độ sẵn sàng của bản demo trên cloud | 99,9% mỗi tháng | Công cụ đo uptime, từ chặng 3 |
| S12 | Khôi phục sau sự cố | RPO ≤ 5 phút, RTO ≤ 1 giờ | Diễn tập khôi phục từ bản sao lưu, ghi lại thời gian, từ chặng 3 |

Trạng thái: **đã chấp nhận** khi đóng Discovery (xem nhật ký quyết định).

---

## 6. Phạm vi theo giai đoạn

Trạng thái: **đã chấp nhận** khi đóng Discovery. Phạm vi chi tiết của MVP được viết lại trong [BRD](../01-ba/BRD.md#3-phạm-vi).

Đánh dấu: ✅ nên có · ➖ chưa cần · ⭐ phần kỹ thuật đáng học sâu.

| Nhóm | Tính năng | MVP | Giai đoạn 2 | Để sau |
|---|---|:-:|:-:|:-:|
| **Danh mục** | Menu nhiều cấp, sản phẩm 3 tầng mẫu → màu → size | ✅ | | |
| | Bộ lọc, sắp xếp, URL chuẩn SEO, dữ liệu có cấu trúc ⭐ | ✅ | | |
| | Tìm kiếm full-text tiếng Việt có dấu và không dấu ⭐ | | ✅ | |
| **Trang sản phẩm** | Ảnh, chọn màu và size, bảng size, tình trạng còn hàng | ✅ | | |
| | Đánh giá sản phẩm | | ✅ | |
| | Sản phẩm liên quan | | ✅ | |
| **Mua hàng** | Giỏ hàng, mua không cần tài khoản | ✅ | | |
| | Đặt hàng có giữ tồn kho, chống bán quá ⭐ | ✅ | | |
| | COD | ✅ | | |
| | Thanh toán online qua môi trường thử, xử lý webhook ⭐ | ✅ | | |
| | Phí ship theo cấu hình | ✅ | | |
| | Kết nối hãng vận chuyển qua môi trường thử | | ✅ | |
| **Sau mua** | Email xác nhận qua outbox ⭐, tra cứu đơn | ✅ | | |
| | Huỷ đơn, hoàn kho, hoàn tiền cho đơn bị huỷ | ✅ | | |
| | Đổi size, trả hàng sau khi đã nhận | | ✅ | |
| **Tài khoản** | Đăng ký, đăng nhập, sổ địa chỉ, lịch sử đơn | ✅ | | |
| | Đăng nhập Google, wishlist | | ✅ | |
| **Khuyến mãi** | Giảm giá sản phẩm, mã voucher | | ✅ | |
| | Khuyến mãi nhiều tầng, hội viên, tích điểm | | | ✅ |
| | Flash sale có hàng đợi ⭐ | | | ✅ |
| **Quản trị** | Sản phẩm, tồn kho, đơn hàng, cấu hình quy tắc | ✅ | | |
| | Phân quyền theo vai trò, nhật ký thao tác | ✅ | | |
| | Báo cáo | | ✅ | |
| **Nội dung** | Banner, trang tĩnh do admin tự sửa | ✅ | | |
| | Cookie consent, đo lường | ✅ | | |
| **Kỹ thuật** | Docker Compose chạy toàn bộ bằng một lệnh ⭐ | ✅ | | |
| | CI: build, test, test kiến trúc, quét bảo mật ⭐ | ✅ | | |
| | Log, metrics, tracing, dashboard ⭐ | | ✅ | |
| | Load test có báo cáo ⭐ | | ✅ | |
| | Triển khai lên cloud với link demo công khai | | ✅ | |
| | Kubernetes | | | ✅ |

---

## 7. Câu hỏi còn lại

| ID | Câu hỏi | Ưu tiên | Trả lời |
|---|---|:-:|---|
| Q1 | Bạn nhắm tới vị trí nào? | P0 | ✅ **Không nhắm vị trí cụ thể**, mục tiêu là học (25/11/2026) |
| Q2 | Chọn năng lực làm điểm nhấn | P0 | ✅ **Cả V1–V11**, xếp theo chặng ở mục 3.3 (25/11/2026) |
| Q3 | Bạn làm một mình? Mỗi tuần dành khoảng bao nhiêu giờ? | P0 | ✅ **Làm một mình** (25/11/2026) |
| Q4 | Muốn có bản demo đầu tiên trong bao lâu? | P0 | ✅ **Không có hạn chót** (25/11/2026) |
| Q5 | Có cần link demo công khai không? Chi phí hạ tầng hằng tháng chấp nhận được khoảng bao nhiêu? | P1 | |
| Q6 | Các mục tiêu scale ở mục 5 có ổn không? | P1 | ✅ Chấp nhận như đề xuất (25/11/2026) |
| Q7 | Bạn đã quen những công nghệ nào trong stack (Java/Spring, Next.js, PostgreSQL, Docker...)? Phần nào muốn học mới? | P1 | |

---

## 8. Giả định đang dùng

| ID | Giả định | Liên quan |
|---|---|---|
| AS1 | ~~Một người phát triển~~ Đã xác nhận ở Q3 | Q3 |
| AS2 | Giao diện tiếng Việt, tiền VND | |
| AS3 | Repo công khai trên GitHub | Q5 |
| AS4 | Thanh toán qua môi trường thử của một cổng trong nước (ví dụ VNPay sandbox) hoặc Stripe test mode | |
| AS5 | Dữ liệu sản phẩm, ảnh là tự sinh hoặc có giấy phép dùng tự do | |

---

## 9. Rủi ro

| ID | Rủi ro | Ảnh hưởng | Hướng xử lý |
|---|---|---|---|
| R1 | Một người làm, không có hạn chót, nên dự án dễ kéo dài mãi hoặc bỏ dở | Portfolio không có gì để xem | Tự đặt mốc theo kết quả thay vì theo ngày: mỗi chặng kết thúc bằng bản chạy được, README cập nhật và một bằng chứng (test, báo cáo, ảnh demo) |
| R2 | Kiến trúc phức tạp hơn mức cần | Chậm, khó giải thích khi phỏng vấn | Mỗi quyết định có ADR giải thích lý do và đánh đổi |
| R3 | Ôm cả 11 năng lực cùng lúc nên chỗ nào cũng làm nông | Học không sâu, dự án giống các bản clone khác | Học theo chặng ở mục 3.3. Không bắt đầu chặng mới khi chặng hiện tại chưa có bằng chứng |
| R4 | Tuyên bố hiệu năng không có số đo | Mất uy tín khi bị hỏi | Mọi con số phải có báo cáo tái hiện được |
| R5 | Dùng tài sản của adidas | Vi phạm bản quyền, thương hiệu | Tên shop, logo, ảnh tự làm hoặc có giấy phép |
| R6 | Chi phí cloud vượt dự tính | Phải tắt demo | Chạy local bằng Docker, demo cloud nhỏ, đặt cảnh báo chi phí |

---

## 10. Nhật ký quyết định

| Ngày | Quyết định | Người quyết định |
|---|---|---|
| 25/11/2026 | Lấy adidas.com.vn làm website tham chiếu về trải nghiệm | Chủ dự án |
| 25/11/2026 | Mô hình một shop, một thương hiệu. Không làm multi-tenant hay sàn | Chủ dự án |
| 25/11/2026 | "Scale" gồm chịu tải lớn, dễ thêm tính năng, nhiều đội cùng phát triển | Chủ dự án |
| 25/11/2026 | Tối ưu cho thời trang trước, mô hình sản phẩm cho phép mở rộng ngành | Chủ dự án |
| 25/11/2026 | **Dự án cá nhân để học và làm portfolio, không bán hàng thật.** Thay thế quyết định "bán hàng thật" trước đó | Chủ dự án |
| 25/11/2026 | Làm một mình, không có hạn chót | Chủ dự án |
| 25/11/2026 | Không nhắm vị trí cụ thể. Cả 11 năng lực V1–V11 đều trong phạm vi, học theo chặng | Chủ dự án |
| 25/11/2026 | Chấp nhận mục tiêu scale (mục 5) và phạm vi theo giai đoạn (mục 6) như đề xuất, có thể chỉnh ở bước BA | Chủ dự án |
| 25/11/2026 | **Đóng Discovery**, chuyển sang bước BA | Chủ dự án |
