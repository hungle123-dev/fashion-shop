"use client";

import type { FacetValue, ListingFacets, ListingPage, ListingSort } from "@shop/api-client";
import { formatPrice } from "@shop/ui";
import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { type ReactNode, useEffect, useId, useRef, useState } from "react";
import {
  clearFilters,
  GENDER_LABELS,
  type ListingFilters,
  type MultiValueGroup,
  SORT_LABELS,
  toApiQuery,
  toggleValue,
} from "@/lib/listing-params";
import { ColorSwatch } from "./color-swatch";
import { useListingNavigation } from "./listing-navigation";

type Props = {
  open: boolean;
  onClose: () => void;
  categoryPath: string;
  /** Facet của trang đang xem, dùng tới khi có số đếm mới cho bản nháp. */
  facets: ListingFacets;
  totalItems: number;
};

/**
 * Ngăn kéo "Lọc & Sắp xếp". Khách chọn thoải mái trên một **bản nháp**; trang chưa đổi cho tới khi bấm "Xem N sản
 * phẩm", lúc đó mới đổi URL (SRS-FE-06). URL vẫn là nguồn chuẩn: bản nháp chỉ sống trong lúc ngăn kéo mở.
 *
 * Số trên nút và số cạnh từng lựa chọn tính cho bản nháp: mỗi lần chọn, trình duyệt gọi `GET /api/v1/listings`
 * (TanStack Query, chờ 250 ms sau lần chọn cuối để gõ giá không gọi theo từng phím).
 *
 * `<dialog>` mở bằng `showModal()`: trình duyệt tự giữ focus bên trong, Esc để đóng, trả focus về nút đã mở
 * (SRS-FE-02).
 */
