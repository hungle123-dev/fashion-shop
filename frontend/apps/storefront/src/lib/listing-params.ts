import type { ColorFamily, GenderFilter, ListingSort } from "@shop/api-client";

// Tham số URL của trang danh mục và trang tìm kiếm (SRS-FE-06): tiếng Việt không dấu để khách đọc và chia sẻ được (US-02 #6).
// File này là "luật" duy nhất đổi qua lại giữa ba dạng: URL của khách ↔ bộ lọc ↔ query của API (SRS-CAT-11).
// Hàm thuần, không gọi mạng, để test bằng Vitest.

export type SearchParams = Record<string, string | string[] | undefined>;

/**
 * Phạm vi của danh sách: một danh mục, hoặc một từ khoá (trang `/tim-kiem`). Phạm vi không phải bộ lọc: "Xoá tất cả"
 * giữ nguyên nó, và facet tính trong phạm vi (SRS-CAT-12 #5).
 */
export type ListingScope = { kind: "category"; path: string } | { kind: "search"; q: string };

export type ScopeKind = ListingScope["kind"];

export type ListingFilters = {
  sizes: string[];
  colors: ColorFamily[];
  priceMin?: number;
  priceMax?: number;
  genders: GenderFilter[];
  /** Slug danh mục con trực tiếp. */
  subcategories: string[];
  sort: ListingSort;
  /** Bắt đầu từ 1. */
  page: number;
};

/** Thứ tự cũng là thứ tự 14 nhóm màu của backend (SRS-CAT-03). */
export const COLOR_SLUGS: Record<ColorFamily, string> = {
  BLACK: "den",
  WHITE: "trang",
  GREY: "xam",
  BEIGE: "be",
  BROWN: "nau",
  RED: "do",
  PINK: "hong",
  ORANGE: "cam",
  YELLOW: "vang",
  GREEN: "xanh-la",
  BLUE: "xanh-duong",
  NAVY: "xanh-navy",
  PURPLE: "tim",
  MULTI: "nhieu-mau",
};

export const GENDER_SLUGS: Record<GenderFilter, string> = { MEN: "nam", WOMEN: "nu", KIDS: "tre-em" };

/** Nhãn đối tượng: API không trả label cho facet gender, frontend tự dịch (SRS-CAT-11). */
export const GENDER_LABELS: Record<GenderFilter, string> = { MEN: "Nam", WOMEN: "Nữ", KIDS: "Trẻ em" };

export const SORT_SLUGS: Record<ListingSort, string> = {
  NEWEST: "moi-nhat",
  PRICE_ASC: "gia-tang",
  PRICE_DESC: "gia-giam",
  RELEVANCE: "lien-quan",
};

export const SORT_LABELS: Record<ListingSort, string> = {
  NEWEST: "Mới nhất",
  PRICE_ASC: "Giá tăng dần",
  PRICE_DESC: "Giá giảm dần",
  RELEVANCE: "Liên quan nhất",
};

/** Cách sắp chọn được: "Liên quan nhất" chỉ có nghĩa khi có từ khoá (API trả 400 nếu thiếu `q`). */
export function sortOptions(kind: ScopeKind): ListingSort[] {
  return kind === "search"
    ? ["RELEVANCE", "NEWEST", "PRICE_ASC", "PRICE_DESC"]
    : ["NEWEST", "PRICE_ASC", "PRICE_DESC"];
}

/** Danh mục mặc định mới nhất (US-03 #1), tìm kiếm mặc định liên quan nhất (SRS-CAT-12 #4). */
export function defaultSort(kind: ScopeKind): ListingSort {
  return kind === "search" ? "RELEVANCE" : "NEWEST";
}

/** US-04 #5: chỉ dùng 100 ký tự đầu, khớp `maxlength` của ô tìm kiếm và giới hạn của backend. */
export const MAX_QUERY_LENGTH = 100;

// Giới hạn khớp kiểm dữ liệu vào của API (SRS-CAT-11): giá trị vượt giới hạn bị bỏ ở đây để API không trả 400
const MAX_VALUES = 20;
const MAX_SIZE_LENGTH = 20;
const MAX_PAGE = 10_000;
const SUBCATEGORY_SLUG = /^[a-z0-9]+(?:-[a-z0-9]+)*$/;
const PRICE_RANGE = /^(\d{0,12})-(\d{0,12})$/;

