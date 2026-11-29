import type { ListingPage } from "@shop/api-client";
import Link from "next/link";
import type { ReactNode } from "react";
import { clearFilters, type ListingFilters } from "@/lib/listing-params";
import { Pagination } from "./pagination";
import { ProductCard } from "./product-card";

/**
 * Lưới thẻ, hoặc trạng thái rỗng kèm hành động tiếp theo (SRS-FE-01). Dùng chung cho trang danh mục và trang tìm kiếm;
 * chỉ khác trạng thái rỗng khi chưa lọc (`empty`) và cách dựng URL (`hrefFor`).
 */
export function ListingResults({
  listing,
  filters,
  filtered,
  hrefFor,
  empty,
}: {
  listing: ListingPage;
  filters: ListingFilters;
  filtered: boolean;
  /** URL của trang hiện tại với bộ lọc khác, theo thứ tự tham số cố định (`toPageQuery`). */
  hrefFor: (filters: ListingFilters) => string;
  /** Không có kết quả mà khách chưa lọc gì. */
  empty: ReactNode;
}) {
  if (listing.totalItems === 0) {
    return filtered ? (
      <EmptyState message="Không có sản phẩm phù hợp với bộ lọc đã chọn.">
        <Link href={hrefFor(clearFilters(filters))} className="font-medium underline">
          Xoá tất cả bộ lọc
        </Link>
      </EmptyState>
    ) : (
      empty
    );
  }
  if (listing.items.length === 0) {
    // Trang vượt quá số trang (link cũ sau khi danh sách co lại): API trả 200, items rỗng
    return (
      <EmptyState message="Trang này không còn sản phẩm.">
        <Link href={hrefFor({ ...filters, page: 1 })} className="font-medium underline">
          Về trang 1
        </Link>
      </EmptyState>
    );
  }
  return (
    <>
      <ul className="grid grid-cols-2 gap-x-3 gap-y-8 sm:grid-cols-3 lg:grid-cols-4">
        {listing.items.map((item, index) => (
          // Hàng đầu tiên thường nằm trong màn hình đầu: tải ảnh sớm cho LCP (S7, Lighthouse ≥ 90)
          <ProductCard key={item.variantCode} item={item} priority={index < 4} />
        ))}
      </ul>
      <Pagination
        page={listing.page}
        totalPages={listing.totalPages}
        hrefFor={(page) => hrefFor({ ...filters, page })}
      />
    </>
  );
}

export function EmptyState({ message, children }: { message: string; children: ReactNode }) {
  return (
    <div className="rounded-md border border-dashed border-neutral-300 px-4 py-12 text-center">
      <p className="mb-3">{message}</p>
      {children}
    </div>
  );
}
