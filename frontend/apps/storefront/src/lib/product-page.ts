import type { VariantDetail } from "@shop/api-client";
import { categoryHref, SHOP_NAME, SITE_URL } from "@/lib/site";

/** Mã biến thể ở cuối URL trang sản phẩm (SRS-CAT-06): 6 ký tự. */
const CODE_LENGTH = 6;

/** `description` của metadata: 155 ký tự đầu của mô tả, bỏ HTML (SRS-FE-16). */
export const META_DESCRIPTION_LENGTH = 155;

/**
 * Lấy mã biến thể từ đoạn cuối URL `/san-pham/<slug>-<mã>` (SRS-CAT-06): 6 ký tự cuối, bất kể phần chữ phía trước.
 * Phần chữ sai hay thiếu vẫn tìm được sản phẩm, trang chuyển hướng 308 về URL chuẩn. Không tự kiểm bảng chữ cái của
 * mã: backend đã kiểm và trả 404, một luật chỉ viết ở một chỗ. Ngắn hơn 6 ký tự thì chắc chắn không phải URL sản phẩm.
 */
export function codeFromSlug(slugCode: string): string | null {
  return slugCode.length < CODE_LENGTH ? null : slugCode.slice(-CODE_LENGTH);
}

/**
 * Chữ thuần từ mô tả HTML, cho `description` và JSON-LD. Chỉ cần đủ đọc được, không phải bộ lọc an toàn: chuỗi này
 * luôn đi qua React hoặc `JSON.stringify`, không chèn làm HTML.
 */
export function plainText(html: string): string {
  return html
    .replace(/<[^>]*>/g, " ")
    .replace(/&nbsp;/g, " ")
    .replace(/&lt;/g, "<")
    .replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"')
    .replace(/&#39;/g, "'")
    .replace(/&amp;/g, "&")
    .replace(/\s+/g, " ")
    .trim();
}

/** Cắt ở ranh giới từ, thêm "…" khi bị cắt; tổng độ dài không quá `max`. */
export function truncate(text: string, max: number): string {
  if (text.length <= max) {
    return text;
  }
  const cut = text.slice(0, max - 1);
  const lastSpace = cut.lastIndexOf(" ");
  return `${(lastSpace > 0 ? cut.slice(0, lastSpace) : cut).trimEnd()}…`;
}

/** Tiêu đề trang: "<Tên> <Màu> | <Tên shop>" (SRS-FE-16). */
export function productTitle(variant: VariantDetail): string {
  return `${variant.product.name} ${variant.colorName} | ${SHOP_NAME}`;
}

/** Mô tả trang; sản phẩm chưa có mô tả thì dùng câu mặc định để kết quả tìm kiếm không trống. */
export function productMetaDescription(variant: VariantDetail): string {
  const text = plainText(variant.product.description);
  return text === ""
    ? `${variant.product.name} màu ${variant.colorName} tại ${SHOP_NAME}.`
    : truncate(text, META_DESCRIPTION_LENGTH);
}

/**
 * Dữ liệu có cấu trúc `Product` và `BreadcrumbList` (SRS-FE-16, US-47 #1). URL tuyệt đối vì máy tìm kiếm đọc JSON-LD
 * tách khỏi trang. `availability`: ngừng bán thì `Discontinued`, còn lại theo `anySizeInStock` mà backend đã tính
 * (vốn đã là `false` khi không mua được).
 */
export function productJsonLd(variant: VariantDetail): object[] {
  const url = `${SITE_URL}${variant.canonicalPath}`;
  const description = plainText(variant.product.description);
  const availability =
    variant.status === "DISCONTINUED"
      ? "https://schema.org/Discontinued"
      : variant.anySizeInStock
        ? "https://schema.org/InStock"
        : "https://schema.org/OutOfStock";

  const product = {
    "@context": "https://schema.org",
    "@type": "Product",
    name: `${variant.product.name} ${variant.colorName}`,
    image: variant.images.map((image) => `${SITE_URL}${image.url}`),
    ...(description === "" ? {} : { description }),
    sku: variant.variantCode,
    color: variant.colorName,
    brand: { "@type": "Brand", name: SHOP_NAME },
    offers: {
      "@type": "Offer",
      url,
      price: variant.price,
      priceCurrency: "VND",
      availability,
    },
  };

  if (variant.breadcrumb.length === 0) {
    return [product]; // Danh mục chính đang ẩn: không có đường dẫn danh mục để khai báo
  }
  const breadcrumb = {
    "@context": "https://schema.org",
    "@type": "BreadcrumbList",
    itemListElement: [
      ...variant.breadcrumb.map((link, index) => ({
        "@type": "ListItem",
        position: index + 1,
        name: link.name,
        item: `${SITE_URL}${categoryHref(link.path)}`,
      })),
      // Mục cuối là chính trang này, Google cho phép bỏ `item`
      { "@type": "ListItem", position: variant.breadcrumb.length + 1, name: variant.product.name },
    ],
  };
  return [product, breadcrumb];
}

/**
 * JSON để đặt trong `<script type="application/ld+json">`. Thay `<` bằng `<`: tên hay mô tả có chuỗi `</script>`
 * sẽ đóng thẻ script sớm và phần sau thành HTML chạy được. JSON đọc `<` vẫn ra `<`.
 */
export function serializeJsonLd(data: unknown): string {
  return JSON.stringify(data).replace(/</g, "\\u003c");
}
