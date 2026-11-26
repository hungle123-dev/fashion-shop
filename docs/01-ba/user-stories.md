# User story và tiêu chí chấp nhận (MVP)

| Mục | Nội dung |
|---|---|
| Phiên bản | 0.3: US-29 #3, US-46 #2 ghi "chuyển hướng vĩnh viễn" thay cho "301" (SRS-DEC-10). Bản 0.2: sửa US-24 #1, thêm quy tắc cho US-02, US-20 theo SRS đã duyệt |
| Thuộc | [BRD](BRD.md) |
| Cập nhật | 25/11/2026 |

## Cách đọc

- Mỗi story có dạng **"Là … tôi muốn … để …"**, mức ưu tiên, và yêu cầu (`BR-`) cùng quy tắc (`RULE-`) liên quan trong BRD.
- **Tiêu chí chấp nhận** viết theo dạng *Cho trước / Khi / Thì* (Given / When / Then). Mỗi dòng sẽ trở thành ít nhất một test tự động.
- Giá trị trong ngoặc như `(CFG-…)` là cấu hình, test dùng giá trị mặc định trong BRD.
- Một story **xong** khi: mọi tiêu chí có test chạy qua, giao diện có trạng thái tải, lỗi, rỗng, và đạt yêu cầu truy cập (NFR-A11Y-01).

## Tổng quan

