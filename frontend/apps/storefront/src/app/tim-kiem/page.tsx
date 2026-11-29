import type { CategoryNode, ListingPage } from "@shop/api-client";
import type { Metadata } from "next";
import Link from "next/link";
import { connection } from "next/server";
import { ListingNavigationProvider, PendingArea } from "@/components/listing/listing-navigation";
import { EmptyState, ListingResults } from "@/components/listing/listing-results";
import { ListingToolbar } from "@/components/listing/listing-toolbar";
import { SearchBox } from "@/components/search-box";
import { fetchCategoryTree } from "@/lib/category";
import { searchListings } from "@/lib/listing";
import {
  isFiltered,
  type ListingFilters,
  type ListingScope,
  parseListingParams,
  parseSearchQuery,
  type SearchParams,
  toPageQuery,
} from "@/lib/listing-params";
import { categoryHref, SHOP_NAME } from "@/lib/site";

type Props = { searchParams: Promise<SearchParams> };

const SEARCH_ROUTE = "/tim-kiem";

export async function generateMetadata({ searchParams }: Props): Promise<Metadata> {
  const q = parseSearchQuery(await searchParams);
  return {
    title: q === undefined ? `Tìm kiếm | ${SHOP_NAME}` : `Kết quả cho “${q}” | ${SHOP_NAME}`,
    // US-04 #6: kết quả tìm kiếm không vào chỉ mục (vô số URL, nội dung trùng trang danh mục); vẫn theo link tới sản phẩm
    robots: { index: false, follow: true },
  };
}

/** Trang kết quả tìm kiếm (US-04, SRS-CAT-12). Render trên máy chủ mỗi request, không cache (10-frontend bảng route). */
export default async function SearchPage({ searchParams }: Props) {
  await connection();
  const query = await searchParams;
  const q = parseSearchQuery(query);

  if (q === undefined) {
    // US-04 #4: không có từ khoá thì không gọi API, chỉ mời gõ
    return (
      <main>
        <h1 className="text-2xl font-bold">Tìm kiếm</h1>
        <SearchBox className="mt-4 max-w-xl" />
      </main>
    );
  }

  const filters = parseListingParams(query, "search");
  const listing = await searchListings(q, filters);
  return <SearchView q={q} listing={listing} filters={filters} />;
}

async function SearchView({ q, listing, filters }: { q: string; listing: ListingPage; filters: ListingFilters }) {
  const scope: ListingScope = { kind: "search", q };
  const filtered = isFiltered(filters, "search");
  const showFilters = listing.totalItems > 0 || filtered;
  // Chỉ cần gợi ý danh mục khi không có kết quả nào (US-04 #3)
  const suggestions = listing.totalItems === 0 && !filtered ? await rootCategories() : [];

  return (
    <main>
      <h1 className="text-2xl font-bold">Kết quả cho “{q}”</h1>
      <SearchBox defaultValue={q} className="mt-4 max-w-xl" />

      <ListingNavigationProvider scope={scope} filters={filters}>
        <section aria-labelledby="ket-qua" className="mt-6">
          <h2 id="ket-qua" className="mb-3 text-sm text-neutral-600" aria-live="polite">
            {listing.totalItems} sản phẩm
          </h2>
          {showFilters && <ListingToolbar facets={listing.facets} totalItems={listing.totalItems} />}
          <PendingArea>
            <ListingResults
              listing={listing}
              filters={filters}
              filtered={filtered}
              hrefFor={(next) => searchHref(scope, next)}
              empty={<NoResults q={q} suggestions={suggestions} />}
            />
          </PendingArea>
        </section>
      </ListingNavigationProvider>
    </main>
  );
}

/** US-04 #3: thông báo không có kết quả và gợi ý danh mục cấp 1 (SRS-CAT-12 #6). */
function NoResults({ q, suggestions }: { q: string; suggestions: CategoryNode[] }) {
  return (
    <EmptyState message={`Không tìm thấy sản phẩm nào cho “${q}”. Hãy thử từ khoá khác, hoặc xem các danh mục:`}>
      {suggestions.length > 0 && (
        <ul className="flex flex-wrap justify-center gap-2">
          {suggestions.map((category) => (
            <li key={category.id}>
              <Link
                href={categoryHref(category.path)}
                className="inline-block rounded-full border border-neutral-300 px-4 py-1.5 text-sm font-medium hover:border-neutral-900"
              >
                {category.name}
              </Link>
            </li>
          ))}
        </ul>
      )}
    </EmptyState>
  );
}

/** Gợi ý là phụ: cây lỗi thì chỉ mất gợi ý, thông báo không có kết quả vẫn hiện. */
async function rootCategories(): Promise<CategoryNode[]> {
  try {
    return await fetchCategoryTree();
  } catch {
    return [];
  }
}

function searchHref(scope: ListingScope, filters: ListingFilters): string {
  return `${SEARCH_ROUTE}?${toPageQuery(filters, scope)}`;
}
