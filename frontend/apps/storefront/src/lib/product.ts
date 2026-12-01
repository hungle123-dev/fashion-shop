import "server-only";
import type { VariantDetail } from "@shop/api-client";
import { ApiError, apiGet } from "@/lib/api";

/**
 * Dữ liệu trang một màu (SRS-CAT-13). Trả `null` khi backend báo 404 (mã sai, sản phẩm nháp, chưa có ảnh), để trang
 * gọi `notFound()`; lỗi khác ném tiếp cho `error.tsx`.
 *
 * Cache 60 giây + tag `variant:<mã>` và `category-tree` (10-frontend bảng route). Không có tag `product:<id>`: tag gắn
 * lúc gọi `fetch`, khi đó mới biết mã trong URL, chưa biết id sản phẩm. Sự kiện đổi sản phẩm phát tag của từng mã màu
 * thay thế. `category-tree` vì breadcrumb và việc một màu có mua được không phụ thuộc danh mục chính có đang hiện.
 *
 * Mã đưa vào đường dẫn API đã `encodeURIComponent`: đoạn cuối URL do khách gõ, có thể chứa `/`, `?` hay `#`.
 */
export async function fetchVariant(code: string): Promise<VariantDetail | null> {
  try {
    return await apiGet<VariantDetail>(`/api/v1/variants/${encodeURIComponent(code)}`, {
      next: { revalidate: 60, tags: [`variant:${code.toLowerCase()}`, "category-tree"] },
    });
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return null;
    }
    throw error;
  }
}