| Epic | Story | Số lượng |
|---|---|:-:|
| [EP01 Duyệt và tìm kiếm](#ep01-duyệt-và-tìm-kiếm) | US-01 – US-05 | 5 |
| [EP02 Trang sản phẩm](#ep02-trang-sản-phẩm) | US-06 – US-09 | 4 |
| [EP03 Giỏ hàng](#ep03-giỏ-hàng) | US-10 – US-13 | 4 |
| [EP04 Checkout và thanh toán](#ep04-checkout-và-thanh-toán) | US-14 – US-20 | 7 |
| [EP05 Sau khi mua](#ep05-sau-khi-mua) | US-21 – US-23 | 3 |
| [EP06 Tài khoản](#ep06-tài-khoản) | US-24 – US-28 | 5 |
| [EP07 Quản trị sản phẩm](#ep07-quản-trị-sản-phẩm) | US-29 – US-32 | 4 |
| [EP08 Quản trị tồn kho](#ep08-quản-trị-tồn-kho) | US-33 – US-34 | 2 |
| [EP09 Quản trị đơn hàng](#ep09-quản-trị-đơn-hàng) | US-35 – US-40 | 6 |
| [EP10 Nội dung, cấu hình, phân quyền](#ep10-nội-dung-cấu-hình-phân-quyền) | US-41 – US-45 | 5 |
| [EP11 SEO và tuân thủ](#ep11-seo-và-tuân-thủ) | US-46 – US-49 | 4 |
| [EP12 Tác vụ hệ thống](#ep12-tác-vụ-hệ-thống) | US-50 – US-51 | 2 |
| **Tổng** | | **51** |

---

## EP01 Duyệt và tìm kiếm

### US-01: Duyệt theo danh mục

**Là** khách, **tôi muốn** đi từ menu vào danh mục và danh mục con, **để** thu hẹp dần những sản phẩm tôi quan tâm.

Ưu tiên: **Must** · BR-CAT-01 · RULE-CAT-01, 06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Cây danh mục Nam → Giày → Chạy bộ | Mở menu | Thấy đủ các cấp, theo thứ tự admin đặt |
| 2 | Danh mục "Giày" có 2 danh mục con | Mở trang "Giày" | Thấy sản phẩm của "Giày" và mọi danh mục con, kèm tổng số kết quả |
| 3 | Danh mục đang ẩn | Mở URL của nó | Nhận trang 404 |
| 4 | Một mẫu có 3 màu đang bán | Xem trang danh mục | Mẫu hiện **một thẻ cho mỗi màu**, ghi "3 màu" |
| 5 | Sản phẩm chưa có ảnh hoặc chưa ở trạng thái Đang bán | Xem trang danh mục | Không thấy sản phẩm đó |
| 6 | Đang ở trang danh mục | Nhìn đầu trang | Thấy breadcrumb, mỗi cấp bấm được |

### US-02: Lọc sản phẩm

**Là** khách, **tôi muốn** lọc theo size, màu, khoảng giá, danh mục con, đối tượng, **để** chỉ thấy món phù hợp.

Ưu tiên: **Must** · BR-CAT-02 · RULE-CAT-09

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Trang danh mục | Chọn size "M" | Chỉ thấy màu sản phẩm có **SKU size M còn hàng** |
| 2 | Đã chọn size "M" | Chọn thêm size "L" | Thấy sản phẩm có M **hoặc** L (cùng nhóm lọc là "hoặc") |
| 3 | Đã chọn size "M" | Chọn nhóm màu "Đen" | Thấy sản phẩm có M **và** màu Đen (khác nhóm lọc là "và") |
| 4 | Bộ lọc đang áp dụng | Nhìn danh sách bộ lọc | Mỗi lựa chọn có số kết quả. Lựa chọn cho 0 kết quả bị vô hiệu |
| 5 | Có bộ lọc đang áp dụng | Bấm "Xoá tất cả" | Về danh sách không lọc |
| 6 | Đã lọc | Sao chép URL, mở ở tab mới | Thấy đúng kết quả lọc đó |
| 7 | Khoảng giá 500.000₫ – 1.000.000₫ | Áp dụng | Chỉ thấy màu có giá bán trong khoảng, tính cả hai đầu |
| 8 | Trang "Giày" | Chọn đối tượng "Nữ" và danh mục con "Chạy bộ" | Chỉ thấy giày chạy bộ dành cho Nữ hoặc Unisex |

### US-03: Sắp xếp

**Là** khách, **tôi muốn** sắp xếp danh sách, **để** xem món mới hoặc món hợp túi tiền trước.

Ưu tiên: **Must** · BR-CAT-03

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Trang danh mục | Không chọn gì | Sắp xếp mặc định "Mới nhất" theo thời điểm ra mắt |
| 2 | Trang danh mục | Chọn "Giá tăng dần" hoặc "Giá giảm dần" | Thứ tự đúng theo giá bán. Cùng giá thì theo mới nhất |
| 3 | Đang lọc | Đổi cách sắp xếp | Bộ lọc giữ nguyên |

### US-04: Tìm kiếm

**Là** khách, **tôi muốn** gõ từ khoá, **để** tìm nhanh sản phẩm khi đã biết mình cần gì.

Ưu tiên: **Must** · BR-CAT-04

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Có sản phẩm "Áo thun Chạy bộ" | Tìm "ao thun" | Thấy sản phẩm đó (không phân biệt hoa thường và dấu) |
| 2 | Có kết quả | Xem trang kết quả | Dùng được bộ lọc và sắp xếp như trang danh mục |
| 3 | Không có kết quả | Tìm "xyzabc" | Thấy thông báo không có kết quả và gợi ý danh mục phổ biến |
| 4 | Từ khoá rỗng hoặc chỉ có khoảng trắng | Bấm tìm | Không gửi tìm kiếm |
| 5 | Từ khoá dài hơn 100 ký tự | Bấm tìm | Chỉ dùng 100 ký tự đầu |
| 6 | Trang kết quả tìm kiếm | Công cụ tìm kiếm (bot) truy cập | Trang có chỉ dẫn `noindex` |

### US-05: Chia trang

**Là** khách, **tôi muốn** xem tiếp danh sách dài mà không mất chỗ đang xem, **để** duyệt thoải mái.

Ưu tiên: **Must** · BR-CAT-05

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Danh mục có 100 kết quả | Mở trang | Thấy 24 kết quả đầu và cách xem tiếp |
| 2 | Đang ở trang 3 | Mở một sản phẩm rồi bấm quay lại | Về đúng trang 3, đúng vị trí cuộn, bộ lọc giữ nguyên |
| 3 | Trang 3 | Mở URL trực tiếp | Thấy đúng kết quả trang 3 (bot đọc được từng trang) |

---

## EP02 Trang sản phẩm

### US-06: Xem chi tiết sản phẩm

**Là** khách, **tôi muốn** xem ảnh, giá, mô tả, chất liệu, **để** quyết định có mua không.

Ưu tiên: **Must** · BR-PDP-01 · RULE-CAT-04, 07

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Một màu đang bán | Mở trang | Thấy tên, giá, ảnh theo thứ tự, mô tả, chất liệu, hướng dẫn bảo quản, breadcrumb |
| 2 | Có giá so sánh 1.000.000₫, giá bán 750.000₫ | Xem giá | Thấy giá gốc gạch ngang và nhãn "-25%" |
| 3 | Sản phẩm Ngừng bán | Mở trang | Vẫn thấy thông tin, có nhãn "Ngừng bán", **không có** nút thêm vào giỏ |
| 4 | Điện thoại | Xem ảnh | Vuốt qua lại được. Máy tính: bấm phóng to được |
| 5 | Mọi ảnh | Kiểm tra | Có mô tả ảnh (alt) |

### US-07: Chuyển màu

**Là** khách, **tôi muốn** xem các màu khác của cùng mẫu, **để** chọn màu ưng ý.

Ưu tiên: **Must** · BR-PDP-02

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Mẫu có 3 màu đang bán | Mở trang một màu | Thấy ô chọn 3 màu, màu hiện tại được đánh dấu |
| 2 | Đang xem màu Đen | Chọn màu Trắng | Chuyển sang URL của màu Trắng, ảnh, giá, size theo màu Trắng |
| 3 | Một màu đã ngừng bán | Xem ô chọn màu | Màu đó không xuất hiện |

### US-08: Chọn size và xem tình trạng

**Là** khách, **tôi muốn** biết size nào còn, **để** không chọn phải size đã hết.

Ưu tiên: **Must** · BR-PDP-03 · RULE-INV-07

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Màu có size S, M, L; L hết hàng | Mở trang | S, M chọn được; L hiện bị gạch và không chọn được |
| 2 | Size M còn 2 (≤ `CFG-INV-LOW-STOCK`) | Chọn M | Thấy nhãn "Sắp hết" |
| 3 | Chưa chọn size | Bấm "Thêm vào giỏ" | Không thêm, báo "Vui lòng chọn size", focus vào chỗ chọn size |
| 4 | Mọi size đều hết | Mở trang | Nút thêm vào giỏ đổi thành "Hết hàng" và bị vô hiệu |

### US-09: Xem bảng size

**Là** khách, **tôi muốn** xem bảng size, **để** chọn đúng size.

Ưu tiên: **Should** · BR-PDP-04

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Sản phẩm có gắn bảng size | Bấm "Hướng dẫn chọn size" | Mở bảng size trong hộp thoại, đóng được bằng phím Esc |
| 2 | Sản phẩm chưa gắn bảng size | Mở trang | Không hiện link bảng size |

---

## EP03 Giỏ hàng

### US-10: Thêm vào giỏ

**Là** khách, **tôi muốn** thêm sản phẩm vào giỏ, **để** mua sau khi chọn xong.

Ưu tiên: **Must** · BR-CART-01 · RULE-INV-02, RULE-CART-01, 02

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Chọn size M, khả dụng 10 | Bấm thêm vào giỏ | Giỏ có 1 × size M. Hiện xác nhận ngắn, biểu tượng giỏ tăng số lượng. **Tồn kho khả dụng không đổi** |
| 2 | Giỏ đã có 5 × size M (bằng `CFG-CART-MAX-QTY-PER-SKU`) | Thêm 1 nữa | Không thêm, báo đã đạt giới hạn 5 |
| 3 | Giỏ có 2 × size M, khả dụng 2 | Thêm 1 nữa | Không thêm, báo chỉ còn 2 |
| 4 | Giỏ đã có 20 dòng | Thêm SKU mới | Không thêm, báo giỏ đã đầy |
| 5 | Khách vãng lai, chưa có giỏ | Thêm sản phẩm lần đầu | Hệ thống tạo giỏ mới gắn với trình duyệt đó |

### US-11: Sửa giỏ

**Là** khách, **tôi muốn** đổi số lượng hoặc xoá món, **để** giỏ đúng ý tôi.

Ưu tiên: **Must** · BR-CART-02

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Một dòng số lượng 2 | Đổi thành 3 | Số lượng, thành tiền, tạm tính cập nhật |
| 2 | Một dòng | Bấm xoá | Dòng biến mất. Có thể hoàn tác trong vài giây |
| 3 | Giỏ trống | Mở giỏ | Thấy thông báo giỏ trống và nút tiếp tục mua sắm |
| 4 | Một dòng | Đổi số lượng vượt khả dụng hoặc vượt giới hạn | Bị chặn với thông báo tương ứng như US-10 |

### US-12: Giỏ luôn cập nhật

**Là** khách, **tôi muốn** thấy giá và tình trạng hàng đúng thời điểm hiện tại, **để** không bất ngờ khi thanh toán.

Ưu tiên: **Must** · BR-CART-03 · RULE-CART-04, 05

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Thêm món giá 500.000₫, sau đó admin đổi giá thành 450.000₫ | Mở giỏ | Thấy 450.000₫ kèm thông báo "Giá đã thay đổi" |
| 2 | Món trong giỏ đã hết hàng | Mở giỏ | Dòng bị đánh dấu "Hết hàng", nút thanh toán bị vô hiệu kèm lý do |
| 3 | Giỏ có 3 × size M, khả dụng còn 1 | Mở giỏ | Báo "Chỉ còn 1", chặn thanh toán đến khi khách giảm số lượng |
| 4 | Món đã ngừng bán | Mở giỏ | Dòng bị đánh dấu "Ngừng bán", chặn thanh toán |

### US-13: Gộp giỏ khi đăng nhập

**Là** khách, **tôi muốn** giữ những món đã chọn khi đăng nhập, **để** không phải chọn lại.

Ưu tiên: **Should** · BR-CART-04 · RULE-CART-06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Giỏ khách vãng lai có A × 1; giỏ tài khoản có B × 1 | Đăng nhập | Giỏ có A × 1 và B × 1 |
| 2 | Giỏ khách có A × 4; giỏ tài khoản có A × 3 | Đăng nhập | A có số lượng 5 (cắt theo giới hạn), kèm thông báo |
| 3 | Đã gộp | Đăng xuất | Trình duyệt có giỏ trống. Giỏ tài khoản vẫn còn khi đăng nhập lại |

---

## EP04 Checkout và thanh toán

### US-14: Checkout không cần tài khoản

**Là** khách vãng lai, **tôi muốn** đặt hàng chỉ với thông tin giao hàng, **để** mua nhanh.

Ưu tiên: **Must** · BR-CHK-01 · RULE-CHK-01, 02, 03, 09

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Giỏ hợp lệ | Bấm thanh toán | Vào trang checkout, có lựa chọn đăng nhập nhưng **không bắt buộc** |
| 2 | Trang checkout | Chọn tỉnh/thành phố | Danh sách phường/xã chỉ gồm các đơn vị thuộc tỉnh đó |
| 3 | Bỏ trống trường bắt buộc hoặc nhập sai định dạng | Bấm tiếp tục | Báo lỗi ngay tại trường đó, focus vào lỗi đầu tiên |
| 4 | Số điện thoại "0912 345 678" | Lưu | Chấp nhận, lưu dưới dạng chuẩn hoá |
| 5 | Chưa tick đồng ý điều khoản | Bấm đặt hàng | Không đặt được, báo cần đồng ý |
| 6 | Đã điền một nửa | Tải lại trang | Thông tin đã điền vẫn còn trên trình duyệt đó. Đặt hàng xong thì bản lưu tạm này bị xoá |

### US-15: Dùng địa chỉ đã lưu

**Là** khách hàng đã đăng nhập, **tôi muốn** chọn địa chỉ có sẵn, **để** không phải nhập lại.

Ưu tiên: **Should** · BR-CHK-02

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Có 2 địa chỉ, một mặc định | Vào checkout | Địa chỉ mặc định được chọn sẵn, email lấy từ tài khoản |
| 2 | Đang checkout | Nhập địa chỉ mới và tick "Lưu địa chỉ" | Đặt xong thì địa chỉ được thêm vào sổ |

### US-16: Xem phí và tổng tiền

**Là** khách, **tôi muốn** thấy rõ mọi khoản phải trả, **để** không bị bất ngờ.

Ưu tiên: **Must** · BR-CHK-03 · RULE-CHK-04, 05, 06, 07

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Tạm tính 600.000₫ | Xem tóm tắt | Phí ship 30.000₫, tổng 630.000₫ |
| 2 | Tạm tính 1.000.000₫ | Xem tóm tắt | Phí ship "Miễn phí", tổng 1.000.000₫ |
| 3 | Tạm tính 950.000₫ | Xem tóm tắt | Thấy gợi ý "Mua thêm 50.000₫ để được miễn phí giao hàng" |
| 4 | Khách đang thấy tổng 630.000₫, admin vừa tăng giá | Bấm đặt hàng | **Không tạo đơn**, hiển thị tổng mới và yêu cầu xác nhận lại |

### US-17: Thanh toán khi nhận hàng (COD)

**Là** khách, **tôi muốn** trả tiền khi nhận hàng, **để** yên tâm khi mua lần đầu.

Ưu tiên: **Must** · BR-CHK-04 · RULE-PAY-02, RULE-INV-03

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Tổng 630.000₫, đủ hàng | Chọn COD, đặt hàng | Tạo đơn `PLACED`, giữ hàng, chuyển sang trang xác nhận |
| 2 | Tổng 5.200.000₫ (> `CFG-PAY-COD-MAX`) | Xem phương thức | COD bị vô hiệu, ghi rõ giới hạn 5.000.000₫ |
| 3 | Một món vừa hết hàng | Đặt hàng | **Không tạo đơn**, báo món nào thiếu, quay về giỏ. Không có món nào bị giữ |

### US-18: Thanh toán online

**Là** khách, **tôi muốn** thanh toán online, **để** không phải chuẩn bị tiền mặt.

Ưu tiên: **Must** · BR-CHK-05 · RULE-PAY-01, 03, 04, 05, 07, 09

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đủ hàng | Chọn thanh toán online, đặt hàng | Tạo đơn `AWAITING_PAYMENT`, giữ hàng, chuyển sang trang của cổng |
| 2 | Đang ở cổng | Thanh toán thành công, cổng báo về hệ thống | Đơn sang `PLACED`, thanh toán `SUCCEEDED`, khách thấy trang xác nhận |
| 3 | Đang ở cổng | Khách huỷ hoặc thanh toán thất bại | Đơn vẫn `AWAITING_PAYMENT`. Trang quay về có nút "Thử lại" và thời gian còn lại |
| 4 | Trình duyệt quay về với tham số "thành công" nhưng cổng **chưa** báo trực tiếp | Hiển thị trang | Trang ghi "Đang xác nhận thanh toán" và tự cập nhật. Đơn **chưa** sang `PLACED` |
| 5 | Cổng báo thành công với số tiền khác tổng đơn | Hệ thống nhận | Không ghi nhận thành công, đánh dấu cần kiểm tra |
| 6 | Thông báo từ cổng sai chữ ký | Hệ thống nhận | Từ chối, ghi log, không đổi trạng thái |

### US-19: Không tạo đơn trùng

**Là** khách, **tôi muốn** bấm đặt hàng một lần chỉ ra một đơn, **để** không bị giao và tính tiền hai lần.

Ưu tiên: **Must** · BR-CHK-06, BR-ORD-01 · RULE-CHK-08, RULE-INV-04

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Trang checkout | Bấm đặt hàng 2 lần liên tiếp | Chỉ có 1 đơn. Nút bị khoá sau lần bấm đầu |
| 2 | Yêu cầu đặt hàng đã được xử lý nhưng mạng mất trước khi trình duyệt nhận phản hồi | Trình duyệt gửi lại cùng yêu cầu | Nhận lại **đúng đơn đã tạo**, không tạo đơn mới |
| 3 | Size M còn khả dụng 10 | 1.000 yêu cầu đặt 1 món đến cùng lúc | **Đúng 10 đơn** thành công, 990 yêu cầu nhận thông báo hết hàng. Khả dụng = 0, không âm |

### US-20: Trang xác nhận đơn

**Là** khách, **tôi muốn** thấy rõ đơn đã đặt thành công, **để** yên tâm.

Ưu tiên: **Must** · BR-CHK-07 · RULE-CHK-10

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Vừa đặt xong | Xem trang | Thấy mã đơn, sản phẩm, tổng tiền, địa chỉ, phương thức thanh toán, thời gian giao dự kiến |
| 2 | Khách vãng lai | Xem trang | Có gợi ý tạo tài khoản bằng email vừa dùng |
| 3 | Đặt xong | Giỏ hàng | Các món đã đặt được xoá khỏi giỏ |
| 4 | Trang xác nhận | Người khác mở URL đó ở trình duyệt khác | Không thấy thông tin đơn |

---

## EP05 Sau khi mua

### US-21: Email thông báo

**Là** khách, **tôi muốn** nhận email ở các mốc chính, **để** theo dõi đơn mà không cần vào web.

Ưu tiên: **Must** · BR-ORD-04 · BRD mục 8.10

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn sang `PLACED` | | Khách nhận đúng 1 email xác nhận đơn |
| 2 | Dịch vụ email lỗi lúc đơn được tạo | Dịch vụ email hoạt động lại | Email vẫn được gửi, đơn không bị ảnh hưởng |
| 3 | Sự kiện bị hệ thống xử lý 2 lần | | Khách vẫn chỉ nhận 1 email |
| 4 | Đơn sang `SHIPPED`, `DELIVERED`, `CANCELLED`, hoàn tiền thành công | | Khách nhận email tương ứng |

### US-22: Tra cứu đơn

**Là** khách vãng lai, **tôi muốn** tra cứu đơn bằng mã đơn và email, **để** biết đơn đang ở đâu.

Ưu tiên: **Must** · BR-ORD-05 · RULE-ORD-10, NFR-SEC-03

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Mã đơn và email đúng | Tra cứu | Thấy trạng thái, lịch sử trạng thái, sản phẩm, tổng, mã vận đơn nếu có |
| 2 | Mã đúng, email sai (hoặc ngược lại) | Tra cứu | Báo "Không tìm thấy đơn hàng", không nói trường nào sai |
| 3 | Đã tra cứu sai nhiều lần liên tiếp | Tra cứu tiếp | Bị giới hạn tạm thời |
| 4 | Email "ABC@Mail.com" khi đặt | Tra cứu bằng "abc@mail.com" | Tìm thấy |

### US-23: Khách tự huỷ đơn

**Là** khách, **tôi muốn** tự huỷ đơn khi đổi ý, **để** không phải liên hệ shop.

Ưu tiên: **Should** · BR-ORD-06 · RULE-ORD-04, 06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn COD ở `PLACED` | Khách huỷ, chọn lý do | Đơn `CANCELLED`, hàng trả về khả dụng, khách nhận email |
| 2 | Đơn online đã thanh toán, ở `PLACED` | Khách huỷ | Đơn `CANCELLED`, thanh toán `REFUND_PENDING`, khách thấy thông báo về hoàn tiền |
| 3 | Đơn ở `CONFIRMED` trở đi | Xem đơn | Không có nút huỷ, có hướng dẫn liên hệ |
| 4 | Nhân viên vừa xác nhận đơn cùng lúc khách bấm huỷ | | Chỉ một thao tác thành công. Thao tác còn lại báo trạng thái đã thay đổi |
| 5 | Đơn `AWAITING_PAYMENT` | Khách huỷ | Đơn `CANCELLED`, nhả hàng. Nếu sau đó cổng vẫn báo thanh toán thành công thì tự hoàn tiền (không khôi phục đơn) |

---

## EP06 Tài khoản

### US-24: Đăng ký và xác thực email

**Là** khách, **tôi muốn** tạo tài khoản, **để** lưu địa chỉ và xem lịch sử đơn.

Ưu tiên: **Must** · BR-ACC-01 · RULE-ACC-01, 02, 04, 06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Email chưa dùng, mật khẩu hợp lệ | Đăng ký | Tạo tài khoản, gửi email xác thực, hiển thị thông báo "Kiểm tra hộp thư". **Không** tự đăng nhập (tránh lộ email nào đã có tài khoản, xem #2) |
| 2 | Email **đã** có tài khoản | Đăng ký | Hiển thị **cùng thông báo** như trường hợp 1. Email gửi tới hộp thư đó nhắc rằng đã có tài khoản |
| 3 | Mật khẩu "12345678" (nằm trong danh sách phổ biến) | Đăng ký | Bị từ chối, giải thích lý do |
| 4 | Link xác thực trong vòng 24 giờ | Bấm link | Email được xác thực |
| 5 | Link quá 24 giờ | Bấm link | Báo hết hạn, có nút gửi lại |

### US-25: Đăng nhập và đăng xuất

**Là** khách hàng, **tôi muốn** đăng nhập an toàn, **để** dùng tài khoản của mình.

Ưu tiên: **Must** · BR-ACC-02 · RULE-ACC-05

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Thông tin đúng | Đăng nhập | Vào được, quay lại trang đang xem trước đó |
| 2 | Sai email hoặc mật khẩu | Đăng nhập | Báo chung "Email hoặc mật khẩu không đúng" |
| 3 | Đã sai 5 lần trong 15 phút | Đăng nhập lần 6, kể cả đúng mật khẩu | Bị tạm khoá 15 phút, báo thời gian chờ |
| 4 | Đang đăng nhập | Đăng xuất | Phiên kết thúc, quay lại các trang tài khoản thì bị yêu cầu đăng nhập |

### US-26: Quên mật khẩu

**Là** khách hàng, **tôi muốn** đặt lại mật khẩu qua email, **để** lấy lại tài khoản.

Ưu tiên: **Must** · BR-ACC-03 · RULE-ACC-04, 06, 08

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Bất kỳ email nào | Yêu cầu đặt lại | Luôn báo "Nếu email tồn tại, bạn sẽ nhận được hướng dẫn" |
| 2 | Link trong 30 phút, chưa dùng | Đặt mật khẩu mới | Thành công, mọi phiên đăng nhập khác bị đăng xuất, nhận email thông báo |
| 3 | Link đã dùng hoặc quá 30 phút | Mở link | Báo không hợp lệ |

### US-27: Hồ sơ và sổ địa chỉ

**Là** khách hàng, **tôi muốn** quản lý thông tin và địa chỉ, **để** checkout nhanh hơn.

Ưu tiên: **Should** · BR-ACC-04 · RULE-ACC-09

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Trang tài khoản | Sửa họ tên, số điện thoại | Lưu thành công |
| 2 | Sổ có 10 địa chỉ | Thêm địa chỉ mới | Bị chặn, báo đã đạt tối đa |
| 3 | Có 2 địa chỉ | Đặt địa chỉ B làm mặc định | B là mặc định, A không còn mặc định |
| 4 | Một địa chỉ đã dùng cho đơn cũ | Sửa hoặc xoá địa chỉ đó | Đơn cũ **không** thay đổi |
| 5 | Đang đăng nhập | Đổi mật khẩu (phải nhập mật khẩu cũ) | Thành công, các phiên khác bị đăng xuất |

### US-28: Lịch sử đơn

**Là** khách hàng, **tôi muốn** xem các đơn đã đặt, **để** theo dõi và mua lại.

Ưu tiên: **Should** · BR-ACC-05 · RULE-ACC-03, 07

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Có 3 đơn | Mở lịch sử | Thấy 3 đơn, mới nhất trước, có mã, ngày, tổng, trạng thái |
| 2 | Trước khi đăng ký đã đặt 1 đơn bằng email này, và email **đã xác thực** | Mở lịch sử | Thấy cả đơn đó |
| 3 | Email **chưa xác thực** | Mở lịch sử | Chỉ thấy đơn đặt khi đã đăng nhập, kèm nhắc xác thực email |
| 4 | Mở chi tiết đơn của **người khác** bằng cách sửa URL | | Nhận 404 |

---

## EP07 Quản trị sản phẩm

### US-29: Quản lý danh mục

**Là** quản lý sản phẩm, **tôi muốn** tạo và sắp xếp cây danh mục, **để** khách dễ tìm hàng.

Ưu tiên: **Must** · BR-ADM-01 · RULE-ADM-05, 06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Tạo danh mục con dưới "Nam" | Danh mục mới xuất hiện trong menu theo thứ tự đã đặt |
| 2 | Slug trùng với danh mục khác cùng cấp | Lưu | Báo lỗi trùng |
| 3 | Đổi slug "giay-chay" thành "giay-chay-bo" | Lưu | URL cũ chuyển hướng vĩnh viễn (301/308) sang URL mới |
| 4 | Danh mục có sản phẩm | Xoá | Không cho xoá, gợi ý ẩn |
| 5 | | Đặt danh mục A làm con của chính con của A | Bị chặn (không cho tạo vòng) |

### US-30: Tạo và sửa sản phẩm

**Là** quản lý sản phẩm, **tôi muốn** nhập mẫu, màu, size, ảnh, giá, **để** bán sản phẩm mới.

Ưu tiên: **Must** · BR-ADM-02 · RULE-CAT-01 – 05, 08

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Tạo mẫu, 2 màu, mỗi màu 4 size | Có 8 SKU với mã duy nhất, tồn kho ban đầu 0 |
| 2 | Giá so sánh ≤ giá bán | Lưu | Báo lỗi |
| 3 | Tải ảnh lên | Lưu | Ảnh được tối ưu kích thước, sắp xếp được bằng kéo thả, bắt buộc nhập mô tả ảnh |
| 4 | Sửa giá một màu | Lưu | Trang khách hiển thị giá mới. Đơn cũ giữ giá cũ |
| 5 | Hai người cùng sửa một sản phẩm | Người thứ hai lưu | Bị chặn, báo dữ liệu đã thay đổi, cho xem bản mới nhất |

### US-31: Trạng thái hiển thị

**Là** quản lý sản phẩm, **tôi muốn** đặt sản phẩm là Nháp, Đang bán hoặc Ngừng bán, **để** kiểm soát cái khách thấy.

Ưu tiên: **Must** · BR-ADM-03 · RULE-CAT-06, 07

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Sản phẩm Nháp | Khách mở URL | Nhận 404 |
| 2 | Sản phẩm chưa có ảnh | Chuyển sang Đang bán | Bị chặn, báo thiếu ảnh |
| 3 | Sản phẩm Đang bán | Chuyển sang Ngừng bán | Biến mất khỏi danh mục và tìm kiếm, trang vẫn mở được theo US-06 #3 |
| 4 | Sản phẩm đang có trong giỏ của khách | Chuyển sang Ngừng bán | Giỏ hiển thị theo US-12 #4 |

### US-32: Quản lý bảng size

**Là** quản lý sản phẩm, **tôi muốn** tạo bảng size và gắn vào sản phẩm, **để** khách chọn đúng size.

Ưu tiên: **Should** · BR-ADM-04

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Tạo bảng size với cột và hàng tuỳ ý | Lưu được, xem trước được |
| 2 | Bảng size đang gắn vào sản phẩm | Xoá | Không cho xoá |

---

## EP08 Quản trị tồn kho

### US-33: Điều chỉnh tồn kho

**Là** quản lý sản phẩm, **tôi muốn** nhập hàng hoặc chỉnh số lượng, **để** tồn kho khớp với thực tế.

Ưu tiên: **Must** · BR-ADM-05 · RULE-INV-01, 05, 06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | SKU tồn thực 10, đang giữ 2 | Nhập thêm 5, lý do "Nhập hàng" | Tồn thực 15, khả dụng 13, có bản ghi biến động |
| 2 | SKU tồn thực 10, đang giữ 4 | Đặt tồn thực thành 3 | Bị chặn: không được nhỏ hơn số đang giữ |
| 3 | | Điều chỉnh không chọn lý do | Bị chặn |
| 4 | Khách đang đặt hàng SKU đó đúng lúc admin chỉnh | | Cả hai thao tác cho kết quả đúng, không mất cập nhật nào |
| 5 | *(Should)* | Nhập tồn kho hàng loạt bằng file CSV (mã SKU, số lượng, lý do) | Xem trước thay đổi, xác nhận mới áp dụng. Dòng lỗi được liệt kê, không áp dụng dòng lỗi |

### US-34: Xem lịch sử tồn kho

**Là** quản lý sản phẩm, **tôi muốn** xem mọi biến động của một SKU, **để** giải thích chênh lệch.

Ưu tiên: **Must** · BR-ADM-05 · RULE-INV-05

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | SKU có biến động | Mở lịch sử | Thấy thời điểm, loại, số lượng, tồn sau thay đổi, người hoặc mã đơn, lý do |
| 2 | | Lọc theo khoảng ngày, loại | Kết quả đúng |

---

## EP09 Quản trị đơn hàng

### US-35: Danh sách và tìm đơn

**Là** nhân viên xử lý đơn, **tôi muốn** lọc và tìm đơn, **để** biết việc cần làm.

Ưu tiên: **Must** · BR-ADM-06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Lọc theo trạng thái, phương thức thanh toán, khoảng ngày | Kết quả đúng, có tổng số |
| 2 | | Tìm theo mã đơn, email, số điện thoại | Tìm thấy |
| 3 | Mở chi tiết đơn | | Thấy khách, địa chỉ, dòng đơn, tiền, các lần thanh toán, lịch sử trạng thái, ghi chú nội bộ |
| 4 | | Thêm ghi chú nội bộ | Lưu kèm người và thời điểm. Khách không thấy |

### US-36: Xác nhận đơn

**Là** nhân viên xử lý đơn, **tôi muốn** xác nhận đơn, **để** bắt đầu chuẩn bị hàng.

Ưu tiên: **Must** · BR-ADM-06 · RULE-ORD-03

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn `PLACED` | Xác nhận | Đơn `CONFIRMED`, lịch sử ghi người xác nhận |
| 2 | Đơn `AWAITING_PAYMENT` | Xem đơn | Không có nút xác nhận |
| 3 | | Chọn nhiều đơn `PLACED`, xác nhận hàng loạt | Đơn hợp lệ được xác nhận, đơn không hợp lệ được liệt kê kèm lý do |

### US-37: Cập nhật giao hàng

**Là** nhân viên xử lý đơn, **tôi muốn** ghi nhận gửi hàng và giao xong, **để** khách theo dõi được.

Ưu tiên: **Must** · BR-ADM-06 · RULE-ORD-07, 09

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn `CONFIRMED` | Nhập hãng và mã vận đơn, đánh dấu đã gửi | Đơn `SHIPPED`, **trừ tồn kho thực**, khách nhận email |
| 2 | Không nhập mã vận đơn | Đánh dấu đã gửi | Bị chặn |
| 3 | Đơn COD `SHIPPED` | Đánh dấu đã giao | Đơn `DELIVERED`, ghi nhận đã thu tiền |

### US-38: Nhân viên huỷ đơn

**Là** nhân viên xử lý đơn, **tôi muốn** huỷ đơn khi cần, **để** xử lý trường hợp khách yêu cầu hoặc đơn có vấn đề.

Ưu tiên: **Must** · BR-ADM-06 · RULE-ORD-05, 06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn `PLACED` hoặc `CONFIRMED` | Huỷ, chọn lý do | Đơn `CANCELLED`, nhả hàng đang giữ, khách nhận email |
| 2 | Đơn đã thanh toán online | Huỷ | Như trên, và thanh toán sang `REFUND_PENDING` |
| 3 | Đơn `SHIPPED` | Xem đơn | Không có nút huỷ. Dùng luồng giao thất bại (US-39) |

### US-39: Giao thất bại và nhận lại hàng

**Là** nhân viên xử lý đơn, **tôi muốn** ghi nhận giao thất bại và hàng hoàn về, **để** tồn kho đúng.

Ưu tiên: **Must** · BR-ADM-06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn `SHIPPED` | Đánh dấu giao thất bại, chọn lý do | Đơn `DELIVERY_FAILED` |
| 2 | Đơn `DELIVERY_FAILED` | Xác nhận đã nhận lại hàng | Đơn `RETURNED`, cộng lại tồn kho thực, có bản ghi biến động |
| 3 | Đơn `RETURNED` đã thanh toán online | | Thanh toán sang `REFUND_PENDING` |

### US-40: Hoàn tiền

**Là** nhân viên xử lý đơn, **tôi muốn** hoàn tiền cho đơn online bị huỷ hoặc bị hoàn về, **để** khách nhận lại tiền.

Ưu tiên: **Must** · BR-ADM-07 · RULE-ORD-06, RULE-PAY-08, 10

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Thanh toán `REFUND_PENDING` | Hệ thống gửi yêu cầu hoàn qua cổng, cổng chấp nhận | `REFUNDED`, khách nhận email |
| 2 | Cổng từ chối hoàn | | `REFUND_FAILED`, đơn hiện trong danh sách cần xử lý |
| 3 | `REFUND_FAILED` | Nhân viên hoàn thủ công, nhập mã giao dịch và ghi chú | `REFUNDED`, lưu người thực hiện |
| 4 | Yêu cầu hoàn bị gửi 2 lần | | Khách chỉ được hoàn **một lần** |

---

## EP10 Nội dung, cấu hình, phân quyền

### US-41: Banner trang chủ

**Là** quản lý sản phẩm, **tôi muốn** đổi banner trang chủ, **để** chạy chiến dịch mà không cần dev.

Ưu tiên: **Must** · BR-ADM-08

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Tạo banner với ảnh máy tính, ảnh điện thoại, tiêu đề, link, thời gian hiển thị | Banner chỉ hiện trong khoảng thời gian đó |
| 2 | Nhiều banner | Kéo thả đổi thứ tự | Trang chủ hiển thị đúng thứ tự |
| 3 | Vừa lưu banner | Mở trang chủ | Thay đổi hiện trong vòng **1 phút** |

### US-42: Trang tĩnh

**Là** quản lý sản phẩm, **tôi muốn** soạn các trang chính sách, giới thiệu, FAQ, **để** khách đọc được thông tin.

Ưu tiên: **Must** · BR-ADM-08

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Soạn nội dung có tiêu đề, danh sách, link, ảnh | Hiển thị đúng định dạng trên trang khách |
| 2 | Nội dung có mã script | Lưu | Script bị loại bỏ |
| 3 | Trang ở trạng thái Nháp | Khách mở URL | Nhận 404 |

### US-43: Cấu hình quy tắc

**Là** quản trị viên, **tôi muốn** chỉnh các giá trị nghiệp vụ, **để** đổi chính sách mà không cần dev.

Ưu tiên: **Must** · BR-ADM-09 · BRD mục 8

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Mở trang cấu hình | Thấy mọi `CFG-` trong BRD, kèm mô tả và giá trị mặc định |
| 2 | | Đổi `CFG-SHIP-FREE-THRESHOLD` thành 800.000₫ | Đơn đặt sau đó dùng ngưỡng mới. Đơn cũ không đổi |
| 3 | | Nhập giá trị sai kiểu hoặc âm | Bị chặn |
| 4 | | Lưu thay đổi | Có bản ghi trong nhật ký thao tác với giá trị cũ và mới |

### US-44: Tài khoản quản trị và vai trò

**Là** quản trị viên, **tôi muốn** tạo tài khoản quản trị và gán vai trò, **để** mỗi người chỉ làm đúng phần việc.

Ưu tiên: **Must** · BR-ADM-10 · RULE-ADM-01, 02, 03, BRD mục 8.9

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | | Mời một email với vai trò Nhân viên xử lý đơn | Người đó nhận email, đặt mật khẩu, **bắt buộc** cài xác thực hai lớp |
| 2 | Tài khoản Nhân viên xử lý đơn | Gọi thẳng API sửa sản phẩm | Bị từ chối (403) |
| 3 | Chỉ còn 1 Quản trị viên | Khoá hoặc bỏ vai trò của người đó | Bị chặn |
| 4 | | Khoá một tài khoản quản trị | Mọi phiên của tài khoản đó kết thúc ngay |

### US-45: Nhật ký thao tác

**Là** quản trị viên, **tôi muốn** xem ai đã thay đổi gì, **để** truy lại khi có sai sót.

Ưu tiên: **Must** · BR-ADM-11 · RULE-ADM-04

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Một thao tác thay đổi dữ liệu trên trang quản trị | | Có bản ghi: người, thời điểm, hành động, đối tượng, giá trị trước và sau |
| 2 | | Lọc theo người, loại đối tượng, khoảng ngày | Kết quả đúng |
| 3 | | Tìm cách sửa hoặc xoá bản ghi | Không có chức năng nào cho phép |

---

## EP11 SEO và tuân thủ

### US-46: URL thân thiện

**Là** chủ shop, **tôi muốn** URL dễ đọc và không bị gãy, **để** tốt cho SEO và cho khách chia sẻ link.

Ưu tiên: **Must** · BR-SEO-01 · RULE-ADM-06

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Sản phẩm "Áo thun Chạy bộ", màu Đen | Xem URL | Dạng `/san-pham/ao-thun-chay-bo-den-<mã>` (tiếng Việt không dấu, chữ thường) |
| 2 | Đổi tên sản phẩm | Mở URL cũ | Chuyển hướng vĩnh viễn (301/308) sang URL mới |
| 3 | URL có bộ lọc | Xem mã trang | Có thẻ canonical đúng |

### US-47: Metadata, sitemap, dữ liệu có cấu trúc

**Là** chủ shop, **tôi muốn** công cụ tìm kiếm hiểu đúng trang, **để** sản phẩm hiện tốt trên kết quả tìm kiếm.

Ưu tiên: **Must** · BR-SEO-02 · NFR-SEO-01

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Trang sản phẩm | Xem mã trang | Có title, description, ảnh Open Graph, dữ liệu có cấu trúc `Product` với giá, tình trạng hàng |
| 2 | Trang danh mục | Xem mã trang | Có title, description và `BreadcrumbList` |
| 3 | | Mở `/sitemap.xml` | Có mọi trang danh mục, sản phẩm, trang tĩnh đang hiển thị |
| 4 | | Mở `/robots.txt` | Chặn giỏ hàng, checkout, tài khoản, trang quản trị, trang tìm kiếm |
| 5 | Trang sản phẩm | Kiểm tra bằng công cụ kiểm tra kết quả nhiều định dạng của Google | Không có lỗi |

### US-48: Đồng ý cookie

**Là** khách, **tôi muốn** chọn có cho phép cookie theo dõi hay không, **để** kiểm soát quyền riêng tư.

Ưu tiên: **Must** · BR-CMP-01 · NFR-PRI-02

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Lần đầu vào web | | Thấy thông báo có "Chấp nhận tất cả", "Từ chối tất cả", "Tuỳ chỉnh" với độ nổi bật ngang nhau |
| 2 | Chưa chọn hoặc đã từ chối | | Không có mã theo dõi nào chạy |
| 3 | Đã chọn | Mở chân trang, bấm "Cài đặt cookie" | Đổi lại được lựa chọn |

### US-49: Đo lường

**Là** chủ shop, **tôi muốn** biết khách đến từ đâu và rơi rụng ở bước nào, **để** cải thiện.

Ưu tiên: **Should** · BR-CMP-02

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Khách đã đồng ý | Xem danh mục, xem sản phẩm, thêm giỏ, bắt đầu checkout, đặt hàng | Mỗi bước gửi một sự kiện đo lường |
| 2 | Link có tham số UTM | Khách đặt hàng | Nguồn được ghi nhận |
| 3 | | | Sự kiện đo lường **không chứa** email, số điện thoại, địa chỉ |

---

## EP12 Tác vụ hệ thống

### US-50: Tự huỷ đơn quá hạn thanh toán

**Là** chủ shop, **tôi muốn** đơn không thanh toán bị huỷ tự động, **để** hàng không bị giữ mãi.

Ưu tiên: **Must** · BR-ORD-02 · RULE-PAY-03

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn `AWAITING_PAYMENT` tạo lúc 10:00 | 10:15 trôi qua mà chưa thanh toán | Trong vòng 1 phút sau đó, đơn `CANCELLED` với lý do "Quá hạn thanh toán", hàng trả về khả dụng, thanh toán `EXPIRED` |
| 2 | Tác vụ huỷ chạy cùng lúc cổng báo thanh toán thành công | | Chỉ một kết quả được áp dụng, kết quả cuối cùng nhất quán theo US-51 |
| 3 | Tác vụ huỷ bị chạy lại | | Không nhả hàng hai lần |

### US-51: Xử lý thanh toán đến muộn

**Là** khách, **tôi muốn** không bị mất tiền khi thanh toán xong đúng lúc đơn vừa hết hạn, **để** tin tưởng shop.

Ưu tiên: **Must** · BR-ORD-03 · RULE-PAY-06, 08, 10

| # | Cho trước | Khi | Thì |
|---|---|---|---|
| 1 | Đơn đã huỷ vì quá hạn, các SKU vẫn đủ khả dụng | Cổng báo thanh toán thành công | Giữ lại hàng, đơn về `PLACED`, khách nhận email xác nhận |
| 2 | Đơn đã huỷ vì quá hạn, một SKU không còn đủ | Cổng báo thanh toán thành công | Đơn vẫn `CANCELLED`, thanh toán `SUCCEEDED` → `REFUND_PENDING`, tự hoàn tiền, khách nhận email giải thích |
| 3 | Cổng gửi cùng một thông báo thành công 3 lần | | Chỉ xử lý một lần |
| 4 | Thông báo "thất bại" đến **sau** thông báo "thành công" của cùng giao dịch | | Kết quả vẫn là thành công |
| 5 | Khách mở 2 tab và thanh toán thành công cả 2 lần cho cùng một đơn | Lần thành công thứ hai được cổng báo về | Đơn chỉ ghi nhận lần đầu. Lần thứ hai tự chuyển sang hoàn tiền, khách nhận email giải thích |
