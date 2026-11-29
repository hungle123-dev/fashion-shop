import Link from "next/link";
import type { ReactNode } from "react";
import { pageWindow } from "@/lib/page-window";

type Props = {
  page: number;
  totalPages: number;
  /** URL của trang n, đã giữ nguyên bộ lọc và cách sắp. */
  hrefFor: (page: number) => string;
};

/**
 * Phân trang bằng link thật (SRS-FE-06): bot đọc được từng trang (US-05 #3), nút quay lại của trình duyệt về đúng trang
 * và vị trí cuộn (US-05 #2). Hiện trang đầu, cuối và hai trang quanh trang hiện tại, chỗ bỏ bớt ghi "…".
 */
export function Pagination({ page, totalPages, hrefFor }: Props) {
  if (totalPages <= 1) {
    return null;
  }
  return (
    <nav aria-label="Phân trang" className="mt-10 flex flex-wrap items-center justify-center gap-1 text-sm">
      {page > 1 && (
        <PageLink href={hrefFor(page - 1)} rel="prev">
          ‹ Trước
        </PageLink>
      )}
      {pageWindow(page, totalPages).map((item, index) =>
        item === "gap" ? (
          <span key={`gap-${index}`} className="px-2 text-neutral-500" aria-hidden="true">
            …
          </span>
        ) : (
          <PageLink key={item} href={hrefFor(item)} current={item === page} label={`Trang ${item}`}>
            {item}
          </PageLink>
        ),
      )}
      {page < totalPages && (
        <PageLink href={hrefFor(page + 1)} rel="next">
          Sau ›
        </PageLink>
      )}
    </nav>
  );
}

function PageLink({
  href,
  current = false,
  rel,
  label,
  children,
}: {
  href: string;
  current?: boolean;
  rel?: string;
  label?: string;
  children: ReactNode;
}) {
  return (
    <Link
      href={href}
      rel={rel}
      aria-label={label}
      aria-current={current ? "page" : undefined}
      className={`inline-flex min-h-10 min-w-10 items-center justify-center rounded-md border px-3 ${
        current ? "border-neutral-900 bg-neutral-900 text-white" : "border-neutral-300 hover:border-neutral-900"
      }`}
    >
      {children}
    </Link>
  );
}