/**
 * Đọc URL của khách thành bộ lọc. Giá trị lạ (gõ tay, link cũ) thì **bỏ qua**, không báo lỗi: khách vẫn thấy trang,
 * chỉ thiếu bộ lọc đó. Nhờ vậy giá trị gửi lên API luôn hợp lệ (API trả 400 cho giá trị lạ).
 */
export function parseListingParams(params: SearchParams, kind: ScopeKind): ListingFilters {
  const price = parsePrice(first(params.gia));
  return {
    sizes: unique(all(params.size).map((size) => size.trim()))
      .filter((size) => size.length > 0 && size.length <= MAX_SIZE_LENGTH)
      .slice(0, MAX_VALUES),
    colors: fromSlugs(all(params.mau), COLOR_SLUGS),
    ...price,
    genders: fromSlugs(all(params["doi-tuong"]), GENDER_SLUGS),
    subcategories: unique(all(params.loai))
      .filter((slug) => slug.length <= 100 && SUBCATEGORY_SLUG.test(slug))
      .slice(0, MAX_VALUES),
    sort: parseSort(first(params["sap-xep"]), kind),
    page: parsePage(first(params.trang)),
  };
}

/**
 * Từ khoá của trang `/tim-kiem`: bỏ khoảng trắng đầu cuối, cắt còn 100 ký tự (US-04 #5). Không còn chữ nào (rỗng, chỉ
 * khoảng trắng, chỉ dấu kết hợp) thì `undefined`: trang không gọi API, vì API trả 400 cho từ khoá rỗng (SRS-CAT-12).
 */
export function parseSearchQuery(params: SearchParams): string | undefined {
  // Cắt theo code point (Array.from) như backend, để không chẻ đôi một emoji
  const q = Array.from((first(params.q) ?? "").trim())
    .slice(0, MAX_QUERY_LENGTH)
    .join("")
    .trim();
  const letters = q.normalize("NFD").replace(/\p{M}/gu, "").trim();
  return letters === "" ? undefined : q;
}

/**
 * Bộ lọc thành query string của trang (không có `?`). Bỏ giá trị mặc định (cách sắp mặc định của phạm vi, `trang=1`)
 * và luôn ghi theo một thứ tự cố định (từ khoá đầu tiên): cùng bộ lọc thì cùng URL, cache và link chia sẻ khớp nhau. Màu, đối tượng theo thứ tự
 * enum; size, danh mục con không có thứ tự sẵn ở đây nên sắp theo mã ký tự (chỉ cần cố định, thứ tự hiển thị do facet
 * quyết định).
 */
export function toPageQuery(filters: ListingFilters, scope: ListingScope): string {
  const query = new URLSearchParams();
  if (scope.kind === "search") query.set("q", scope.q);
  for (const size of [...filters.sizes].sort()) query.append("size", size);
  for (const color of sortBy(filters.colors, COLOR_SLUGS)) query.append("mau", COLOR_SLUGS[color]);
  if (filters.priceMin !== undefined || filters.priceMax !== undefined) {
    query.set("gia", `${filters.priceMin ?? ""}-${filters.priceMax ?? ""}`);
  }
  for (const gender of sortBy(filters.genders, GENDER_SLUGS)) query.append("doi-tuong", GENDER_SLUGS[gender]);
  for (const slug of [...filters.subcategories].sort()) query.append("loai", slug);
  if (filters.sort !== defaultSort(scope.kind)) query.set("sap-xep", SORT_SLUGS[filters.sort]);
  if (filters.page > 1) query.set("trang", String(filters.page));
  return query.toString();
}

/** Bộ lọc thành query của `GET /api/v1/listings` (tên snake_case, SRS-CAT-11, 12). */
export function toApiQuery(scope: ListingScope, filters: ListingFilters, perPage: number): string {
  const query = new URLSearchParams(scope.kind === "category" ? { category_path: scope.path } : { q: scope.q });
  for (const size of filters.sizes) query.append("size", size);
  for (const color of filters.colors) query.append("color", color);
  if (filters.priceMin !== undefined) query.set("price_min", String(filters.priceMin));
  if (filters.priceMax !== undefined) query.set("price_max", String(filters.priceMax));
  for (const gender of filters.genders) query.append("gender", gender);
  for (const slug of filters.subcategories) query.append("subcategory", slug);
  query.set("sort", filters.sort);
  query.set("page", String(filters.page));
  query.set("per_page", String(perPage));
  return query.toString();
}

