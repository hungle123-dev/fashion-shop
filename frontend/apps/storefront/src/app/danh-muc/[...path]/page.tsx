import type { CategoryFound, ListingPage } from "@shop/api-client";
import type { Metadata } from "next";
import Link from "next/link";
import { notFound, permanentRedirect } from "next/navigation";
import { connection } from "next/server";
import { ListingNavigationProvider, PendingArea } from "@/components/listing/listing-navigation";
import { EmptyState, ListingResults } from "@/components/listing/listing-results";
import { ListingToolbar } from "@/components/listing/listing-toolbar";
import { resolveCategory } from "@/lib/category";
import { fetchListings } from "@/lib/listing";
import {
  clearFilters,
  isFiltered,
  type ListingFilters,
  type ListingScope,
  parseListingParams,
  type SearchParams,
  toPageQuery,
} from "@/lib/listing-params";
import { categoryHref, SHOP_NAME } from "@/lib/site";

type Props = {
  params: Promise<{ path: string[] }>;
  searchParams: Promise<SearchParams>;
};

// SRS-FE-24: KHÔNG thêm loading.tsx hay <Suspense> quanh lời gọi resolve. HTML đã bắt đầu gửi thì notFound() và
// permanentRedirect() không đổi được mã HTTP nữa: path cũ sẽ trả 200 thay vì 308, danh mục ẩn trả 200 thay vì 404.

export async function generateMetadata({ params, searchParams }: Props): Promise<Metadata> {
  await connection(); // SRS-FE-25: không gọi API lúc build
  const result = await resolveCategory((await params).path);
  if (result === null || "redirectTo" in result) {
    return {}; // Trang sẽ là 404 hoặc chuyển hướng, metadata không dùng tới
  }
  const filters = parseListingParams(await searchParams, "category");
  const filtered = isFiltered(filters, "category");
  // Cùng URL, cùng tuỳ chọn cache với lời gọi trong trang: Next.js chỉ gọi backend một lần mỗi request
  const listing = await fetchListings(result.id, result.path, filters);
  // Trang vượt quá số trang chỉ là link cũ, không có nội dung để index
  const beyondLastPage = listing !== null && listing.items.length === 0 && listing.totalItems > 0;
  return {
    // SRS-FE-16: giá trị admin đặt, chưa đặt thì dựng mặc định
    title: result.seoTitle ?? `${result.name} | ${SHOP_NAME}`,
    description: result.seoDescription ?? `Mua sắm ${result.name} tại ${SHOP_NAME}.`,
    // SRS-FE-07: trang có lọc hay sắp khác mặc định không vào chỉ mục, canonical về danh mục chưa lọc.
    // Trang ≥ 2 không lọc vẫn index, canonical là chính nó (có ?trang=n)
    alternates: {
      canonical: pageHref(
        result.path,
        filtered || beyondLastPage ? clearFilters({ ...filters, sort: "NEWEST" }) : onlyPage(filters),
      ),
    },
    robots: filtered || beyondLastPage ? { index: false, follow: true } : undefined,
  };
}

export default async function CategoryPage({ params, searchParams }: Props) {
  await connection();
  const query = await searchParams;
  const result = await resolveCategory((await params).path);

  if (result === null) {
    notFound(); // US-01 #3: không có, hoặc danh mục (hay tổ tiên) đang ẩn → HTTP 404 thật (SRS-FE-04)
  }
  if ("redirectTo" in result) {
    // US-29 #3: path cũ → 308, giữ nguyên query string (bộ lọc, trang) của URL cũ (SRS-FE-04, SRS-DEC-10)
    permanentRedirect(result.redirectTo + toQueryString(query));
  }

  const filters = parseListingParams(query, "category");
  const listing = await fetchListings(result.id, result.path, filters);
  if (listing === null) {
    notFound(); // Danh mục vừa bị ẩn giữa hai lời gọi
  }

  return <CategoryView category={result} listing={listing} filters={filters} />;
}

