import type { FacetValue, ListingFacets } from "@shop/api-client";
import { formatPrice } from "@shop/ui";
import { GENDER_LABELS, type ListingFilters, type MultiValueGroup, toggleValue } from "./listing-params";

/** Một thẻ "bộ lọc đang áp dụng" trên lưới; bấm × là chuyển sang `next`. */
export type FilterChip = { key: string; label: string; next: ListingFilters };

/**
 * Các bộ lọc đang áp dụng, hiện thành thẻ có nút × phía trên lưới (khảo sát trang tham chiếu, mục 2.3: "hiện các bộ
 * lọc đang áp dụng, có nút xoá tất cả"). Thứ tự theo thứ tự nhóm trong ngăn kéo. Cách sắp không phải bộ lọc nên không
 * có thẻ.
 */
export function activeChips(filters: ListingFilters, facets: ListingFacets): FilterChip[] {
  const chips: FilterChip[] = [
    ...valueChips(filters, "subcategories", filters.subcategories, (value) => labelOf(facets.subcategory, value)),
    ...valueChips(filters, "sizes", filters.sizes, (value) => `Size ${value}`),
    ...valueChips(filters, "colors", filters.colors, (value) => labelOf(facets.color, value)),
    ...valueChips(filters, "genders", filters.genders, (value) => GENDER_LABELS[value as keyof typeof GENDER_LABELS]),
  ];
  const price = priceLabel(filters.priceMin, filters.priceMax);
  if (price !== null) {
    const next: ListingFilters = { ...filters, page: 1 };
    delete next.priceMin;
    delete next.priceMax;
    chips.push({ key: "price", label: price, next });
  }
  return chips;
}

/** Nhãn của khoảng giá; null khi không lọc giá. */
export function priceLabel(min: number | undefined, max: number | undefined): string | null {
  if (min !== undefined && max !== undefined) return `${formatPrice(min)} – ${formatPrice(max)}`;
  if (min !== undefined) return `Từ ${formatPrice(min)}`;
  if (max !== undefined) return `Đến ${formatPrice(max)}`;
  return null;
}

function valueChips(
  filters: ListingFilters,
  group: MultiValueGroup,
  values: readonly string[],
  label: (value: string) => string,
): FilterChip[] {
  return values.map((value) => ({
    key: `${group}:${value}`,
    label: label(value),
    next: toggleValue(filters, group, value),
  }));
}

/** Nhãn từ facet; giá trị không còn trong facet thì dùng chính giá trị, để khách vẫn bỏ được thẻ. */
function labelOf(values: FacetValue[], value: string): string {
  return values.find((item) => item.value === value)?.label ?? value;
}
