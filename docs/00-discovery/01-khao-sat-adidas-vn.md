# Khảo sát website tham chiếu: adidas.com.vn

| Mục | Nội dung |
|---|---|
| Ngày khảo sát | 25/11/2026 (đang chạy chương trình Black Friday) |
| Phạm vi | Trang chủ, danh sách sản phẩm, chi tiết sản phẩm, tìm kiếm, giỏ hàng, bước đầu của thanh toán, tài khoản, tra cứu đơn, trang trợ giúp |
| Cách làm | Duyệt bằng trình duyệt với tài khoản đã đăng nhập. Không đặt hàng. Có thêm thử 1 sản phẩm vào giỏ để xem giỏ và trang thanh toán, sau đó đã xoá |
| Chưa xem | Bước chọn phương thức giao hàng và bước thanh toán cuối, wishlist, trang adiClub, đánh giá sản phẩm, ứng dụng di động, trang cửa hàng |

> Các số liệu (phí ship, ngưỡng, thời hạn) là của adidas tại thời điểm khảo sát, dùng để tham khảo, **không phải** yêu cầu của dự án.

---

## 1. Định vị kinh doanh

- **Mô hình:** một thương hiệu bán trực tiếp hàng của chính mình (D2C), kết hợp website, ứng dụng và chuỗi cửa hàng.
- **Danh mục lớn:** riêng "giày chạy bộ nam" có 436 sản phẩm.
- **Trục phân loại:** giới tính, loại sản phẩm, môn thể thao, dòng sản phẩm hoặc bộ sưu tập, nhãn (Originals, Performance, Sportswear).
- **Đòn bẩy bán hàng:** khuyến mãi theo mùa, hàng hợp tác (collab), hàng độc quyền cho hội viên và cho ứng dụng, lịch ra mắt sản phẩm (Release Dates), Outlet.

## 2. Bản đồ tính năng đã quan sát

### 2.1. Điều hướng chung

- Thanh trên cùng: tìm cửa hàng, trợ giúp, theo dõi đơn hàng, đăng ký hội viên. Có dải thông báo chạy (ví dụ "Giao hàng miễn phí cho thành viên adiClub").
- Menu lớn (mega menu): Black Friday Sale, Nam, Nữ, Trẻ em, Thể thao, Các nhãn hiệu.
- Trong mỗi giới tính có: Hàng mới về, Bán chạy, Độc quyền hội viên, Độc quyền ứng dụng, Giày / Quần áo / Phụ kiện chia theo môn thể thao và kiểu dáng, Outlet.
- Biểu tượng: tài khoản, tìm kiếm, wishlist, giỏ hàng.

### 2.2. Trang chủ

| Khối | Mô tả |
|---|---|
| Banner chiến dịch | Black Friday giảm đến 50%, thêm 10% khi thanh toán, có thời hạn và link điều khoản |
| Lối tắt danh mục | Ưu đãi Nam, Nữ, Trẻ em |
| Ô theo mức giá | "Dép từ 375.000₫", "Áo từ 450.000₫"... |
| Bộ sưu tập hợp tác | Collaborations Archive, mở cho hội viên |
| Video nổi bật | Giới thiệu một mẫu giày |
| Carousel | Các dòng biểu tượng (Samba, Superstar...), Collab spotlight, What's hot |
| Link SEO | Danh sách link theo loại sản phẩm và môn thể thao |
| Đoạn văn SEO | Bài giới thiệu dài về cửa hàng |
| Kêu gọi đăng ký hội viên | "Trở thành hội viên & hưởng ưu đãi 10%" |

### 2.3. Trang danh sách sản phẩm (PLP)

- Tiêu đề, số kết quả, các ô dẫn sang dòng sản phẩm con.
- **Bộ lọc:** Kích cỡ, Hoa văn, Môn thể thao, Nhãn hiệu, Loại sản phẩm, Màu, Bộ sưu tập, Giảm giá, Giá, Kiểu buộc (Closure). Hiện các bộ lọc đang áp dụng, có nút xoá tất cả.
- **Sắp xếp:** giá thấp đến cao, mới nhất, bán chạy nhất, giá cao đến thấp.
- **Thẻ sản phẩm:** ảnh, nút wishlist, giá (giá gốc, giá sale và % giảm), tên, nhóm ("Nam Performance"), số màu, nhãn (Mới, Best Seller, Độc quyền trên ứng dụng, Được khuyên dùng cho marathon, Black Friday giảm thêm 10%).
- Xen giữa danh sách có khối nội dung giới thiệu dòng sản phẩm.
- **URL theo bộ lọc, thân thiện SEO:** `/vi/nam-chay-giay`, `/vi/nu-black_friday-giay`.