export function FilterDrawer({ open, onClose, categoryPath, facets, totalItems }: Props) {
  const { filters, navigate } = useListingNavigation();
  const dialog = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  const [draft, setDraft] = useState(filters);
  const [price, setPrice] = useState({ min: "", max: "" });

  useEffect(() => {
    const element = dialog.current;
    if (element === null) return;
    if (open && !element.open) {
      // Mỗi lần mở, bản nháp bắt đầu từ bộ lọc đang áp dụng
      setDraft(filters);
      setPrice({ min: filters.priceMin?.toString() ?? "", max: filters.priceMax?.toString() ?? "" });
      element.showModal();
    } else if (!open && element.open) {
      element.close();
    }
  }, [open, filters]);

  const priceMin = toPrice(price.min);
  const priceMax = toPrice(price.max);
  const priceError =
    priceMin !== undefined && priceMax !== undefined && priceMin > priceMax
      ? "Giá từ phải nhỏ hơn hoặc bằng giá đến."
      : null;
  const effective: ListingFilters = withPrice(draft, priceError === null ? priceMin : undefined, priceError === null ? priceMax : undefined);

  const apiQuery = toApiQuery(categoryPath, { ...effective, page: 1 }, 1);
  // Bản nháp trùng bộ lọc đang áp dụng (vừa mở, hoặc chọn rồi bỏ lại): số đếm server đã trả cùng trang, không gọi lại
  const appliedQuery = toApiQuery(categoryPath, { ...filters, page: 1 }, 1);
  const isApplied = apiQuery === appliedQuery;
  const debouncedQuery = useDebounced(apiQuery, 250);
  const live = useQuery({
    queryKey: ["listings", debouncedQuery],
    queryFn: ({ signal }) => fetchListingPage(debouncedQuery, signal),
    enabled: open && debouncedQuery !== appliedQuery,
    placeholderData: keepPreviousData,
    // Mặc định thử lại 3 lần (chờ ~7 giây): số đếm chỉ để tham khảo, lỗi thì báo ngay cho khách áp dụng luôn
    retry: false,
  });
  const counting = !isApplied && (live.isFetching || debouncedQuery !== apiQuery);
  // Đếm lỗi: không chặn khách, vẫn cho áp dụng, server sẽ render kết quả thật
  const countFailed = !isApplied && !counting && live.isError;
  const liveFacets = isApplied ? facets : (live.data?.facets ?? facets);
  const liveTotal = isApplied ? totalItems : (live.data?.totalItems ?? totalItems);

  function toggle(group: MultiValueGroup, value: string) {
    setDraft((current) => toggleValue(current, group, value));
  }

  function apply() {
    navigate({ ...effective, page: 1 });
    dialog.current?.close();
  }

  function clearAll() {
    setDraft(clearFilters(draft));
    setPrice({ min: "", max: "" });
  }

  return (
    <dialog
      ref={dialog}
      aria-labelledby={titleId}
      onClose={onClose}
      // Bấm vào nền mờ bên ngoài ngăn kéo thì đóng (sự kiện rơi vào chính <dialog>, không vào nội dung)
      onClick={(event) => {
        if (event.target === event.currentTarget) dialog.current?.close();
      }}
      className="fixed inset-y-0 right-0 left-auto m-0 h-dvh max-h-dvh w-full max-w-md bg-white p-0 text-neutral-900 backdrop:bg-black/40 open:flex open:flex-col"
    >
      <header className="flex items-center justify-between border-b border-neutral-200 px-5 py-4">
        <h2 id={titleId} className="text-lg font-bold">
          Lọc & Sắp xếp
        </h2>
        <button
          type="button"
          onClick={() => dialog.current?.close()}
          aria-label="Đóng"
          className="inline-flex size-10 items-center justify-center rounded-full hover:bg-neutral-100"
        >
          <span aria-hidden="true" className="text-xl">
            ✕
          </span>
        </button>
      </header>

      <div className="flex-1 overflow-y-auto px-5">
        <Section title="Sắp xếp" summary={SORT_LABELS[draft.sort]} defaultOpen>
          <div role="radiogroup" aria-label="Sắp xếp" className="space-y-1">
            {(Object.keys(SORT_LABELS) as ListingSort[]).map((sort) => (
              <label key={sort} className="flex min-h-8 cursor-pointer items-center gap-3 text-sm">
                <input
                  type="radio"
                  name="sort"
                  checked={draft.sort === sort}
                  onChange={() => setDraft({ ...draft, sort })}
                  className="size-4 accent-neutral-900"
                />
                {SORT_LABELS[sort]}
              </label>
            ))}
          </div>
        </Section>

        {liveFacets.subcategory.length > 0 && (
          <Section title="Loại" summary={summaryOf(draft.subcategories.length)} defaultOpen>
            <CheckboxList
              values={liveFacets.subcategory}
              selected={draft.subcategories}
              labelOf={(value) => value.label ?? value.value}
              onToggle={(value) => toggle("subcategories", value)}
            />
          </Section>
        )}

        {liveFacets.size.length > 0 && (
          <Section title="Size" summary={summaryOf(draft.sizes.length)} defaultOpen>
            <div className="grid grid-cols-4 gap-2">
              {liveFacets.size.map((value) => (
                <OptionButton
                  key={value.value}
                  value={value}
                  selected={draft.sizes.includes(value.value)}
                  onToggle={() => toggle("sizes", value.value)}
                  className="h-11 justify-center"
                >
                  {value.value}
                </OptionButton>
              ))}
            </div>
            <p className="mt-2 text-xs text-neutral-500">Ô mờ: size đã hết hàng với các lựa chọn hiện tại.</p>
          </Section>
        )}

        {liveFacets.color.length > 0 && (
          <Section title="Màu" summary={summaryOf(draft.colors.length)} defaultOpen>
            <div className="grid grid-cols-2 gap-2">
              {liveFacets.color.map((value) => (
                <OptionButton
                  key={value.value}
                  value={value}
                  selected={(draft.colors as readonly string[]).includes(value.value)}
                  onToggle={() => toggle("colors", value.value)}
                  className="min-h-11 gap-2 px-2"
                >
                  <ColorSwatch family={value.value} />
                  <span className="flex-1 text-left">{value.label ?? value.value}</span>
                  <span className="text-neutral-500">{value.count}</span>
                </OptionButton>
              ))}
            </div>
          </Section>
        )}

        {liveFacets.gender.length > 0 && (
          <Section title="Đối tượng" summary={summaryOf(draft.genders.length)}>
            <CheckboxList
              values={liveFacets.gender}
              selected={draft.genders}
              labelOf={(value) => GENDER_LABELS[value.value as keyof typeof GENDER_LABELS] ?? value.value}
              onToggle={(value) => toggle("genders", value)}
            />
          </Section>
        )}

        <Section
          title="Khoảng giá"
          summary={priceMin !== undefined || priceMax !== undefined ? "Đã chọn" : undefined}
        >
          <PriceInputs
            price={price}
            onChange={setPrice}
            hint={liveFacets.price}
            error={priceError}
          />
        </Section>
      </div>

      <footer className="grid grid-cols-2 gap-3 border-t border-neutral-200 px-5 py-4">
        {/* Chỉ đọc số cuối cùng cho trình đọc màn hình, không đọc "Đang đếm…" sau mỗi lần chọn */}
        <p aria-live="polite" className="sr-only">
          {counting ? "" : countFailed ? "Không đếm được số sản phẩm." : `${liveTotal} sản phẩm phù hợp.`}
        </p>
        {countFailed && (
          <p className="col-span-2 text-sm text-neutral-600">Không đếm được số sản phẩm, bạn vẫn có thể xem kết quả.</p>
        )}
        <button
          type="button"
          onClick={clearAll}
          className="min-h-12 rounded-full border border-neutral-900 text-sm font-semibold hover:bg-neutral-100"
        >
          Xoá tất cả
        </button>
        <button
          type="button"
          onClick={apply}
          disabled={priceError !== null || (!counting && !countFailed && liveTotal === 0)}
          className="min-h-12 rounded-full bg-neutral-900 text-sm font-semibold text-white hover:bg-neutral-700 disabled:cursor-not-allowed disabled:bg-neutral-400"
        >
          {counting
            ? "Đang đếm…"
            : countFailed
              ? "Xem kết quả"
              : liveTotal === 0
                ? "Không có sản phẩm"
                : `Xem ${liveTotal} sản phẩm`}
        </button>
      </footer>
    </dialog>
  );
}

