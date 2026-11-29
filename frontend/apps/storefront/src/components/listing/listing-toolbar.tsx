"use client";

import type { ListingFacets } from "@shop/api-client";
import { useState } from "react";
import { activeChips } from "@/lib/listing-chips";
import { clearFilters } from "@/lib/listing-params";
import { FilterDrawer } from "./filter-drawer";
import { useListingNavigation } from "./listing-navigation";

/**
 * Thanh trên lưới: nút "Lọc & Sắp xếp" mở ngăn kéo, các bộ lọc đang áp dụng dạng thẻ có ×, nút "Xoá tất cả" (khảo
 * sát trang tham chiếu mục 2.3). Bấm × áp dụng ngay, không cần mở ngăn kéo.
 */
export function ListingToolbar({
  categoryPath,
  facets,
  totalItems,
}: {
  categoryPath: string;
  facets: ListingFacets;
  totalItems: number;
}) {
  const { filters, navigate } = useListingNavigation();
  const [open, setOpen] = useState(false);
  const chips = activeChips(filters, facets);

  return (
    <div className="mb-6 flex flex-wrap items-center gap-2">
      <button
        type="button"
        aria-haspopup="dialog"
        aria-expanded={open}
        onClick={() => setOpen(true)}
        className="inline-flex min-h-10 items-center gap-2 rounded-full border border-neutral-900 px-4 text-sm font-semibold hover:bg-neutral-900 hover:text-white"
      >
        <FilterIcon />
        Lọc & Sắp xếp{chips.length > 0 && ` (${chips.length})`}
      </button>
      {chips.length > 0 && (
        <ul aria-label="Bộ lọc đang áp dụng" className="contents">
          {chips.map((chip) => (
            <li key={chip.key}>
              <button
                type="button"
                onClick={() => navigate(chip.next)}
                aria-label={`Bỏ lọc ${chip.label}`}
                className="inline-flex min-h-8 items-center gap-1.5 rounded-full bg-neutral-100 px-3 text-sm hover:bg-neutral-200"
              >
                {chip.label}
                <span aria-hidden="true">×</span>
              </button>
            </li>
          ))}
        </ul>
      )}
      {chips.length > 0 && (
        <button
          type="button"
          onClick={() => navigate(clearFilters(filters))}
          className="min-h-8 px-2 text-sm font-medium underline"
        >
          Xoá tất cả
        </button>
      )}
      <FilterDrawer
        open={open}
        onClose={() => setOpen(false)}
        categoryPath={categoryPath}
        facets={facets}
        totalItems={totalItems}
      />
    </div>
  );
}

function FilterIcon() {
  return (
    <svg aria-hidden="true" viewBox="0 0 20 20" className="size-4" fill="none" stroke="currentColor" strokeWidth="1.8">
      <path d="M3 5h14M6 10h8M8.5 15h3" strokeLinecap="round" />
    </svg>
  );
}
