import "server-only";
import type { CategoryResolution } from "@shop/api-client";
import { ApiError, apiGet } from "@/lib/api";

/**
 * Giải path trang danh mục (SRS-CAT-07). Trả `null` khi backend báo 404, để trang gọi `notFound()`; lỗi khác ném tiếp
 * cho `error.tsx`.
 *
 * Cache 60 giây + tag `category-tree` (10-frontend bảng route): đổi tên hay ẩn một danh mục làm đổi breadcrumb và 404
 * của cả nhánh con, nên tag theo id một danh mục không đủ. `generateMetadata` và trang gọi cùng URL, cùng tuỳ chọn nên
 * Next.js chỉ gọi backend một lần mỗi request.
 */
export async function resolveCategory(segments: string[]): Promise<CategoryResolution | null> {
  const path = segments.join("/");
  try {
    return await apiGet<CategoryResolution>(`/api/v1/categories/resolve?path=${encodeURIComponent(path)}`, {
      next: { revalidate: 60, tags: ["category-tree"] },
    });
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return null;
    }
    throw error;
  }
}