/** Có bộ lọc hoặc sắp xếp khác mặc định: trang là `noindex`, canonical về danh mục chưa lọc (SRS-FE-07). */
export function isFiltered(filters: ListingFilters, kind: ScopeKind): boolean {
  return (
    filters.sizes.length > 0 ||
    filters.colors.length > 0 ||
    filters.priceMin !== undefined ||
    filters.priceMax !== undefined ||
    filters.genders.length > 0 ||
    filters.subcategories.length > 0 ||
    filters.sort !== defaultSort(kind)
  );
}

/** Bỏ mọi bộ lọc, giữ cách sắp (US-02 #5 "Xoá tất cả"). Từ khoá thuộc phạm vi nên cũng giữ (SRS-FE-06). */
export function clearFilters(filters: ListingFilters): ListingFilters {
  return { sizes: [], colors: [], genders: [], subcategories: [], sort: filters.sort, page: 1 };
}

/** Các nhóm lọc chọn được nhiều giá trị. */
export type MultiValueGroup = "sizes" | "colors" | "genders" | "subcategories";

/** Bật hoặc tắt một giá trị trong nhóm lặp; đổi bộ lọc thì về trang 1 (SRS-FE-06). */
export function toggleValue(filters: ListingFilters, group: MultiValueGroup, value: string): ListingFilters {
  const current: readonly string[] = filters[group];
  const next = current.includes(value) ? current.filter((item) => item !== value) : [...current, value];
  // value đến từ facet của API nên luôn thuộc đúng kiểu của nhóm
  return { ...filters, [group]: next, page: 1 } as ListingFilters;
}

// ---------------------------------------------------------------------------------------------- nội bộ

function all(value: string | string[] | undefined): string[] {
  return value === undefined ? [] : Array.isArray(value) ? value : [value];
}

function first(value: string | string[] | undefined): string | undefined {
  return all(value)[0];
}

function unique(values: string[]): string[] {
  return [...new Set(values)];
}

function fromSlug<T extends string>(slug: string | undefined, slugs: Record<T, string>): T | undefined {
  return (Object.keys(slugs) as T[]).find((key) => slugs[key] === slug);
}

function fromSlugs<T extends string>(values: string[], slugs: Record<T, string>): T[] {
  return unique(values)
    .map((slug) => fromSlug(slug, slugs))
    .filter((key): key is T => key !== undefined);
}

function sortBy<T extends string>(values: T[], order: Record<T, string>): T[] {
  const keys = Object.keys(order) as T[];
  return [...values].sort((a, b) => keys.indexOf(a) - keys.indexOf(b));
}

/** `gia=500000-1000000`; một đầu được bỏ trống (`500000-`, `-1000000`). Khoảng ngược thì bỏ cả bộ lọc giá. */
function parsePrice(raw: string | undefined): Pick<ListingFilters, "priceMin" | "priceMax"> {
  const match = raw === undefined ? null : PRICE_RANGE.exec(raw);
  if (match === null) return {};
  const min = match[1] === "" ? undefined : Number(match[1]);
  const max = match[2] === "" ? undefined : Number(match[2]);
  if (min !== undefined && max !== undefined && min > max) return {};
  return { ...(min !== undefined && { priceMin: min }), ...(max !== undefined && { priceMax: max }) };
}

/** Cách sắp lạ, hoặc "liên quan nhất" ở trang danh mục (không có từ khoá để so), thì về mặc định. */
function parseSort(slug: string | undefined, kind: ScopeKind): ListingSort {
  const sort = fromSlug(slug, SORT_SLUGS);
  return sort !== undefined && sortOptions(kind).includes(sort) ? sort : defaultSort(kind);
}

function parsePage(raw: string | undefined): number {
  if (raw === undefined || !/^\d{1,5}$/.test(raw)) return 1;
  const page = Number(raw);
  return page >= 1 && page <= MAX_PAGE ? page : 1;
}
