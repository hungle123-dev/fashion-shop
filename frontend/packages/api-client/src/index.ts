// Kiểu sinh từ api/openapi.yaml (pnpm gen:api). Không sửa tay schema.d.ts.
import type { components, operations } from "./schema";

export type Status = components["schemas"]["Status"];
export type Problem = components["schemas"]["Problem"];
export type CategoryNode = components["schemas"]["CategoryNode"];
export type CategoryLink = components["schemas"]["CategoryLink"];
export type CategoryFound = components["schemas"]["CategoryFound"];
export type CategoryRedirect = components["schemas"]["CategoryRedirect"];
export type CategoryResolution = components["schemas"]["CategoryResolution"];
export type ColorFamily = components["schemas"]["ColorFamily"];
export type GenderFilter = components["schemas"]["GenderFilter"];
export type ListingPage = components["schemas"]["ListingPage"];
export type ListingItem = components["schemas"]["ListingItem"];
export type ListingFacets = components["schemas"]["ListingFacets"];
export type FacetValue = components["schemas"]["FacetValue"];
export type PriceRange = components["schemas"]["PriceRange"];
export type ListingSort = NonNullable<NonNullable<operations["getListings"]["parameters"]["query"]>["sort"]>;
export type VariantDetail = components["schemas"]["VariantDetail"];
export type StockStatus = components["schemas"]["StockStatus"];
export type StockStatusList = components["schemas"]["StockStatusList"];
export type Province = components["schemas"]["Province"];
export type Ward = components["schemas"]["Ward"];
