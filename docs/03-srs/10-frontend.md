# 10. Frontend: Storefront và Admin

User story: phần giao diện của US-01 – US-49 · NFR: PERF-03, A11Y-01, UX-01, UX-02, COMP-01, LOC-01, SEO-01, PRI-02 · ADR: [ADR-008](../02-architecture/adr/ADR-008-frontend-nextjs.md)

## 1. Chung

| Chủ đề | Quy ước |
|---|---|
| Khung | Next.js App Router, React, TypeScript `strict`, Tailwind CSS |
| Gọi API từ trình duyệt | `fetch` cùng origin, `credentials: 'same-origin'`, header `X-XSRF-TOKEN` cho request sửa dữ liệu (SRS-GEN-07). TanStack Query cho cache phía trình duyệt |
| Gọi API khi render phía máy chủ | Chỉ API công khai không cần phiên, qua `BACKEND_INTERNAL_URL`. **Không** chuyển tiếp cookie của khách khi render trang có cache |
| Kiểu dữ liệu | Sinh từ `api/openapi.yaml` vào `packages/api-client`. Không tự viết kiểu cho response |
| Lỗi API | Hiển thị theo `code` (01-quy-uoc-chung mục 3.1). Có bảng ánh xạ mã → câu tiếng Việt trong `packages/ui` |
| Định dạng | Tiền `1.250.000₫` (`Intl.NumberFormat('vi-VN')` + `₫`), ngày giờ `25/11/2026 14:05` theo `Asia/Ho_Chi_Minh` (NFR-LOC-01) |
| Ảnh | `next/image` với loader trỏ tới lưu trữ ảnh (sau này là CDN). Ảnh đầu tiên trên trang sản phẩm và banner đầu `priority`. Mọi ảnh có `alt` (US-06 #5) |

**SRS-FE-01. Trạng thái màn hình** (NFR-UX-02). Mọi khối dữ liệu có đủ: đang tải (khung xương, không nhảy bố cục), lỗi (thông báo + nút thử lại), rỗng (thông báo + hành động tiếp theo).

**SRS-FE-02. Truy cập** (NFR-A11Y-01, WCAG 2.2 AA):

- Dùng được hoàn toàn bằng bàn phím, có viền focus rõ, thứ tự focus hợp lý.
- Hộp thoại (bảng size, giỏ nhỏ) giữ focus bên trong, đóng bằng Esc, trả focus về nút đã mở (US-09 #1).
- Lỗi form: liên kết lỗi với ô bằng `aria-describedby`, focus vào lỗi đầu tiên (US-14 #3, US-08 #3).
- Thông báo động (thêm vào giỏ, giá đổi) đọc bằng vùng `aria-live="polite"`.
- Tương phản chữ ≥ 4.5:1; vùng bấm ≥ 24 × 24 px.
- Ô chọn màu có tên màu dạng chữ, không chỉ dựa vào màu sắc.

**SRS-FE-03.** Bố cục ưu tiên điện thoại, đúng từ 360 px (NFR-UX-01). Không cuộn ngang.

## 2. Route của Storefront

| Route | Cách render | Cache, tag | Chỉ mục | US |
|---|---|---|---|---|
| `/` | Máy chủ | 60 giây + tag `home` | index | 41 |
| `/danh-muc/[...path]` | Máy chủ, mỗi request (HTML phụ thuộc tham số lọc) | Kết quả gọi API cache 60 giây + tag `category:<id>`, `listing` (cache dữ liệu `fetch` của Next.js, theo từng URL API) | Xem SRS-FE-07 | 01 – 03, 05 |
| `/san-pham/[slugCode]` | Máy chủ | Kết quả gọi API cache 60 giây + tag `variant:<code>`, `category-tree` (breadcrumb và việc hiển thị biến thể phụ thuộc danh mục). Không có tag `product:<id>`: tag gắn lúc gọi `fetch`, khi đó mới biết mã trong URL, chưa biết id sản phẩm; sự kiện đổi sản phẩm phát tag `variant:<code>` của từng màu thay thế | index | 06 – 09 |
| `/tim-kiem` | Máy chủ, không cache | | `noindex` | 04 |
| `/trang/[slug]` | Máy chủ | Theo tag `page:<id>` (gắn bằng `cacheTag` sau khi đọc được trang, để đổi slug không bỏ sót) | index | 42 |
| `/gio-hang` | Trình duyệt | | `noindex` | 10 – 12 |
| `/thanh-toan` | Trình duyệt | | `noindex` | 14 – 19 |
| `/thanh-toan/ket-qua` | Trình duyệt | | `noindex` | 18 |
| `/dat-hang/thanh-cong/[orderNumber]` | Trình duyệt | | `noindex` | 20 |
| `/tra-cuu-don` | Trình duyệt | | `noindex` | 22, 23 |
| `/dang-nhap`, `/dang-ky`, `/quen-mat-khau`, `/dat-lai-mat-khau`, `/xac-thuc-email` | Trình duyệt | | `noindex` | 24 – 26 |
| `/tai-khoan`, `/tai-khoan/don-hang`, `/tai-khoan/don-hang/[orderNumber]`, `/tai-khoan/dia-chi` | Trình duyệt, cần đăng nhập | | `noindex` | 23, 27, 28 |
| `/sitemap.xml`, `/robots.txt` | Máy chủ | 1 giờ + tag `sitemap` | | 47 |
| `/dev/cong-thanh-toan-gia` | Chỉ khi `NODE_ENV != production` | | | SRS-PAY-04 |

Phần thay đổi liên tục trên trang có cache (tình trạng size, số món trong giỏ, đã đăng nhập hay chưa) là component chạy trên trình duyệt, tải sau HTML.

**Menu danh mục** nằm trong layout chung, render phía máy chủ (link đọc được cho SEO) từ `GET /api/v1/categories/tree`. Kết quả gọi API cache 60 giây + tag `category-tree`. Thêm, sửa, ẩn, đổi vị trí danh mục thì `CategoryChanged` (implements `CacheTagsChanged`) mang tag `category-tree` (US-01 #1). API lỗi thì menu hiện thông báo và link thử lại, phần còn lại của trang vẫn hiển thị (SRS-FE-01).

**Trang `/danh-muc/[...path]`** gọi `categories/resolve` với cache 60 giây + tag `category-tree`: đổi tên hay ẩn một danh mục làm đổi breadcrumb và kết quả 404 của cả nhánh con, nên tag theo id của một danh mục không đủ. Tag `category:<id>`, `listing` ở bảng trên dùng cho lời gọi danh sách sản phẩm.

**SRS-FE-04.** Trang không tồn tại → trang 404 có ô tìm kiếm và link danh mục (`notFound()`, HTTP 404 thật). Backend trả `redirectTo` hoặc URL sản phẩm không chuẩn → `permanentRedirect()`, HTTP **308**, giữ nguyên query string của URL cũ (tham số lọc, trang) (SRS-DEC-10, US-46 #2, US-29 #3). Điều kiện để mã HTTP đúng: SRS-FE-24.

**SRS-FE-05. Làm mới cache.** Route `POST /internal/revalidate` của Storefront nhận `{ "tags": [ … ] }`, kiểm tra header `X-Revalidate-Secret` (so sánh thời gian hằng), gọi `revalidateTag(tag, { expire: 0 })` cho từng tag (Next.js 16 bắt buộc tham số thứ hai; `{ expire: 0 }` để hết hạn ngay khi được gọi từ dịch vụ khác). Nginx không mở `/internal/*` ra ngoài (ADR-012). Backend gọi route này sau commit cho mọi sự kiện `implements CacheTagsChanged` (01 SRS-GEN-30).

**SRS-FE-24. Mã HTTP đúng cho SEO.** Với `/san-pham/[slugCode]`, `/danh-muc/[...path]`, `/trang/[slug]`:

- **Không** đặt `loading.tsx`, và không bọc `<Suspense>` quanh phần gọi API kiểm slug. Khi HTML đã bắt đầu được gửi (stream), `notFound()` và `permanentRedirect()` **không đổi được mã HTTP nữa**: trang vẫn trả 200, chỉ chèn `noindex` hoặc chuyển hướng phía trình duyệt.
- **Không** bật `cacheComponents` (Cache Components của Next.js 16) cho Storefront. Chế độ này buộc dữ liệu cache ngắn hạn nằm trong `<Suspense>`, gặp đúng vấn đề trên. Dùng cache dữ liệu `fetch` (`next.revalidate`, `next.tags`) như bảng route ở trên.
- Phần thay đổi liên tục (tình trạng size, giỏ) vẫn là component chạy trên trình duyệt, tải sau HTML.
- Có test E2E kiểm mã HTTP: URL không tồn tại → 404; URL sản phẩm sai phần chữ, path danh mục cũ → 308.

**SRS-FE-25. Không gọi API lúc build.** `next build` chạy trong CI và khi build image, lúc đó không có backend. Trang có lấy dữ liệu từ API (`/`, `/danh-muc`, `/san-pham`, `/trang`), `sitemap.ts`, `robots.ts` và `generateMetadata` phải gọi `await connection()` (hoặc cách tương đương của phiên bản Next.js đang dùng) để chỉ render khi có request. Không viết `generateStaticParams` gọi API.

## 3. Hành vi từng màn

### 3.1. Danh mục và tìm kiếm

**SRS-FE-06.** Tham số URL (tiếng Việt không dấu, dễ đọc, chia sẻ được, US-02 #6):

| URL | API | Ví dụ |
|---|---|---|
| `size` (lặp) | `size` | `size=M&size=L` |
| `mau` (lặp) | `color` | `mau=den` (ánh xạ `BLACK`) |
| `gia` | `price_min`, `price_max` | `gia=500000-1000000` |
| `doi-tuong` (lặp) | `gender` | `doi-tuong=nu` |
| `loai` (lặp) | `subcategory` | `loai=chay-bo` |
| `sap-xep` | `sort` | `moi-nhat`, `gia-tang`, `gia-giam`; ở `/tim-kiem` thêm `lien-quan` (`RELEVANCE`, mặc định của trang này) |
| `trang` | `page` | `trang=3` |
| `q` | `q` | chỉ ở `/tim-kiem` |

- Đổi bộ lọc hoặc cách sắp: cập nhật URL (`router.replace`), về `trang=1`. Đổi sắp xếp giữ bộ lọc (US-03 #3). Nút "Xoá tất cả" bỏ mọi bộ lọc, giữ cách sắp (US-02 #5).
- Chia trang bằng **link số trang** (`<a href="?trang=3">`), 24 mục mỗi trang (US-05 #1). Bot đọc được từng trang (US-05 #3). Quay lại từ trang sản phẩm: trình duyệt tự giữ vị trí cuộn vì trang được render lại giống hệt (US-05 #2).
- Lựa chọn có số đếm 0: hiện mờ, `aria-disabled` (US-02 #4).
- Đầu trang có breadcrumb, mỗi cấp là link (US-01 #6), dữ liệu từ `categories/resolve`.
- Giá trị URL lạ (`mau=xanh-la-cay`, `trang=0`, `gia=900-100`, quá 20 giá trị lặp) bị **bỏ qua**, không báo lỗi: khách vẫn thấy trang, chỉ thiếu bộ lọc đó; API không bao giờ nhận giá trị nó sẽ trả 400. `gia` cho phép bỏ trống một đầu (`gia=500000-`). Ghi URL theo thứ tự tham số cố định, bỏ giá trị mặc định (`sap-xep=moi-nhat` ở danh mục, `sap-xep=lien-quan` ở tìm kiếm, `trang=1`). `q` ghi đầu tiên; "Xoá tất cả" giữ `q`. Ánh xạ nằm ở `apps/storefront/src/lib/listing-params.ts`.
- **Bố cục bộ lọc** (bản tạm, theo khảo sát trang tham chiếu mục 2.3 "hiện các bộ lọc đang áp dụng, có nút xoá tất cả"; phần còn lại là đề xuất riêng, **chưa đối chiếu giao diện thật** vì trang tham chiếu chặn truy cập tự động; nâng cấp khi có ảnh chụp):
  - Trên lưới: nút "Lọc & Sắp xếp (n)", các bộ lọc đang áp dụng dạng thẻ có × (bấm là bỏ ngay), "Xoá tất cả".
  - Nút mở **ngăn kéo** (`<dialog>` bên phải, toàn màn hình ở điện thoại): Sắp xếp, Loại, Size (lưới ô), Màu (chấm màu kèm tên), Đối tượng, Khoảng giá (hai ô số, gợi ý từ `facets.price`; dễ dùng bằng bàn phím hơn thanh trượt). Mỗi nhóm gập/mở được.
  - Chọn trong ngăn kéo là **bản nháp**, trang chưa đổi. Nút "Xem N sản phẩm" ở đáy áp dụng tất cả một lần (đổi URL). N và số đếm từng lựa chọn tính cho bản nháp: trình duyệt gọi `GET /api/v1/listings` (TanStack Query, chờ 250 ms sau lần chọn cuối). N = 0 thì nút bị vô hiệu.
  - Lựa chọn là ô bấm hoặc checkbox, không phải link: link làm bot đi theo vô số tổ hợp lọc.
- Đang chờ trang mới sau khi đổi bộ lọc: lưới mờ, `aria-busy` (`useTransition`), không dùng `loading.tsx` (SRS-FE-24).
- Trang vượt quá số trang (link cũ): thông báo kèm link về trang 1, `noindex`, canonical về trang 1.
- Ô tìm kiếm: `<form role="search" action="/tim-kiem">` thuần (chạy cả khi không có JS), ở header và trang 404. Không gửi khi rỗng hoặc chỉ khoảng trắng (`required`, `pattern=".*\S.*"`, US-04 #4), `maxlength=100` (US-04 #5). `/tim-kiem` không có `q` thì chỉ hiện ô tìm kiếm, không gọi API. Không có kết quả: thông báo và danh mục cấp 1 từ `categories/tree` (US-04 #3).

**SRS-FE-07. Chỉ mục và canonical** (US-46 #3):

| Trường hợp | `canonical` | `robots` |
|---|---|---|
| Danh mục không lọc, trang 1 | Chính nó | index |
| Danh mục không lọc, trang ≥ 2 | Chính nó (có `?trang=n`) | index |
| Có bộ lọc hoặc sắp xếp khác mặc định | Danh mục không lọc, trang 1 | `noindex, follow` |
| Tìm kiếm | | `noindex` (US-04 #6) |

### 3.2. Trang sản phẩm

**SRS-FE-08.**

- Ảnh: điện thoại vuốt ngang được (US-06 #4); máy tính bấm để phóng to trong hộp thoại.
- Size: gọi `GET /api/v1/stock` khi trang hiển thị. Hết hàng: gạch ngang, `aria-disabled`, không chọn được (US-08 #1). Sắp hết: nhãn "Sắp hết" (US-08 #2). Mọi size hết: nút đổi thành "Hết hàng" và vô hiệu (US-08 #4).
- Bấm "Thêm vào giỏ" khi chưa chọn size: không gửi, báo "Vui lòng chọn size", focus vào nhóm size (US-08 #3).
- Ngừng bán: nhãn "Ngừng bán", không có nút thêm vào giỏ (US-06 #3).
- Thêm thành công: thông báo ngắn, số trên biểu tượng giỏ tăng (US-10 #1). Lỗi hiển thị theo `code` (US-10 #2 – #4).

### 3.3. Giỏ hàng

**SRS-FE-09.** Hiển thị `issues` từng dòng và vô hiệu nút thanh toán kèm lý do khi `checkoutBlocked` (US-12). Có `previousPrice` thì hiện "Giá đã thay đổi" (US-12 #1). Xoá dòng: gọi `DELETE` ngay, hiện thông báo "Đã xoá" có nút "Hoàn tác" trong 5 giây; hoàn tác gọi `PUT` với số lượng cũ (US-11 #2). Gộp giỏ sau đăng nhập: hiện `cartNotices` (US-13 #2).

### 3.4. Checkout

**SRS-FE-10.**

- Một trang, các khối: Liên hệ → Địa chỉ → Phương thức thanh toán → Tóm tắt. Có link đăng nhập, không bắt buộc (US-14 #1).
- Đã đăng nhập: chọn sẵn địa chỉ mặc định, email lấy từ tài khoản và không sửa được (US-15 #1). Có ô "Lưu địa chỉ này" (US-15 #2).
- Chọn tỉnh → tải danh sách phường của tỉnh đó, xoá phường đã chọn (US-14 #2).
- Bản nháp form lưu ở `sessionStorage` (không lưu `localStorage` để dữ liệu cá nhân không ở lại lâu); tải lại trang vẫn còn; đặt hàng xong thì xoá (US-14 #6).
- Tóm tắt lấy từ `POST /api/v1/checkout/quote`, gọi lại khi giỏ thay đổi. Hiện gợi ý miễn phí ship khi `amountToFreeShipping > 0` (US-16 #3). COD vô hiệu kèm giới hạn khi `codAvailable = false` (US-17 #2).
- Ô đồng ý điều khoản và chính sách, không tick sẵn (US-14 #5).

**SRS-FE-11. Nút đặt hàng.**

1. Bấm: khoá nút, sinh `Idempotency-Key` mới, gửi `POST /api/v1/orders` với `expectedTotal` là tổng đang hiển thị (US-19 #1).
2. Lỗi mạng hoặc timeout: tự gửi lại **cùng khoá** tối đa 3 lần (giãn 1, 2, 4 giây), rồi mới báo lỗi (US-19 #2).
3. `PRICE_CHANGED`: cập nhật tóm tắt theo giá mới, báo "Giá đã thay đổi, vui lòng kiểm tra lại", mở khoá nút (US-16 #4).
4. `INSUFFICIENT_STOCK`: quay về giỏ, đánh dấu các món thiếu (US-17 #3).
5. Thành công COD → `/dat-hang/thanh-cong/<mã>`. Online → gọi API tạo thanh toán rồi `location.assign(redirectUrl)` (US-18 #1). Nếu tạo thanh toán lỗi, chuyển tới trang đơn có nút "Thanh toán" và đồng hồ đếm ngược.
6. Có tick "Lưu địa chỉ": gọi `POST /api/v1/me/addresses`, bỏ qua lỗi (SRS-DEC-08).

**SRS-FE-12. Trang kết quả thanh toán** (US-18 #3, #4): gửi toàn bộ query string tới `GET /api/v1/payments/vnpay-return`. `PROCESSING`: "Đang xác nhận thanh toán", hỏi trạng thái đơn mỗi 3 giây tối đa 2 phút; thấy `PLACED` thì chuyển sang trang xác nhận. `FAILED`: nút "Thử lại" và thời gian giữ hàng còn lại; hết giờ thì báo đơn đã huỷ.

**SRS-FE-13. Trang xác nhận** (US-20): mã đơn, sản phẩm, tổng, địa chỉ, phương thức thanh toán, "Dự kiến giao trong 2 – 5 ngày làm việc". Khách vãng lai: gợi ý tạo tài khoản với email vừa dùng điền sẵn (US-20 #2). Không xem được đơn → trang 404 (US-20 #4).

### 3.5. Tài khoản và tra cứu

**SRS-FE-14.** Trang cần đăng nhập mà chưa đăng nhập: chuyển tới `/dang-nhap?tiep=<đường dẫn>`, đăng nhập xong quay lại (US-25 #1). Chỉ chấp nhận `tiep` là đường dẫn nội bộ bắt đầu bằng `/` (chống chuyển hướng mở).

**SRS-FE-15.** Lịch sử đơn: email chưa xác thực thì hiện nhắc xác thực kèm nút gửi lại (US-28 #3). Chi tiết đơn có nút huỷ khi `canCancel`; hộp thoại chọn lý do (US-23). Hiện tình trạng thanh toán, hoàn tiền từ `payment-summary` (US-23 #2).

## 4. SEO (US-47)

**SRS-FE-16.**

| Trang | `title` | `description` | Dữ liệu có cấu trúc |
|---|---|---|---|
| Trang chủ | Tên shop | Cố định | `Organization`, `WebSite` |
| Danh mục | `seo_title` hoặc "<Tên danh mục> \| <Tên shop>" | `seo_description` hoặc câu mặc định | `BreadcrumbList` (US-47 #2) |
| Sản phẩm | "<Tên> <Màu> \| <Tên shop>" | 155 ký tự đầu của mô tả, bỏ HTML | `Product` với `name`, `image`, `description`, `sku` (mã biến thể), `brand`, `offers` (`price`, `priceCurrency: VND`, `availability` theo `anySizeInStock`, `url`); `BreadcrumbList` (US-47 #1) |
| Trang tĩnh | "<Tiêu đề> \| <Tên shop>" | `seo_description` | |

Mọi trang công khai có `og:title`, `og:description`, `og:image`, `og:url`, và `<link rel="canonical">`. Dữ liệu có cấu trúc phải qua công cụ kiểm tra của Google không lỗi (US-47 #5), kiểm tra tự động bằng test so với schema.

**SRS-FE-17.** `/sitemap.xml` gồm danh mục, sản phẩm (từng màu), trang tĩnh đang hiển thị, có `lastmod` (US-47 #3). Quá 50.000 URL thì tách thành sitemap index.

**SRS-FE-18.** `/robots.txt` chặn `/gio-hang`, `/thanh-toan`, `/dat-hang`, `/tra-cuu-don`, `/tai-khoan`, `/dang-nhap`, `/dang-ky`, `/tim-kiem`, `/api/`, và có dòng `Sitemap:` (US-47 #4). Tên miền admin trả `Disallow: /` cho mọi đường dẫn.

## 5. Cookie và đo lường

**SRS-FE-19. Đồng ý cookie** (US-48, NFR-PRI-02):

- Lần đầu vào: thanh thông báo ở cuối trang, ba nút "Chấp nhận tất cả", "Từ chối tất cả", "Tuỳ chỉnh" cùng kiểu và cùng kích thước (US-48 #1).
- Nhóm: **Thiết yếu** (phiên, giỏ, CSRF, lựa chọn cookie; luôn bật) và **Đo lường** (tắt mặc định).
- Lưu lựa chọn trong cookie `consent` (`{ "v": 1, "analytics": true, "at": "…" }`), 180 ngày.
- Chưa chọn hoặc từ chối: **không** nạp script đo lường nào, không đặt cookie của bên thứ ba (US-48 #2).
- Chân trang có "Cài đặt cookie" mở lại hộp tuỳ chỉnh (US-48 #3). Rút lại đồng ý thì xoá cookie đo lường và tải lại trang.

**SRS-FE-20. Đo lường** (US-49, Should). Dùng Google Analytics 4 qua một lớp `analytics` duy nhất trong code, nạp sau khi đồng ý. Sự kiện:

| Sự kiện GA4 | Khi | Tham số |
|---|---|---|
| `view_item_list` | Xem danh mục, kết quả tìm kiếm | danh mục |
| `view_item` | Xem trang sản phẩm | mã biến thể, giá |
| `add_to_cart` | Thêm vào giỏ thành công | mã SKU, số lượng, giá |
| `begin_checkout` | Vào trang checkout | tổng |
| `purchase` | Trang xác nhận, chỉ một lần mỗi mã đơn | mã đơn, tổng, phí ship |

Tham số UTM trên URL đầu tiên được GA4 tự ghi (US-49 #2). **Không** gửi email, số điện thoại, tên, địa chỉ (US-49 #3); test tự động kiểm tra dữ liệu gửi đi.

## 6. Admin

**SRS-FE-21.** Ứng dụng chạy trên trình duyệt, mọi trang (trừ đăng nhập, nhận lời mời) cần phiên quản trị. Menu và nút hiển thị theo quyền trả về từ `GET /api/admin/v1/me`, nhưng backend vẫn kiểm tra (SRS-ADM-02).

| Route | Quyền | US |
|---|---|---|
| `/dang-nhap`, `/xac-thuc-2-lop`, `/nhan-loi-moi` | | 44 |
| `/danh-muc` | `CATALOG_VIEW` | 29 |
| `/san-pham`, `/san-pham/moi`, `/san-pham/[id]` | `CATALOG_VIEW` | 30, 31 |
| `/bang-size` | `CATALOG_VIEW` | 32 |
| `/ton-kho`, `/ton-kho/[skuId]`, `/ton-kho/nhap-csv` | `INVENTORY_VIEW` | 33, 34 |
| `/don-hang`, `/don-hang/[id]` | `ORDER_VIEW` | 35 – 39 |
| `/hoan-tien` (danh sách cần xử lý) | `ORDER_VIEW` | 40 |
| `/banner`, `/trang-tinh` | `CONTENT_MANAGE` | 41, 42 |
| `/cau-hinh` | `SETTINGS_MANAGE` | 43 |
| `/tai-khoan-quan-tri` | `STAFF_MANAGE` | 44 |
| `/nhat-ky` | `AUDIT_VIEW` | 45 |

**SRS-FE-22.** Form sửa gửi `If-Match`. Nhận 412: hiện "Dữ liệu đã được người khác thay đổi", cho xem bản mới nhất và chọn tải lại (US-30 #5). Danh sách đơn có chọn nhiều để xác nhận hàng loạt, hiện kết quả từng đơn (US-36 #3). Ảnh sản phẩm sắp xếp bằng kéo thả, có nút lên xuống cho người dùng bàn phím (US-30 #3).

**SRS-FE-23.** Trang chi tiết đơn chỉ hiện nút thao tác mà máy trạng thái cho phép ở trạng thái hiện tại (bảng 05-ordering mục 2): đơn `AWAITING_PAYMENT` không có nút xác nhận (US-36 #2), đơn `SHIPPED` không có nút huỷ mà có "Giao thất bại" (US-38 #3). Backend vẫn chặn nếu gọi thẳng API.