### 2.4. Trang chi tiết sản phẩm (PDP)

- URL dạng `/vi/<slug>/<mã-SKU>.html`. **Mỗi màu là một trang riêng** có mã riêng.
- Breadcrumb, nhãn "Mới", điểm đánh giá và số lượt đánh giá.
- Tên, giá, ghi chú "Sản phẩm này không được hưởng khuyến mại".
- **Chọn size** theo UK (6–11), có hướng dẫn chọn size và nhận xét độ vừa ("Đúng kích cỡ").
- Thêm vào giỏ, wishlist, **số điểm adiClub sẽ nhận** khi mua.
- Các mục mở rộng: Đánh giá, Mô tả, Thông tin chi tiết, Công nghệ.
- Gợi ý: "Hoàn thiện phong cách" (phối đồ), "Bạn có thể sẽ thích".
- Có **dữ liệu có cấu trúc** (JSON-LD) `Product`, `Offer` (còn hàng, giá, phí ship), `AggregateRating` và `MerchantReturnPolicy` (30 ngày).

### 2.5. Tìm kiếm

- `/vi/search?q=...` trả về danh sách dạng PLP, có giá sale và nhãn khuyến mãi.

### 2.6. Giỏ hàng

- Cảnh báo "Các mặt hàng trong giỏ không được bảo lưu", tức là **không giữ hàng** khi chỉ thêm vào giỏ.
- Mỗi dòng: tên, màu, size, tình trạng hàng ("Mặt hàng có sẵn mới nhất"), xoá, chuyển sang wishlist, số lượng (tối đa 7 trong danh sách chọn).
- Tóm tắt: tạm tính, phí giao hàng, tổng, **VAT đã gồm trong giá**.
- "Sử dụng điểm hoặc mã khuyến mãi".
- Biểu tượng thanh toán: VISA, Mastercard, MoMo.

### 2.7. Thanh toán (checkout)

Các bước: **Liên hệ → Địa chỉ → Phương thức giao hàng → Thanh toán**.

- Địa chỉ: tên, họ, số nhà và tên đường, toà nhà hoặc tầng, Tỉnh/Thành → Quận → Phường, mã bưu chính, số điện thoại, lưu địa chỉ cho lần sau.
- Thông tin hoá đơn: giống hoặc khác địa chỉ giao hàng, **cá nhân hoặc công ty**, **mã số thuế** (cảnh báo hoá đơn đã xuất không sửa được).
- Xác nhận "Tôi trên 16 tuổi".
- Danh sách tỉnh vẫn là **63 tỉnh cũ** với 3 cấp Tỉnh → Quận → Phường. Xem lưu ý ở mục 4.

### 2.8. Tài khoản

- Thông tin cá nhân, sổ địa chỉ, tuỳ chọn, tài khoản đã liên kết, đăng xuất.
- Chi tiết đăng nhập, tạo **passkey**, **xoá tài khoản**.
- Đăng nhập bằng Google (đi qua hệ thống đăng nhập riêng của adidas).

### 2.9. Tra cứu đơn và trả hàng

- Nhập **mã đơn + email**, chọn "Theo dõi đơn hàng" hoặc "Đổi hàng hoặc trả hàng". Khách không cần tài khoản vẫn dùng được.

### 2.10. Chân trang và trang hỗ trợ

- Nhóm link: Sản phẩm, Thể thao, Bộ sưu tập, Công ty, Hỗ trợ, mạng xã hội.
- Trợ giúp (FAQ) chia theo chủ đề: sản phẩm, đặt hàng, khuyến mãi và voucher, thanh toán, bảng size (nam, nữ, thiếu niên, trẻ em, sơ sinh), giao hàng, trả hàng và hoàn tiền, tài khoản, adiClub, liên hệ.
- Banner cookie có "Từ chối tất cả" và "Quản lý cookie".
- Có các mã theo dõi quảng cáo (Criteo, The Trade Desk).

## 3. Quy tắc nghiệp vụ đọc được từ trang trợ giúp

