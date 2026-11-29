// Tên shop dùng trong title, metadata (SRS-FE-16). Tên tự đặt, không dùng thương hiệu có thật.
export const SHOP_NAME = "Fashion Shop";

// URL gốc công khai của Storefront, cho canonical (SRS-FE-07). Compose đặt SITE_URL; thiếu thì dùng URL dev.
export const SITE_URL = process.env.SITE_URL ?? "https://shop.localhost";

// Route trang danh mục. API trả path trần (`nam/giay`), frontend ghép tiền tố này (02-catalog, quy ước path).
export const CATEGORY_ROUTE = "/danh-muc";

export function categoryHref(path: string): string {
  return `${CATEGORY_ROUTE}/${path}`;
}