function CategoryView({
  category,
  listing,
  filters,
}: {
  category: CategoryFound;
  listing: ListingPage;
  filters: ListingFilters;
}) {
  const filtered = isFiltered(filters, "category");
  const scope: ListingScope = { kind: "category", path: category.path };
  // Danh mục trống hẳn (không phải do lọc) thì bộ lọc không có gì để chọn
  const showFilters = listing.totalItems > 0 || filtered;

  return (
    <main>
      <Breadcrumb category={category} />
      <h1 className="mt-2 text-2xl font-bold">{category.name}</h1>
      {category.children.length > 0 && (
        <nav aria-label="Danh mục con" className="mt-3">
          <ul className="flex flex-wrap gap-2">
            {category.children.map((child) => (
              <li key={child.id}>
                <Link
                  href={categoryHref(child.path)}
                  className="inline-block rounded-full border border-neutral-300 px-3 py-1 text-sm hover:border-neutral-900"
                >
                  {child.name}
                </Link>
              </li>
            ))}
          </ul>
        </nav>
      )}

      <ListingNavigationProvider scope={scope} filters={filters}>
        <section aria-labelledby="ket-qua" className="mt-6">
          {/* US-01 #2: tổng số kết quả; đọc lại cho trình đọc màn hình khi bộ lọc đổi */}
          <h2 id="ket-qua" className="mb-3 text-sm text-neutral-600" aria-live="polite">
            {listing.totalItems} sản phẩm
          </h2>
          {showFilters && <ListingToolbar facets={listing.facets} totalItems={listing.totalItems} />}
          <PendingArea>
            <ListingResults
              listing={listing}
              filters={filters}
              filtered={filtered}
              hrefFor={(next) => pageHref(category.path, next)}
              empty={
                <EmptyState message="Danh mục này chưa có sản phẩm.">
                  <Link href="/" className="font-medium underline">
                    Về trang chủ
                  </Link>
                </EmptyState>
              }
            />
          </PendingArea>
        </section>
      </ListingNavigationProvider>
    </main>
  );
}

/** US-01 #6: mỗi cấp bấm được; cấp cuối là trang hiện tại (`aria-current`). */
function Breadcrumb({ category }: { category: CategoryFound }) {
  const last = category.breadcrumb.length - 1;
  return (
    <nav aria-label="Breadcrumb" className="text-sm text-neutral-600">
      <ol className="flex flex-wrap gap-1">
        {category.breadcrumb.map((link, index) => (
          <li key={link.path} className="flex gap-1">
            {index > 0 && <span aria-hidden="true">/</span>}
            <Link
              href={categoryHref(link.path)}
              aria-current={index === last ? "page" : undefined}
              className={index === last ? "font-medium text-neutral-900" : "hover:underline"}
            >
              {link.name}
            </Link>
          </li>
        ))}
      </ol>
    </nav>
  );
}

/** URL trang danh mục với bộ lọc, theo thứ tự tham số cố định của `toPageQuery`. */
function pageHref(categoryPath: string, filters: ListingFilters): string {
  const query = toPageQuery(filters, { kind: "category", path: categoryPath });
  return query === "" ? categoryHref(categoryPath) : `${categoryHref(categoryPath)}?${query}`;
}

/** Giữ mỗi số trang, bỏ mọi thứ khác: canonical của trang ≥ 2 chưa lọc. */
function onlyPage(filters: ListingFilters): ListingFilters {
  return { ...clearFilters(filters), sort: "NEWEST", page: filters.page };
}

function toQueryString(searchParams: SearchParams): string {
  const query = new URLSearchParams();
  for (const [name, value] of Object.entries(searchParams)) {
    // Tham số lặp (?size=M&size=L, SRS-FE-06) đến dưới dạng mảng: giữ đủ từng giá trị
    for (const item of Array.isArray(value) ? value : value === undefined ? [] : [value]) {
      query.append(name, item);
    }
  }
  const text = query.toString();
  return text === "" ? "" : `?${text}`;
}