| Chủ đề | Quy tắc của adidas |
|---|---|
| Mua không cần tài khoản | Được, khách vãng lai đặt hàng bình thường |
| Phí giao hàng | Miễn phí từ 1.600.000₫, dưới mức đó 70.000₫ toàn quốc. Hội viên adiClub miễn phí mọi đơn |
| Thời gian giao | Xử lý và giao trong 5–12 ngày làm việc. Ngày làm việc là Thứ Hai–Thứ Bảy, 9h–18h, trừ ngày lễ |
| Đơn vị vận chuyển | Giao Hàng Nhanh (GHN). Phải ký nhận |
| COD | Giá trị giỏ tối đa 5.000.000₫ |
| Thanh toán khác | Thấy biểu tượng VISA, Mastercard, MoMo. Danh sách đầy đủ nằm trong ảnh nên chưa đọc được |
| Sửa và huỷ đơn | Đặt xong là vào xử lý ngay, **không đổi được địa chỉ** kể cả khi chưa giao |
| Lý do huỷ từ phía shop | Hết hàng trước khi xử lý, lỗi thanh toán, địa chỉ sai. Có thể huỷ một phần đơn và hoàn tiền phần bị huỷ |
| Đổi hàng | Đổi size miễn phí trong 30 ngày nếu còn hàng. **Không đổi màu, không đổi mẫu** |
| Trả hàng | Trong 30 ngày từ khi nhận bưu kiện cuối cùng. Chưa dùng, còn tem mác, hộp gốc. Bộ phận QA kiểm tra |
| Hàng không đổi trả | Khẩu trang, đồ bơi, đồ lót, hàng mẫu, hàng in hoặc thiết kế theo yêu cầu |
| Hoàn tiền | QA kiểm tra tối đa 14 ngày làm việc, sau đó 2–3 ngày chuyển về cổng thanh toán. **Đơn COD hoàn qua tài khoản ngân hàng** (khách điền biểu mẫu), không có ngân hàng thì nhận voucher |
| Voucher | Chỉ áp dụng cho sản phẩm thuộc chương trình, **không cộng dồn** với khuyến mãi khác, voucher cửa hàng không dùng online |
| adiClub: tích điểm | Đăng ký, hoàn thiện hồ sơ, mua hàng, viết đánh giá. Điểm mua online được cộng **sau khi giao**. Trả hàng thì trừ điểm, có thể bị xuống hạng |
| adiClub: hạng | Hạng 1 (0–999 điểm), Hạng 2 (1.000–3.999), Hạng 3 (4.000–11.999), và các hạng cao hơn |
| adiClub: quyền lợi | Hàng độc quyền, voucher chào mừng 10%, miễn phí ship, mua sale sớm, quà sinh nhật, ưu đãi theo hạng |

## 4. Nhận xét cho dự án của mình

1. **adidas là hệ sinh thái nhiều năm, nhiều đội.** Làm "giống adidas" nghĩa là giống về **trải nghiệm và chất lượng**, còn tính năng phải chia giai đoạn. Xem đề xuất ở [Discovery brief](02-discovery-brief.md).
2. **Mô hình dữ liệu sản phẩm** cần 3 tầng: sản phẩm (mẫu) → màu (có trang, ảnh, mã riêng) → size (SKU có tồn kho).
3. **SEO là năng lực cốt lõi:** URL theo bộ lọc, dữ liệu có cấu trúc, link nội bộ, đoạn văn danh mục. Điều này ủng hộ việc chọn Next.js.
4. **Khuyến mãi phức tạp:** giảm theo sản phẩm, giảm thêm khi thanh toán, sản phẩm loại trừ, voucher không cộng dồn, ưu đãi theo hạng hội viên. Cần một "promotion engine" riêng, không nên làm sớm.
5. **Đổi trả và hoàn tiền là quy trình vận hành lớn**, đặc biệt hoàn tiền cho đơn COD.
6. **Địa chỉ Việt Nam:** theo hiểu biết của tôi, từ 01/07/2025 Việt Nam đã sắp xếp lại còn 34 tỉnh, thành và bỏ cấp huyện. adidas vẫn dùng danh sách cũ. Mình nên thiết kế theo cấu trúc mới và **phải khớp với dữ liệu địa chỉ của hãng vận chuyển** được chọn. Cần xác minh lại thông tin này.
7. **Hoá đơn điện tử và mã số thuế** xuất hiện ngay trong checkout, nên cần làm rõ yêu cầu về thuế từ sớm.
8. **Không giữ hàng khi thêm vào giỏ:** tồn kho chỉ được trừ hoặc giữ ở bước đặt hàng.
