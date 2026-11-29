import "server-only";
import type { ListingPage } from "@shop/api-client";
import { ApiError, apiGet } from "@/lib/api";
import { type ListingFilters, toApiQuery } from "@/lib/listing-params";

/** 24 thẻ một trang (US-05 #1, SRS 01 mục 2). */
export const PER_PAGE = 24;

/**
 * Một trang danh sách (SRS-CAT-11). Cache 60 giây theo từng URL API, tag `category:<id>` và `listing` (10-frontend
 * bảng route): backend làm mới khi danh mục đổi hoặc bảng đọc được dựng lại.
 *
 * Trả `null` khi backend báo 404: danh mục vừa bị ẩn giữa lúc `resolve` và lúc gọi danh sách, trang gọi `notFound()`.
 * Lỗi khác (kể cả 400, vốn không xảy ra vì `parseListingParams` đã bỏ giá trị lạ) ném tiếp cho `error.tsx`.
 */
export async function fetchListings(
  categoryId: string,
  categoryPath: string,
  filters: ListingFilters,
): Promise<ListingPage | null> {
  try {
    return await apiGet<ListingPage>(
      `/api/v1/listings?${toApiQuery({ kind: "category", path: categoryPath }, filters, PER_PAGE)}`,
      { next: { revalidate: 60, tags: [`category:${categoryId}`, "listing"] } },
    );
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return null;
    }
    throw error;
  }
}

/**
 * Kết quả tìm kiếm (SRS-CAT-12). Không cache (10-frontend bảng route): từ khoá do khách gõ nên gần như mỗi URL một
 * khác, cache chỉ tốn bộ nhớ mà ít khi trúng. `q` đã qua `parseSearchQuery` nên API không trả 400; lỗi nào cũng ném
 * cho `error.tsx`.
 */
export async function searchListings(q: string, filters: ListingFilters): Promise<ListingPage> {
  return apiGet<ListingPage>(`/api/v1/listings?${toApiQuery({ kind: "search", q }, filters, PER_PAGE)}`, {
    cache: "no-store",
  });
}