// ---------------------------------------------------------------------------------------------- khối con

function Section({
  title,
  summary,
  defaultOpen = false,
  children,
}: {
  title: string;
  summary?: string | undefined;
  defaultOpen?: boolean;
  children: ReactNode;
}) {
  return (
    <details open={defaultOpen} className="group border-b border-neutral-200 py-4">
      <summary className="flex min-h-8 cursor-pointer list-none items-center justify-between font-semibold [&::-webkit-details-marker]:hidden">
        <span>{title}</span>
        <span className="flex items-center gap-2 text-sm font-normal text-neutral-500">
          {summary}
          <span aria-hidden="true" className="transition-transform group-open:rotate-180">
            ▾
          </span>
        </span>
      </summary>
      <div className="mt-3">{children}</div>
    </details>
  );
}

/**
 * Ô bấm bật/tắt (`aria-pressed`). Lựa chọn cho 0 kết quả bị vô hiệu (US-02 #4), trừ khi đang chọn: phải bỏ chọn được
 * để thoát. Dùng `aria-disabled` thay cho `disabled` để ô vẫn nhận focus và trình đọc màn hình đọc được lý do.
 */
function OptionButton({
  value,
  selected,
  onToggle,
  className,
  children,
}: {
  value: FacetValue;
  selected: boolean;
  onToggle: () => void;
  className: string;
  children: ReactNode;
}) {
  const disabled = value.count === 0 && !selected;
  return (
    <button
      type="button"
      aria-pressed={selected}
      aria-disabled={disabled}
      onClick={() => {
        if (!disabled) onToggle();
      }}
      className={`flex items-center rounded-md border text-sm ${className} ${
        selected
          ? "border-neutral-900 bg-neutral-900 text-white [&_span]:text-inherit"
          : disabled
            ? "cursor-not-allowed border-neutral-200 text-neutral-400 line-through"
            : "border-neutral-300 hover:border-neutral-900"
      }`}
    >
      {children}
    </button>
  );
}

