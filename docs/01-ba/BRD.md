# BRD: Website thương mại điện tử thời trang (MVP)

| Mục | Nội dung |
|---|---|
| Tài liệu | Business Requirements Document (BRD) |
| Phiên bản | 0.4: rà soát kỹ thuật, xem [lịch sử](#lịch-sử-thay-đổi) |
| Trạng thái | Đã duyệt |
| Phạm vi | MVP = chặng 1 + chặng 2 trong [Discovery brief](../00-discovery/02-discovery-brief.md#33-lộ-trình-học-cả-11-năng-lực-chia-theo-chặng) |
| Tài liệu đi kèm | [User story và tiêu chí chấp nhận](user-stories.md) |
| Cập nhật | 25/11/2026 |

### Lịch sử thay đổi

| Phiên bản | Thay đổi |
|---|---|
| 0.1 | Bản đầu |
| 0.2 | Thêm RULE-PAY-10 (thanh toán trùng). Hoàn tiền cho đơn hàng hoàn về. Thêm dòng tồn kho khi khôi phục đơn. Sửa mã S của NFR-AVL-01, NFR-DR-01. Bỏ quyền "xem khách hàng" không có story. Bỏ ngày sinh khách hàng. Thêm email mời quản trị |
| 0.4 | RULE-ADM-06: "chuyển hướng 301" đổi thành "chuyển hướng vĩnh viễn (301 hoặc 308)", vì Next.js trả 308 cho chuyển hướng vĩnh viễn ([SRS-DEC-10](../03-srs/README.md)) |
| 0.3 | Cập nhật theo SRS đã duyệt ([SRS-DEC, SRS-ADD](../03-srs/README.md)): thêm RULE-CHK-10 thời gian giao dự kiến, RULE-CAT-09 nhóm màu, chuyển `FAILED → SUCCEEDED`, 3 email mới (đã có tài khoản, hoàn tiền thanh toán muộn, hoàn tiền thanh toán trùng). Duyệt DEC-01..09 |

---

## Mục lục

1. [Mục đích và cách đọc](#1-mục-đích-và-cách-đọc)
2. [Bối cảnh và mục tiêu](#2-bối-cảnh-và-mục-tiêu)
3. [Phạm vi](#3-phạm-vi)
4. [Bên liên quan và tác nhân](#4-bên-liên-quan-và-tác-nhân)
5. [Thuật ngữ](#5-thuật-ngữ)
6. [Quy trình nghiệp vụ](#6-quy-trình-nghiệp-vụ)
7. [Yêu cầu nghiệp vụ](#7-yêu-cầu-nghiệp-vụ)
8. [Quy tắc nghiệp vụ](#8-quy-tắc-nghiệp-vụ)
9. [Thông tin cần quản lý](#9-thông-tin-cần-quản-lý)
10. [Yêu cầu phi chức năng](#10-yêu-cầu-phi-chức-năng)
11. [Giả định, ràng buộc, phụ thuộc](#11-giả-định-ràng-buộc-phụ-thuộc)
12. [Quyết định BA đã duyệt](#12-quyết-định-ba-đã-duyệt)
13. [Truy vết](#13-truy-vết)

---

## 1. Mục đích và cách đọc

BRD mô tả **hệ thống phải làm được gì về mặt nghiệp vụ**, không mô tả cách làm về kỹ thuật. Phần kỹ thuật thuộc về SAD (kiến trúc) và SRS (đặc tả cho dev).

| Người đọc | Nên đọc |
|---|---|
| Chủ dự án | Mục 2, 3, 6, 8, 12 |
| Solution Architect | Toàn bộ, đặc biệt mục 6, 8, 9, 10 |
| Dev, QA | Mục 5, 8 và [user story](user-stories.md) |

### Quy ước mã

| Tiền tố | Ý nghĩa | Ví dụ |
|---|---|---|
| `BR-` | Yêu cầu nghiệp vụ | `BR-CHK-01` |
| `RULE-` | Quy tắc nghiệp vụ | `RULE-INV-02` |
| `US-` | User story | `US-18` |
| `NFR-` | Yêu cầu phi chức năng | `NFR-PERF-01` |
| `CFG-` | Giá trị cấu hình admin chỉnh được | `CFG-SHIP-FREE-THRESHOLD` |

### Mức ưu tiên (MoSCoW)

- **Must:** thiếu thì MVP không dùng được.
- **Should:** quan trọng, nhưng có thể dời sang ngay sau MVP.
- **Could:** có thì tốt.
- **Won't (lần này):** không làm trong MVP, đã ghi nhận cho sau.

---

## 2. Bối cảnh và mục tiêu

### 2.1. Bối cảnh

Đây là dự án cá nhân để học. Để yêu cầu có ý nghĩa, tài liệu giả định có một **thương hiệu thời trang hư cấu** bán trực tiếp cho người tiêu dùng tại Việt Nam qua website riêng, với trải nghiệm lấy cảm hứng từ adidas.com.vn.

Trong tài liệu, thương hiệu này được gọi là **"Shop"**. Tên, logo và nội dung sẽ được chọn sau, không dùng tài sản của adidas.

### 2.2. Mục tiêu nghiệp vụ (giả định)

| ID | Mục tiêu | Đo bằng |
|---|---|---|
| BO-1 | Khách tìm được sản phẩm phù hợp nhanh | Từ trang chủ đến trang sản phẩm trong ≤ 3 lần bấm. Tỷ lệ tìm kiếm không có kết quả |
| BO-2 | Khách mua hàng dễ, không cần tài khoản | Tỷ lệ hoàn tất checkout. Thời gian từ giỏ hàng đến đặt xong |
| BO-3 | Không bán hàng không có trong kho | 0 đơn bị huỷ vì hết hàng sau khi đã đặt thành công |
| BO-4 | Đội vận hành xử lý đơn mà không cần dev | Mọi thao tác trên đơn, sản phẩm, tồn kho, nội dung, quy tắc đều làm được trên trang quản trị |
| BO-5 | Khách tìm thấy Shop qua công cụ tìm kiếm | Trang danh mục và sản phẩm được lập chỉ mục, có dữ liệu có cấu trúc hợp lệ |

### 2.3. Mục tiêu học tập liên quan

BRD này phục vụ các năng lực V1–V11 trong Discovery brief. Bảng truy vết ở [mục 13](#13-truy-vết).

---

## 3. Phạm vi

### 3.1. Trong phạm vi MVP

| Nhóm | Nội dung |
|---|---|
| Danh mục | Menu nhiều cấp, trang danh mục, bộ lọc, sắp xếp, tìm kiếm cơ bản |
| Sản phẩm | Mẫu → màu → size, ảnh, bảng size, tình trạng còn hàng |
| Giỏ hàng | Thêm, sửa, xoá, lưu giỏ, gộp giỏ khi đăng nhập |
| Checkout | Mua không cần tài khoản, địa chỉ Việt Nam, phí ship theo cấu hình, COD, thanh toán online qua môi trường thử |
| Đơn hàng | Giữ tồn kho khi đặt, trạng thái đơn, email thông báo, tra cứu đơn, khách tự huỷ |
| Tài khoản | Đăng ký, xác thực email, đăng nhập, quên mật khẩu, sổ địa chỉ, lịch sử đơn |
| Quản trị | Danh mục, sản phẩm, tồn kho, đơn hàng, hoàn tiền, banner, trang tĩnh, cấu hình, người dùng quản trị, nhật ký thao tác |
| SEO, tuân thủ | URL thân thiện, metadata, sitemap, dữ liệu có cấu trúc, cookie consent, analytics |

### 3.2. Ngoài phạm vi MVP

| Nội dung | Dời sang |
|---|---|
| Mã giảm giá, voucher, khuyến mãi nhiều tầng | Sau MVP |
| Đánh giá sản phẩm, wishlist, sản phẩm liên quan | Sau MVP |
| Đổi size, trả hàng sau khi đã nhận hàng | Sau MVP |
| Kết nối API hãng vận chuyển (tạo vận đơn, theo dõi tự động) | Sau MVP |
| Tìm kiếm nâng cao (full-text, gợi ý khi gõ, sửa lỗi chính tả) | Sau MVP |
| Đăng nhập Google, passkey | Sau MVP |
| Hội viên, tích điểm, flash sale có hàng đợi | Sau MVP |
| Báo cáo doanh thu | Sau MVP |
| Hoá đơn điện tử, thuế | Không làm (dự án học) |
| Đa ngôn ngữ, đa tiền tệ, app di động, cửa hàng offline, bán trên sàn | Không làm trong lộ trình hiện tại |

---

## 4. Bên liên quan và tác nhân

### 4.1. Bên liên quan

| Bên | Vai trò trong dự án |
|---|---|
| Chủ dự án | Duyệt yêu cầu, ưu tiên, nghiệm thu. Đồng thời là người phát triển duy nhất |
| Người xem portfolio | Đánh giá kết quả qua demo, mã nguồn, tài liệu |

### 4.2. Tác nhân của hệ thống

| Tác nhân | Mô tả |
|---|---|
| **Khách vãng lai** | Người dùng chưa đăng nhập. Xem, thêm vào giỏ, đặt hàng, tra cứu đơn |
| **Khách hàng** | Người dùng đã đăng nhập. Có thêm sổ địa chỉ, lịch sử đơn |
| **Quản trị viên** (Admin) | Toàn quyền, gồm quản lý tài khoản quản trị và cấu hình |
| **Quản lý sản phẩm** (Catalog Manager) | Danh mục, sản phẩm, tồn kho, banner, trang tĩnh |
| **Nhân viên xử lý đơn** (Order Operator) | Xem và xử lý đơn hàng, hoàn tiền |
| **Cổng thanh toán** (hệ thống ngoài) | Nhận thanh toán online, báo kết quả, hoàn tiền. Dùng môi trường thử |
| **Dịch vụ email** (hệ thống ngoài) | Gửi email giao dịch |
| **Bộ hẹn giờ** (hệ thống) | Chạy các việc theo thời gian, ví dụ huỷ đơn quá hạn thanh toán |

---

## 5. Thuật ngữ

Các thuật ngữ này được dùng **thống nhất** trong mọi tài liệu và trong code (ubiquitous language).

| Thuật ngữ | Tiếng Anh (dùng trong code) | Định nghĩa |
|---|---|---|
| Danh mục | Category | Nhóm sản phẩm theo cây, ví dụ Nam → Giày → Chạy bộ |
| Mẫu sản phẩm | Product | Một thiết kế, ví dụ "Giày chạy bộ Aero". Chứa mô tả, chất liệu, danh mục |
| Biến thể màu | Variant | Một màu của mẫu. Có ảnh, giá, mã và trang riêng |
| SKU | SKU | Một size của một biến thể màu. Là đơn vị nhỏ nhất để bán và tính tồn kho |
| Bảng size | Size chart | Bảng quy đổi kích thước cho một nhóm sản phẩm |
| Giá bán | Price | Giá khách trả cho một món, đã gồm thuế. Đặt ở cấp biến thể màu nên mọi size cùng màu cùng giá (RULE-CAT-03) |
| Giá so sánh | Compare-at price | Giá gốc để hiển thị mức giảm. Không bắt buộc |
| Tồn kho thực | On-hand | Số lượng đang có trong kho |
| Đang giữ | Reserved | Số lượng đã được giữ cho đơn chưa giao |
| Tồn kho khả dụng | Available | Tồn kho thực trừ đang giữ. Là số khách có thể mua |
| Giữ hàng | Reservation | Việc khoá một số lượng SKU cho một đơn |
| Giỏ hàng | Cart | Danh sách SKU khách định mua. **Không giữ hàng** |
| Đơn hàng | Order | Yêu cầu mua đã được hệ thống chấp nhận |
| Dòng đơn hàng | Order line | Một SKU trong đơn, kèm số lượng và giá tại thời điểm mua |
| Ảnh chụp đơn | Snapshot | Thông tin sản phẩm và giá được sao lưu vào đơn lúc đặt, không đổi khi sản phẩm thay đổi sau đó |
| Mã đơn | Order number | Mã ngắn, khó đoán, dùng để tra cứu và liên hệ |
| Thanh toán | Payment | Một lần khách trả tiền cho đơn qua một phương thức |
| Hoàn tiền | Refund | Trả lại tiền đã thanh toán online |
| Cấu hình | Setting | Giá trị nghiệp vụ admin tự chỉnh, ví dụ phí ship |

---

## 6. Quy trình nghiệp vụ

### 6.1. Luồng mua hàng

```mermaid
flowchart TD
    A[Xem danh mục, tìm kiếm] --> B[Xem sản phẩm]
    B --> C{Chọn màu và size}
    C -->|Hết hàng| B
    C -->|Còn hàng| D[Thêm vào giỏ]
    D --> E[Xem giỏ]
    E --> F[Checkout: liên hệ, địa chỉ]
    F --> G[Xem phí ship và tổng tiền]
    G --> H{Phương thức thanh toán}
    H -->|COD| I[Đặt hàng]
    H -->|Online| J[Đặt hàng]
    I --> K{Còn đủ hàng?}
    J --> K
    K -->|Không| E
    K -->|Có, COD| L[Đơn chờ xác nhận + email]
    K -->|Có, online| M[Chuyển sang cổng thanh toán]
    M --> N{Kết quả}
    N -->|Thành công| L
    N -->|Thất bại, huỷ| O[Đơn chờ thanh toán, cho thử lại]
    O -->|Quá hạn giữ hàng| P[Huỷ đơn, trả hàng về kho]
```

### 6.2. Luồng xử lý đơn (phía quản trị)

```mermaid
flowchart LR
    A[Đơn chờ xác nhận] --> B[Nhân viên kiểm tra và xác nhận]
    B --> C[Đóng gói, gửi hãng vận chuyển]
    C --> D[Nhập mã vận đơn, đánh dấu đang giao]
    D --> E{Giao}
    E -->|Thành công| F[Đánh dấu đã giao]
    E -->|Thất bại| G[Đánh dấu giao thất bại]
    G --> H[Nhận lại hàng, nhập lại kho]
```

Trong MVP, hệ thống **chưa kết nối API hãng vận chuyển**. Nhân viên tạo vận đơn trên trang của hãng, rồi nhập mã vận đơn và cập nhật trạng thái bằng tay.

### 6.3. Vòng đời đơn hàng

```mermaid
stateDiagram-v2
    [*] --> AWAITING_PAYMENT: Đặt hàng, thanh toán online
    [*] --> PLACED: Đặt hàng COD
    AWAITING_PAYMENT --> PLACED: Thanh toán thành công
    AWAITING_PAYMENT --> CANCELLED: Quá hạn, khách huỷ
    PLACED --> CONFIRMED: Nhân viên xác nhận
    PLACED --> CANCELLED: Khách huỷ, nhân viên huỷ
    CONFIRMED --> SHIPPED: Gửi hàng
    CONFIRMED --> CANCELLED: Nhân viên huỷ
    CANCELLED --> PLACED: Thanh toán đến muộn, còn hàng (RULE-PAY-08)
    SHIPPED --> DELIVERED: Giao thành công
    SHIPPED --> DELIVERY_FAILED: Giao thất bại
    DELIVERY_FAILED --> RETURNED: Đã nhận lại hàng
    DELIVERED --> [*]
    CANCELLED --> [*]
    RETURNED --> [*]
```

| Trạng thái | Tên hiển thị cho khách | Ý nghĩa |
|---|---|---|
| `AWAITING_PAYMENT` | Chờ thanh toán | Đã giữ hàng, chờ kết quả thanh toán online |
| `PLACED` | Đã đặt hàng | Chờ nhân viên xác nhận |
| `CONFIRMED` | Đã xác nhận | Đang chuẩn bị hàng |
| `SHIPPED` | Đang giao | Đã gửi cho hãng vận chuyển |
| `DELIVERED` | Đã giao | Khách đã nhận |
| `DELIVERY_FAILED` | Giao không thành công | Hàng đang quay về |
| `RETURNED` | Đã hoàn về | Hàng đã về kho |
| `CANCELLED` | Đã huỷ | Kèm lý do huỷ. Chỉ đơn huỷ vì quá hạn thanh toán mới có thể quay lại `PLACED` |

### 6.4. Vòng đời thanh toán online

```mermaid
stateDiagram-v2
    [*] --> PENDING: Tạo yêu cầu thanh toán
    PENDING --> SUCCEEDED: Cổng báo thành công
    PENDING --> FAILED: Cổng báo thất bại
    FAILED --> SUCCEEDED: Cổng báo thành công sau khi đã báo thất bại
    PENDING --> EXPIRED: Quá hạn, hoặc đơn bị huỷ
    EXPIRED --> SUCCEEDED: Cổng báo thành công đến muộn
    SUCCEEDED --> REFUND_PENDING: Đơn bị huỷ hoặc hàng hoàn về, đến muộn mà hết hàng, hoặc thanh toán trùng
    REFUND_PENDING --> REFUNDED: Cổng xác nhận hoàn tiền
    REFUND_PENDING --> REFUND_FAILED: Cổng từ chối
    REFUND_FAILED --> REFUNDED: Nhân viên hoàn thủ công
```

Một đơn có thể có **nhiều lần thanh toán** (ví dụ lần đầu thất bại, lần sau thành công), nhưng **chỉ một lần thành công được tính** cho đơn. Lần thành công thừa được hoàn tiền theo RULE-PAY-10.

`FAILED → SUCCEEDED`: nếu cổng đã báo thất bại rồi sau đó báo thành công (có chữ ký hợp lệ, đúng số tiền), hệ thống **ghi nhận thành công** vì tiền của khách đã bị trừ, và ghi cảnh báo để kiểm tra.

### 6.5. Vòng đời tồn kho của một SKU trong đơn

| Sự kiện | Tồn kho thực | Đang giữ | Khả dụng |
|---|:-:|:-:|:-:|
| Đặt hàng thành công | = | + n | − n |
| Khôi phục đơn do thanh toán đến muộn (RULE-PAY-08) | = | + n | − n |
| Huỷ đơn trước khi gửi | = | − n | + n |
| Gửi hàng (`SHIPPED`) | − n | − n | = |
| Nhận lại hàng (`RETURNED`) | + n | = | + n |
| Admin nhập thêm hàng | + n | = | + n |

---

## 7. Yêu cầu nghiệp vụ

Chi tiết từng yêu cầu nằm trong [user story](user-stories.md).

| ID | Yêu cầu | Ưu tiên | User story |
|---|---|:-:|---|
| **Danh mục và tìm kiếm** ||||
| BR-CAT-01 | Khách duyệt sản phẩm theo cây danh mục nhiều cấp | Must | US-01 |
| BR-CAT-02 | Khách lọc theo size, màu, khoảng giá, danh mục con, đối tượng | Must | US-02 |
| BR-CAT-03 | Khách sắp xếp theo mới nhất, giá tăng, giá giảm | Must | US-03 |
| BR-CAT-04 | Khách tìm sản phẩm theo từ khoá, không phân biệt hoa thường và dấu | Must | US-04 |
| BR-CAT-05 | Danh sách dài được chia trang, giữ trạng thái lọc khi quay lại | Must | US-05 |
| **Trang sản phẩm** ||||
| BR-PDP-01 | Khách xem đầy đủ thông tin, ảnh, giá của một biến thể màu | Must | US-06 |
| BR-PDP-02 | Khách chuyển giữa các màu của cùng một mẫu | Must | US-07 |
| BR-PDP-03 | Khách thấy size nào còn, size nào hết | Must | US-08 |
| BR-PDP-04 | Khách xem bảng size phù hợp với sản phẩm | Should | US-09 |
| **Giỏ hàng** ||||
| BR-CART-01 | Khách thêm SKU vào giỏ, có giới hạn số lượng | Must | US-10 |
| BR-CART-02 | Khách sửa số lượng, xoá dòng trong giỏ | Must | US-11 |
| BR-CART-03 | Giỏ luôn hiển thị giá và tình trạng hàng mới nhất | Must | US-12 |
| BR-CART-04 | Giỏ của khách vãng lai được gộp vào tài khoản khi đăng nhập | Should | US-13 |
| **Checkout** ||||
| BR-CHK-01 | Khách đặt hàng không cần tài khoản | Must | US-14 |
| BR-CHK-02 | Khách đã đăng nhập chọn địa chỉ đã lưu | Should | US-15 |
| BR-CHK-03 | Hiển thị rõ tạm tính, phí ship, tổng trước khi đặt | Must | US-16 |
| BR-CHK-04 | Thanh toán khi nhận hàng (COD), có giới hạn giá trị | Must | US-17 |
| BR-CHK-05 | Thanh toán online qua cổng thanh toán | Must | US-18 |
| BR-CHK-06 | Bấm đặt hàng nhiều lần hoặc mạng chập chờn không tạo đơn trùng | Must | US-19 |
| BR-CHK-07 | Khách thấy trang xác nhận với mã đơn sau khi đặt | Must | US-20 |
| **Đơn hàng và tồn kho** ||||
| BR-ORD-01 | Không bao giờ đặt thành công vượt quá tồn kho khả dụng | Must | US-19, US-50 |
| BR-ORD-02 | Đơn chờ thanh toán quá hạn được tự huỷ và trả hàng về kho | Must | US-50 |
| BR-ORD-03 | Thanh toán đến muộn sau khi đơn đã huỷ được xử lý đúng | Must | US-51 |
| BR-ORD-04 | Khách nhận email ở các mốc chính của đơn | Must | US-21 |
| BR-ORD-05 | Khách tra cứu đơn bằng mã đơn và email | Must | US-22 |
| BR-ORD-06 | Khách tự huỷ đơn khi nhân viên chưa xác nhận | Should | US-23 |
| **Tài khoản** ||||
| BR-ACC-01 | Đăng ký bằng email và mật khẩu, có xác thực email | Must | US-24 |
| BR-ACC-02 | Đăng nhập, đăng xuất, chống dò mật khẩu | Must | US-25 |
| BR-ACC-03 | Đặt lại mật khẩu qua email | Must | US-26 |
| BR-ACC-04 | Quản lý hồ sơ và sổ địa chỉ | Should | US-27 |
| BR-ACC-05 | Xem lịch sử và chi tiết đơn, gồm đơn đã đặt khi chưa có tài khoản | Should | US-28 |
| **Quản trị** ||||
| BR-ADM-01 | Quản lý cây danh mục | Must | US-29 |
| BR-ADM-02 | Quản lý mẫu, màu, size, ảnh, giá | Must | US-30 |
| BR-ADM-03 | Quản lý trạng thái hiển thị của sản phẩm | Must | US-31 |
| BR-ADM-04 | Quản lý bảng size | Should | US-32 |
| BR-ADM-05 | Điều chỉnh tồn kho có lý do, có lịch sử | Must | US-33, US-34 |
| BR-ADM-06 | Xem, lọc, xử lý đơn theo vòng đời | Must | US-35 – US-39 |
| BR-ADM-07 | Hoàn tiền cho đơn online bị huỷ hoặc bị hoàn về | Must | US-40 |
| BR-ADM-08 | Quản lý banner trang chủ và trang tĩnh | Must | US-41, US-42 |
| BR-ADM-09 | Chỉnh các quy tắc nghiệp vụ dạng cấu hình | Must | US-43 |
| BR-ADM-10 | Quản lý tài khoản quản trị và vai trò | Must | US-44 |
| BR-ADM-11 | Ghi nhật ký mọi thao tác thay đổi dữ liệu trên trang quản trị | Must | US-45 |
| **SEO và tuân thủ** ||||
| BR-SEO-01 | URL thân thiện, không gãy khi đổi tên | Must | US-46 |
| BR-SEO-02 | Metadata, sitemap, dữ liệu có cấu trúc | Must | US-47 |
| BR-CMP-01 | Xin đồng ý trước khi bật cookie không thiết yếu | Must | US-48 |
| BR-CMP-02 | Đo hành vi và nguồn khách | Should | US-49 |

---

## 8. Quy tắc nghiệp vụ

Các giá trị có mã `CFG-` là **mặc định ban đầu**, admin chỉnh được trên trang quản trị (BR-ADM-09). Thay đổi có hiệu lực từ thời điểm lưu và **không làm thay đổi các đơn đã đặt** trước đó.

### 8.1. Sản phẩm và giá

| ID | Quy tắc |
|---|---|
| RULE-CAT-01 | Mỗi mẫu thuộc đúng **một danh mục chính**, có thể thuộc thêm nhiều danh mục phụ |
| RULE-CAT-02 | Mỗi mẫu có ít nhất một biến thể màu. Mỗi biến thể màu có ít nhất một SKU |
| RULE-CAT-03 | Giá đặt ở **cấp biến thể màu**: mọi size trong một màu cùng giá |
| RULE-CAT-04 | Giá so sánh, nếu có, phải lớn hơn giá bán. % giảm hiển thị làm tròn xuống số nguyên |
| RULE-CAT-05 | Giá là số nguyên VND, đã gồm thuế |
| RULE-CAT-06 | Sản phẩm chỉ hiện cho khách khi ở trạng thái **Đang bán** và có ít nhất một ảnh |
| RULE-CAT-07 | Sản phẩm **Ngừng bán** vẫn giữ trang (để không gãy link, SEO) nhưng không cho thêm vào giỏ |
| RULE-CAT-08 | Mã SKU duy nhất trong toàn hệ thống và không đổi sau khi tạo |
| RULE-CAT-09 | Mỗi biến thể màu thuộc đúng một **nhóm màu** trong danh sách cố định (Đen, Trắng, Xám, Be, Nâu, Đỏ, Hồng, Cam, Vàng, Xanh lá, Xanh dương, Xanh navy, Tím, Nhiều màu). Bộ lọc màu dùng nhóm màu, không dùng tên màu tự do |

### 8.2. Tồn kho

| ID | Quy tắc |
|---|---|
| RULE-INV-01 | Khả dụng = Tồn kho thực − Đang giữ. Không giá trị nào được âm |
| RULE-INV-02 | **Thêm vào giỏ không giữ hàng.** Hàng chỉ được giữ khi đặt hàng thành công |
| RULE-INV-03 | Đặt hàng là "tất cả hoặc không": mọi dòng đều đủ hàng thì mới tạo đơn. Không tạo đơn thiếu một phần |
| RULE-INV-04 | Khi nhiều người cùng mua những món cuối, **không bao giờ** giữ vượt quá khả dụng |
| RULE-INV-05 | Mỗi lần tồn kho thay đổi đều được ghi lại: ai, khi nào, bao nhiêu, lý do, đơn liên quan |
| RULE-INV-06 | Admin không được đặt tồn kho thực nhỏ hơn số đang giữ |
| RULE-INV-07 | Trên trang sản phẩm, size có khả dụng ≤ `CFG-INV-LOW-STOCK` (mặc định **3**) hiện nhãn "Sắp hết" |

### 8.3. Giỏ hàng

| ID | Quy tắc |
|---|---|
| RULE-CART-01 | Số lượng tối đa mỗi SKU trong một giỏ: `CFG-CART-MAX-QTY-PER-SKU` (mặc định **5**) |
| RULE-CART-02 | Số dòng tối đa trong một giỏ: `CFG-CART-MAX-LINES` (mặc định **20**) |
| RULE-CART-03 | Giỏ khách vãng lai được giữ `CFG-CART-GUEST-TTL-DAYS` (mặc định **30** ngày) kể từ lần sửa cuối |
| RULE-CART-04 | Giỏ luôn tính theo **giá hiện tại**. Nếu giá đổi từ lần xem trước, hiển thị thông báo |
| RULE-CART-05 | Dòng có SKU hết hàng hoặc ngừng bán vẫn hiện nhưng bị đánh dấu và **chặn checkout** cho đến khi khách xoá hoặc giảm số lượng |
| RULE-CART-06 | Khi đăng nhập, gộp giỏ khách vãng lai vào giỏ tài khoản: cùng SKU thì cộng số lượng, rồi cắt theo RULE-CART-01 |

### 8.4. Checkout và phí

| ID | Quy tắc |
|---|---|
| RULE-CHK-01 | Bắt buộc: họ tên, email, số điện thoại Việt Nam, tỉnh/thành phố, phường/xã, địa chỉ chi tiết |
| RULE-CHK-02 | Địa chỉ dùng **2 cấp hành chính** (tỉnh/thành phố → phường/xã) theo cách sắp xếp mới từ 01/07/2025. Xem phụ thuộc DEP-03 |
| RULE-CHK-03 | MVP chỉ giao trong Việt Nam, một phương thức giao: **Tiêu chuẩn** |
| RULE-CHK-04 | Phí ship tiêu chuẩn: `CFG-SHIP-STANDARD-FEE` (mặc định **30.000₫**) |
| RULE-CHK-05 | Miễn phí ship khi tạm tính ≥ `CFG-SHIP-FREE-THRESHOLD` (mặc định **1.000.000₫**) |
| RULE-CHK-06 | Tổng = tạm tính + phí ship. Mọi số tiền **do hệ thống tính lại** lúc đặt, không tin số do trình duyệt gửi lên |
| RULE-CHK-07 | Nếu giá hoặc phí ship khác với số khách đang xem, **không đặt hàng**, hiển thị số mới để khách xác nhận lại |
| RULE-CHK-08 | Mỗi lần bấm đặt hàng mang một khoá duy nhất. Gửi lại cùng khoá thì trả về đúng đơn đã tạo, không tạo đơn mới |
| RULE-CHK-09 | Khách phải đồng ý với điều khoản và chính sách bảo mật trước khi đặt |
| RULE-CHK-10 | Thời gian giao dự kiến hiển thị cho khách: từ `CFG-SHIP-ETA-MIN-DAYS` (mặc định **2**) đến `CFG-SHIP-ETA-MAX-DAYS` (mặc định **5**) ngày làm việc kể từ lúc đặt |

### 8.5. Thanh toán

| ID | Quy tắc |
|---|---|
| RULE-PAY-01 | Phương thức trong MVP: **COD** và **một cổng thanh toán online** (môi trường thử) |
| RULE-PAY-02 | COD chỉ áp dụng khi tổng ≤ `CFG-PAY-COD-MAX` (mặc định **5.000.000₫**) |
| RULE-PAY-03 | Đơn online được giữ hàng trong `CFG-PAY-ONLINE-HOLD-MINUTES` (mặc định **15** phút). Quá hạn chưa thanh toán thì tự huỷ, lý do "Quá hạn thanh toán" |
| RULE-PAY-04 | Trong thời gian giữ hàng, khách thử thanh toán lại được, không giới hạn số lần |
| RULE-PAY-05 | Kết quả thanh toán chỉ được tin khi **cổng xác nhận trực tiếp với hệ thống** (thông báo từ máy chủ của cổng, có chữ ký hợp lệ). Trang trình duyệt quay về chỉ để hiển thị |
| RULE-PAY-06 | Một thông báo từ cổng có thể đến **nhiều lần hoặc sai thứ tự**. Xử lý lặp lại không được đổi kết quả |
| RULE-PAY-07 | Số tiền cổng báo phải khớp đúng tổng đơn. Không khớp thì không ghi nhận thành công, đánh dấu cần kiểm tra |
| RULE-PAY-08 | **Thanh toán đến muộn** (đơn đã huỷ do quá hạn): nếu vẫn còn đủ hàng thì giữ lại hàng và khôi phục đơn về `PLACED`. Nếu không còn thì tự hoàn tiền và báo cho khách. Đơn huỷ vì **lý do khác** (khách huỷ, nhân viên huỷ) mà vẫn nhận được thanh toán thành công thì luôn tự hoàn tiền, không khôi phục đơn |
| RULE-PAY-09 | Hệ thống **không lưu** số thẻ hay thông tin xác thực thanh toán. Khách nhập trên trang của cổng |
| RULE-PAY-10 | Nếu đơn đã có một thanh toán thành công mà nhận thêm thanh toán thành công khác (ví dụ khách trả ở 2 tab), lần sau **tự hoàn tiền** và báo cho khách |

### 8.6. Đơn hàng

| ID | Quy tắc |
|---|---|
| RULE-ORD-01 | Mã đơn có dạng `SH` + `YYMMDD` + 5 ký tự ngẫu nhiên, ví dụ `SH2511257K3QX`. Duy nhất, không tăng dần để khó đoán |
| RULE-ORD-02 | Đơn lưu ảnh chụp: tên, màu, size, mã SKU, ảnh đại diện, đơn giá tại lúc đặt |
| RULE-ORD-03 | Chỉ được chuyển trạng thái theo sơ đồ ở mục 6.3. Mọi chuyển trạng thái được ghi lại: ai, khi nào, từ đâu sang đâu, lý do |
| RULE-ORD-04 | **Khách** tự huỷ được khi đơn ở `AWAITING_PAYMENT` hoặc `PLACED` |
| RULE-ORD-05 | **Nhân viên** huỷ được khi đơn ở `PLACED` hoặc `CONFIRMED`, bắt buộc chọn lý do |
| RULE-ORD-06 | Huỷ đơn thì trả hàng đang giữ về khả dụng. Đơn đã thanh toán online, khi bị huỷ hoặc chuyển sang `RETURNED`, thì chuyển thanh toán sang `REFUND_PENDING` |
| RULE-ORD-07 | Chuyển sang `SHIPPED` bắt buộc nhập tên hãng vận chuyển và mã vận đơn |
| RULE-ORD-08 | Không cho sửa địa chỉ hay sản phẩm trong đơn sau khi đặt. Cần thay đổi thì huỷ và đặt lại |
| RULE-ORD-09 | Đơn COD chuyển sang đã thu tiền khi đánh dấu `DELIVERED` |
| RULE-ORD-10 | Tra cứu đơn cần **mã đơn + email đặt hàng**. Sai thì báo chung "Không tìm thấy đơn", không tiết lộ thông tin nào sai |

### 8.7. Tài khoản và bảo mật

| ID | Quy tắc |
|---|---|
| RULE-ACC-01 | Email là định danh đăng nhập, không phân biệt hoa thường, duy nhất |
| RULE-ACC-02 | Mật khẩu từ 8 đến 128 ký tự, không nằm trong danh sách mật khẩu phổ biến |
| RULE-ACC-03 | Chưa xác thực email thì đăng nhập được nhưng không xem được lịch sử đơn liên kết theo email (RULE-ACC-07) |
| RULE-ACC-04 | Link xác thực email hết hạn sau **24 giờ**. Link đặt lại mật khẩu hết hạn sau **30 phút** và chỉ dùng được một lần |
| RULE-ACC-05 | Sai mật khẩu **5 lần trong 15 phút** thì tạm khoá đăng nhập tài khoản đó **15 phút** |
| RULE-ACC-06 | Các trang đăng ký, quên mật khẩu, tra cứu đơn **không tiết lộ** email nào đã có tài khoản |
| RULE-ACC-07 | Sau khi xác thực email, các đơn đã đặt bằng email đó khi chưa có tài khoản hiện trong lịch sử đơn |
| RULE-ACC-08 | Đổi mật khẩu hoặc đặt lại mật khẩu thì đăng xuất mọi phiên khác |
| RULE-ACC-09 | Sổ địa chỉ tối đa **10** địa chỉ, có một địa chỉ mặc định |

### 8.8. Quản trị

| ID | Quy tắc |
|---|---|
| RULE-ADM-01 | Quyền theo vai trò ở bảng 8.9. Một tài khoản quản trị có thể có nhiều vai trò |
| RULE-ADM-02 | Tài khoản quản trị tách biệt với tài khoản khách, bắt buộc xác thực hai lớp (TOTP) |
| RULE-ADM-03 | Phải luôn còn ít nhất **một Quản trị viên** đang hoạt động |
| RULE-ADM-04 | Nhật ký thao tác không sửa, không xoá được, kể cả bởi Quản trị viên |
| RULE-ADM-05 | Không xoá cứng sản phẩm, danh mục đã có đơn hàng tham chiếu. Chỉ chuyển sang ngừng bán hoặc ẩn |
| RULE-ADM-06 | Đổi slug của danh mục hoặc sản phẩm thì tự tạo **chuyển hướng vĩnh viễn** (301 hoặc 308, công cụ tìm kiếm xử lý như nhau) từ URL cũ |

### 8.9. Ma trận quyền

| Chức năng | Quản trị viên | Quản lý sản phẩm | Nhân viên xử lý đơn |
|---|:-:|:-:|:-:|
| Danh mục, sản phẩm, bảng size | ✅ | ✅ | 👁 Xem |
| Tồn kho | ✅ | ✅ | 👁 Xem |
| Banner, trang tĩnh | ✅ | ✅ | ❌ |
| Đơn hàng: xem, xác nhận, giao, huỷ | ✅ | 👁 Xem | ✅ |
| Hoàn tiền | ✅ | ❌ | ✅ |
| Cấu hình quy tắc | ✅ | ❌ | ❌ |
| Tài khoản quản trị, vai trò | ✅ | ❌ | ❌ |
| Nhật ký thao tác | ✅ | ❌ | ❌ |

### 8.10. Thông báo email

| Sự kiện | Gửi cho | Nội dung chính |
|---|---|---|
| Đơn chuyển sang `PLACED` | Khách | Mã đơn, sản phẩm, tổng tiền, địa chỉ, phương thức thanh toán, link tra cứu |
| Đơn bị huỷ | Khách | Lý do, thông tin hoàn tiền nếu có |
| Đơn chuyển sang `SHIPPED` | Khách | Hãng vận chuyển, mã vận đơn |
| Đơn chuyển sang `DELIVERED` | Khách | Cảm ơn, chính sách đổi trả |
| Thanh toán đến sau khi đơn đã huỷ, không khôi phục được | Email của đơn | Giải thích lý do, tiền đang được hoàn (RULE-PAY-08) |
| Thanh toán trùng cho đơn đã thanh toán | Email của đơn | Đơn đã được thanh toán trước đó, lần trả thêm đang được hoàn (RULE-PAY-10) |
| Hoàn tiền thành công | Khách | Số tiền, thời gian dự kiến tiền về |
| Đăng ký tài khoản | Khách | Link xác thực email |
| Đăng ký bằng email đã có tài khoản | Chủ email đó | "Email này đã có tài khoản", link đăng nhập và quên mật khẩu (RULE-ACC-06) |
| Quên mật khẩu | Khách | Link đặt lại mật khẩu |
| Mật khẩu đã đổi | Khách | Thông báo, hướng dẫn nếu không phải họ đổi |
| Được mời làm quản trị | Người được mời | Link đặt mật khẩu và cài xác thực hai lớp |

- Email gửi **sau khi** thay đổi đã được lưu, và **không được mất** nếu dịch vụ email tạm lỗi: hệ thống tự thử lại.
- Một sự kiện chỉ gửi **một** email, kể cả khi hệ thống xử lý lại.

---

## 9. Thông tin cần quản lý

Mức nghiệp vụ, chưa phải thiết kế cơ sở dữ liệu.

| Đối tượng | Thông tin chính |
|---|---|
| Danh mục | Tên, slug, danh mục cha, thứ tự, mô tả SEO, trạng thái hiển thị |
| Mẫu sản phẩm | Tên, slug, mô tả, chất liệu, hướng dẫn bảo quản, danh mục chính và phụ, đối tượng (Nam, Nữ, Trẻ em, Unisex), bảng size, trạng thái, thời điểm ra mắt |
| Biến thể màu | Mã, tên màu, nhóm màu, mã màu hiển thị, ảnh (có thứ tự, có mô tả ảnh), giá bán, giá so sánh, slug |
| SKU | Mã SKU, size, thứ tự size, tồn kho thực, đang giữ |
| Bảng size | Tên, hệ size, bảng số đo |
| Giỏ hàng | Chủ giỏ (phiên khách hoặc tài khoản), các dòng (SKU, số lượng), thời điểm sửa cuối |
| Đơn hàng | Mã đơn, khách (nếu có), email, số điện thoại, địa chỉ giao, các dòng (ảnh chụp), tạm tính, phí ship, tổng, phương thức thanh toán, trạng thái, lịch sử trạng thái, hãng và mã vận đơn, lý do huỷ, ghi chú nội bộ |
| Thanh toán | Đơn, phương thức, số tiền, trạng thái, mã giao dịch của cổng, thời điểm, dữ liệu thô cổng trả về |
| Hoàn tiền | Thanh toán gốc, số tiền, trạng thái, mã giao dịch hoàn, người thực hiện |
| Biến động tồn kho | SKU, loại (nhập, điều chỉnh, giữ, nhả, xuất, nhận lại), số lượng, lý do, người hoặc đơn liên quan, thời điểm |
| Khách hàng | Email, trạng thái xác thực, họ tên, số điện thoại, sổ địa chỉ |
| Tài khoản quản trị | Email, họ tên, vai trò, trạng thái, xác thực hai lớp |
| Banner | Ảnh máy tính, ảnh điện thoại, tiêu đề, mô tả, link, thứ tự, thời gian hiển thị |
| Trang tĩnh | Tiêu đề, slug, nội dung, trạng thái |
| Cấu hình | Mã, giá trị, người sửa cuối, thời điểm |
| Chuyển hướng URL | URL cũ, URL mới, thời điểm tạo |
| Nhật ký thao tác | Người, thời điểm, hành động, đối tượng, giá trị trước và sau |

### Lưu giữ dữ liệu cá nhân

| Dữ liệu | Thời gian lưu |
|---|---|
| Đơn hàng | Lâu dài |
| Giỏ hàng khách vãng lai | Theo RULE-CART-03 |
| Token xác thực, đặt lại mật khẩu | Đến khi hết hạn hoặc đã dùng |
| Nhật ký thao tác quản trị | Lâu dài |

---

## 10. Yêu cầu phi chức năng

Các mục tiêu `S` nằm ở mục 5 của [Discovery brief](../00-discovery/02-discovery-brief.md#5-mục-tiêu-scale-và-cách-chứng-minh). Ở đây ghi theo mã để truy vết.

| ID | Nhóm | Yêu cầu |
|---|---|---|
| NFR-PERF-01 | Hiệu năng | Trang danh mục và sản phẩm chịu 1.000 request/giây, API đọc p95 ≤ 300 ms (S1, S5) |
| NFR-PERF-02 | Hiệu năng | Đặt hàng chịu 50 đơn/giây, p95 ≤ 1 giây (S2, S6) |
| NFR-PERF-03 | Hiệu năng | Trên điện thoại: Lighthouse ≥ 90, LCP ≤ 2,5 s, INP ≤ 200 ms, CLS ≤ 0,1 (S7) |
| NFR-PERF-04 | Dung lượng | Hỗ trợ 100.000 SKU mà vẫn đạt NFR-PERF-01 (S4) |
| NFR-REL-01 | Tin cậy | Không mất và không trùng đơn đã đặt thành công (S8) |
| NFR-REL-02 | Tin cậy | Không bán quá tồn kho trong mọi tình huống đồng thời (S3) |
| NFR-REL-03 | Tin cậy | Lỗi của dịch vụ email hay cổng thanh toán không làm hỏng việc đặt hàng |
| NFR-SEC-01 | Bảo mật | Toàn bộ trang dùng HTTPS |
| NFR-SEC-02 | Bảo mật | Mật khẩu được băm bằng thuật toán chuyên dụng, không lưu dạng đọc được |
| NFR-SEC-03 | Bảo mật | Giới hạn tần suất cho đăng nhập, đăng ký, quên mật khẩu, tra cứu đơn, đặt hàng |
| NFR-SEC-04 | Bảo mật | Chống các lỗi phổ biến theo OWASP Top 10 |
| NFR-SEC-05 | Bảo mật | Trang quản trị có xác thực hai lớp và kiểm tra quyền ở phía máy chủ cho mọi thao tác |
| NFR-PRI-01 | Riêng tư | Chỉ thu thập dữ liệu cần thiết. Có trang chính sách bảo mật |
| NFR-PRI-02 | Riêng tư | Không bật cookie hoặc mã theo dõi không thiết yếu khi chưa được đồng ý |
| NFR-A11Y-01 | Truy cập | Giao diện khách hàng đạt WCAG 2.2 mức AA |
| NFR-UX-01 | Trải nghiệm | Thiết kế ưu tiên điện thoại, dùng tốt từ màn hình rộng 360 px |
| NFR-UX-02 | Trải nghiệm | Mọi màn hình có trạng thái đang tải, lỗi, rỗng rõ ràng |
| NFR-COMP-01 | Tương thích | 2 phiên bản mới nhất của Chrome, Edge, Firefox, Safari (máy tính và iOS), Chrome Android |
| NFR-LOC-01 | Bản địa | Tiếng Việt. Tiền dạng `1.250.000₫`. Ngày giờ theo giờ Việt Nam (UTC+7) |
| NFR-SEO-01 | SEO | Trang danh mục và sản phẩm có nội dung đầy đủ ngay trong HTML máy chủ trả về |
| NFR-OPS-01 | Vận hành | Chạy toàn bộ hệ thống trên máy cá nhân bằng một lệnh |
| NFR-OPS-02 | Vận hành | Có log, metrics, tracing để tìm lỗi của một đơn cụ thể (từ chặng 3) |
| NFR-AVL-01 | Sẵn sàng | 99,9% mỗi tháng cho bản triển khai trên cloud (S11, từ chặng 3) |
| NFR-DR-01 | Khôi phục | RPO ≤ 5 phút, RTO ≤ 1 giờ cho bản triển khai trên cloud (S12, từ chặng 3) |
| NFR-MNT-01 | Bảo trì | Thêm module mới không phải sửa module Đặt hàng (S9 của brief) |
| NFR-MNT-02 | Bảo trì | Ranh giới module được kiểm tra tự động (S10 của brief) |

---

## 11. Giả định, ràng buộc, phụ thuộc

### Giả định

| ID | Giả định |
|---|---|
| ASM-01 | Một kho hàng duy nhất |
| ASM-02 | Giá đã gồm thuế, không cần tính thuế riêng |
| ASM-03 | Khách nhận hàng và thanh toán tại Việt Nam |
| ASM-04 | Nhân viên tự tạo vận đơn trên trang của hãng vận chuyển |
| ASM-05 | Dữ liệu sản phẩm và ảnh là dữ liệu mẫu, tự tạo hoặc có giấy phép dùng tự do |

### Ràng buộc

| ID | Ràng buộc |
|---|---|
| CON-01 | Một người phát triển |
| CON-02 | Không dùng thanh toán thật. Chỉ môi trường thử của cổng |
| CON-03 | Không dùng tên, logo, ảnh, nội dung của adidas |

### Phụ thuộc

| ID | Phụ thuộc | Ghi chú |
|---|---|---|
| DEP-01 | Môi trường thử của một cổng thanh toán | Chọn ở bước Architecture |
| DEP-02 | Một dịch vụ gửi email | Khi chạy trên máy cá nhân có thể dùng hộp thư giả lập |
| DEP-03 | Danh sách đơn vị hành chính Việt Nam sau sắp xếp 2025 | **Cần xác minh** nguồn dữ liệu chính thức và cách cập nhật. Nếu sau này kết nối hãng vận chuyển, phải khớp mã địa chỉ của hãng |

---

## 12. Quyết định BA đã duyệt

Đây là các quyết định tôi (vai BA) chọn mặc định để tài liệu không bị bỏ trống. Chủ dự án đã duyệt ngày 25/11/2026.

| ID | Quyết định | Mặc định đề xuất | Lý do |
|---|---|---|---|
| DEC-01 | Thêm vào giỏ có giữ hàng không? | **Không** | Giống adidas. Giữ hàng khi thêm giỏ dễ bị "chiếm kho" |
| DEC-02 | Đặt hàng thiếu một phần (có món hết) thì sao? | **Không tạo đơn**, báo món nào thiếu | Đơn giản và rõ ràng hơn cho khách |
| DEC-03 | Giá đặt ở cấp nào? | **Cấp màu** | Thời trang thường cùng giá mọi size. Admin nhập ít hơn |
| DEC-04 | Thời gian giữ hàng cho thanh toán online | **15 phút** | Đủ để thanh toán, không giam hàng quá lâu |
| DEC-05 | Thanh toán đến muộn sau khi huỷ | **Khôi phục nếu còn hàng, không thì tự hoàn tiền** | Không làm mất tiền và không làm mất đơn của khách |
| DEC-06 | Khách có được tự huỷ đơn? | **Có**, khi nhân viên chưa xác nhận | Giảm việc cho nhân viên |
| DEC-07 | Phí ship mặc định | **30.000₫, miễn phí từ 1.000.000₫** | Mức phổ biến, admin đổi được |
| DEC-08 | Trang quản trị bắt buộc xác thực hai lớp? | **Có** | Trang quản trị nắm toàn bộ dữ liệu khách và đơn |
| DEC-09 | Có cần xác thực email để mua hàng? | **Không** | Mua không cần tài khoản (BR-CHK-01) |

---

## 13. Truy vết

### 13.1. Yêu cầu → năng lực cần học (Discovery brief)

| Năng lực | Yêu cầu, quy tắc thể hiện |
|---|---|
| V1 Quy trình và tài liệu | Toàn bộ tài liệu này và bảng truy vết |
| V2 DDD | Vòng đời đơn, thanh toán, tồn kho (mục 6). Thuật ngữ (mục 5) |
| V3 Kiến trúc sạch | NFR-MNT-01, NFR-MNT-02 |
| V4 Xử lý đồng thời | BR-ORD-01, RULE-INV-03, RULE-INV-04, NFR-REL-02 |
| V5 Độ tin cậy | BR-CHK-06, BR-ORD-02, BR-ORD-03, RULE-CHK-08, RULE-PAY-05 – 08, RULE-PAY-10, mục 8.10, NFR-REL-01, NFR-REL-03 |
| V6 Hiệu năng và scale | NFR-PERF-01, 02, 04 |
| V7 SEO và frontend | BR-SEO-01, BR-SEO-02, NFR-PERF-03, NFR-SEO-01 |
| V8 Vận hành | NFR-OPS-01, NFR-OPS-02, NFR-AVL-01, NFR-DR-01 |
| V9 Bảo mật | Mục 8.7, 8.8, 8.9. NFR-SEC-01 – 05, NFR-PRI-01, 02 |
| V10 Chất lượng | Tiêu chí chấp nhận trong [user story](user-stories.md) dùng làm test |
| V11 Giao diện | NFR-A11Y-01, NFR-UX-01, NFR-UX-02 |

### 13.2. Yêu cầu → thiết kế, test

Được bổ sung ở bước SAD và SRS.
