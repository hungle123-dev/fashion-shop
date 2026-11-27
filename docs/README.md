# Tài liệu dự án

Dự án học: website thương mại điện tử thời trang, trải nghiệm lấy cảm hứng từ adidas.com.vn.

## Quy trình

```text
00 Discovery  →  01 BA  →  02 Architecture  →  03 SRS  →  Build
```

| Bước | Câu hỏi trả lời | Tài liệu | Trạng thái |
|---|---|---|---|
| 00 Discovery | Xây gì, vì sao, trong giới hạn nào? | [Khảo sát adidas.com.vn](00-discovery/01-khao-sat-adidas-vn.md), [Discovery brief](00-discovery/02-discovery-brief.md) | ✅ Hoàn tất |
| 01 BA | Hệ thống phải làm được gì về nghiệp vụ? | [BRD](01-ba/BRD.md), [User story](01-ba/user-stories.md) | ✅ Đã duyệt |
| 02 Architecture | Hệ thống được thiết kế thế nào? | [SAD](02-architecture/SAD.md), [ADR](02-architecture/adr/README.md) | ✅ SAD đã duyệt; ADR-001, 002 đã chấp nhận, ADR-003 – 014 còn đề xuất |
| 03 SRS | Dev cần xây chính xác cái gì? | [SRS](03-srs/README.md) (hợp đồng OpenAPI viết khi bắt đầu code) | ✅ Đã duyệt |

## Quy ước mã

| Tiền tố | Ý nghĩa | Định nghĩa ở |
|---|---|---|
| `V` | Năng lực cần học | Discovery brief |
| `S` | Mục tiêu scale | Discovery brief |
| `BR-` | Yêu cầu nghiệp vụ | BRD |
| `RULE-` | Quy tắc nghiệp vụ | BRD |
| `CFG-` | Giá trị cấu hình | BRD |
| `NFR-` | Yêu cầu phi chức năng | BRD |
| `US-` | User story | User story |
| `ADR-` | Quyết định kiến trúc | [ADR](02-architecture/adr/README.md) |
| `QS-`, `AR-`, `OPEN-` | Kịch bản chất lượng, rủi ro kiến trúc, việc còn mở | SAD |
| `SRS-` | Yêu cầu chi tiết cho dev (`SRS-ORD-12`), quyết định (`SRS-DEC-`), bổ sung so với BRD (`SRS-ADD-`) | [SRS](03-srs/README.md) |

## Kế hoạch

- [Feature theo module](feature-theo-module.xlsx): danh sách feature theo module và giai đoạn, ước lượng giờ FE/BE.