function CheckboxList({
  values,
  selected,
  labelOf,
  onToggle,
}: {
  values: FacetValue[];
  selected: readonly string[];
  labelOf: (value: FacetValue) => string;
  onToggle: (value: string) => void;
}) {
  return (
    <ul className="space-y-1">
      {values.map((value) => {
        const checked = selected.includes(value.value);
        const disabled = value.count === 0 && !checked;
        return (
          <li key={value.value}>
            <label
              className={`flex min-h-8 items-center gap-3 text-sm ${
                disabled ? "cursor-not-allowed text-neutral-400" : "cursor-pointer"
              }`}
            >
              <input
                type="checkbox"
                checked={checked}
                aria-disabled={disabled}
                onChange={() => {
                  if (!disabled) onToggle(value.value);
                }}
                className="size-4 accent-neutral-900"
              />
              <span className="flex-1">{labelOf(value)}</span>
              <span className="text-neutral-500">{value.count}</span>
            </label>
          </li>
        );
      })}
    </ul>
  );
}

/** Hai ô số thay cho thanh trượt: dùng bằng bàn phím dễ hơn (SRS-FE-02). Gợi ý là giá thấp nhất, cao nhất hiện có. */
function PriceInputs({
  price,
  onChange,
  hint,
  error,
}: {
  price: { min: string; max: string };
  onChange: (next: { min: string; max: string }) => void;
  hint: { min: number; max: number } | undefined;
  error: string | null;
}) {
  const errorId = useId();
  const describedBy = error === null ? undefined : errorId;
  return (
    <div>
      <div className="flex items-center gap-2">
        <label className="flex-1">
          <span className="mb-1 block text-xs text-neutral-600">Từ</span>
          <input
            type="number"
            inputMode="numeric"
            min={0}
            step={1000}
            value={price.min}
            onChange={(event) => onChange({ ...price, min: event.target.value })}
            placeholder={hint === undefined ? undefined : formatPrice(hint.min)}
            aria-invalid={error !== null}
            aria-describedby={describedBy}
            className="w-full rounded-md border border-neutral-300 px-3 py-2 text-sm"
          />
        </label>
        <span aria-hidden="true" className="mt-5">
          –
        </span>
        <label className="flex-1">
          <span className="mb-1 block text-xs text-neutral-600">Đến</span>
          <input
            type="number"
            inputMode="numeric"
            min={0}
            step={1000}
            value={price.max}
            onChange={(event) => onChange({ ...price, max: event.target.value })}
            placeholder={hint === undefined ? undefined : formatPrice(hint.max)}
            aria-invalid={error !== null}
            aria-describedby={describedBy}
            className="w-full rounded-md border border-neutral-300 px-3 py-2 text-sm"
          />
        </label>
      </div>
      {error !== null && (
        <p id={errorId} role="alert" className="mt-2 text-sm text-red-700">
          {error}
        </p>
      )}
    </div>
  );
}

// ---------------------------------------------------------------------------------------------- tiện ích

function summaryOf(count: number): string | undefined {
  return count === 0 ? undefined : `${count} đã chọn`;
}

/** Ô trống hoặc không phải số nguyên không âm thì coi như không đặt đầu đó. */
function toPrice(raw: string): number | undefined {
  return /^\d{1,12}$/.test(raw.trim()) ? Number(raw.trim()) : undefined;
}

function withPrice(filters: ListingFilters, min: number | undefined, max: number | undefined): ListingFilters {
  const next: ListingFilters = { ...filters };
  delete next.priceMin;
  delete next.priceMax;
  return { ...next, ...(min !== undefined && { priceMin: min }), ...(max !== undefined && { priceMax: max }) };
}

/** Giá trị chỉ đổi sau khi đứng yên `delay` ms: gõ giá hay bấm liên tục không gọi API theo từng lần. */
function useDebounced<T>(value: T, delay: number): T {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);
  return debounced;
}

/** Gọi cùng origin qua Nginx (ADR-012); chỉ cần số đếm nên `per_page=1`. */
async function fetchListingPage(query: string, signal: AbortSignal): Promise<ListingPage> {
  const response = await fetch(`/api/v1/listings?${query}`, {
    signal,
    credentials: "same-origin",
    headers: { Accept: "application/json" },
  });
  if (!response.ok) {
    throw new Error(`listings ${response.status}`);
  }
  return (await response.json()) as ListingPage;
}
