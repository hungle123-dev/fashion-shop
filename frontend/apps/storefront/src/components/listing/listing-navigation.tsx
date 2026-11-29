"use client";

import { usePathname, useRouter } from "next/navigation";
import { createContext, type ReactNode, useContext, useTransition } from "react";
import { type ListingFilters, type ListingScope, toPageQuery } from "@/lib/listing-params";

type ListingNavigation = {
  /** Danh mục hoặc từ khoá; giữ nguyên khi đổi bộ lọc. */
  scope: ListingScope;
  filters: ListingFilters;
  /** Đổi sang bộ lọc mới: cập nhật URL, server render lại trang. */
  navigate: (next: ListingFilters) => void;
  pending: boolean;
};

const Context = createContext<ListingNavigation | null>(null);

/**
 * Bộ lọc và ô sắp xếp chỉ đổi URL (`router.replace`, SRS-FE-06); server render lại trang với dữ liệu mới. Kết quả
 * trang không lấy từ trình duyệt: URL luôn là nguồn chuẩn, chia sẻ link là thấy đúng kết quả (US-02 #6). Trình duyệt
 * chỉ gọi API để đếm số cho bản nháp trong ngăn kéo (`FilterDrawer`).
 *
 * `useTransition` cho biết lúc đang chờ server để làm mờ lưới (`PendingArea`). Không dùng `loading.tsx`: nó bọc cả
 * trang trong Suspense, làm hỏng mã 404 và 308 của trang danh mục (SRS-FE-24).
 */
export function ListingNavigationProvider({
  scope,
  filters,
  children,
}: {
  scope: ListingScope;
  filters: ListingFilters;
  children: ReactNode;
}) {
  const router = useRouter();
  const pathname = usePathname();
  const [pending, startTransition] = useTransition();

  function navigate(next: ListingFilters) {
    const query = toPageQuery(next, scope);
    startTransition(() => {
      // replace: mỗi lần tick bộ lọc không thêm một mục vào lịch sử; scroll: false để không nhảy lên đầu trang
      router.replace(query === "" ? pathname : `${pathname}?${query}`, { scroll: false });
    });
  }

  return <Context value={{ scope, filters, navigate, pending }}>{children}</Context>;
}

export function useListingNavigation(): ListingNavigation {
  const value = useContext(Context);
  if (value === null) {
    throw new Error("useListingNavigation phải nằm trong ListingNavigationProvider");
  }
  return value;
}

/** Vùng kết quả: mờ đi và báo `aria-busy` trong lúc chờ trang mới (SRS-FE-01, trạng thái đang tải). */
export function PendingArea({ children }: { children: ReactNode }) {
  const { pending } = useListingNavigation();
  return (
    <div aria-busy={pending} className={pending ? "opacity-50 transition-opacity" : "transition-opacity"}>
      {children}
    </div>
  );
}
