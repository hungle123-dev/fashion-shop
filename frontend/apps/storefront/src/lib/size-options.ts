import type { StockStatus, StockStatusList, VariantDetail } from "@shop/api-client";

/** Tình trạng một size trên màn hình. `UNKNOWN`: chưa tải được tồn kho, vẫn cho chọn. */
export type SizeState = StockStatus | "UNKNOWN";

export type SizeOption = { skuId: string; size: string; state: SizeState };

/**
 * Ghép danh sách size của trang với tình trạng từ `GET /api/v1/stock` (US-08). SKU không có trong kết quả coi là hết
 * hàng: SRS-INV-05 không trả SKU chưa từng có dòng tồn kho, tức là chưa nhập hàng lần nào.
 *
 * `stock` là `null` khi chưa có (đang tải hoặc lỗi): mọi size `UNKNOWN`, không chặn khách chỉ vì API tồn kho chậm;
 * thêm vào giỏ vẫn kiểm lại ở backend.
 */
export function sizeOptions(skus: VariantDetail["skus"], stock: StockStatusList | null): SizeOption[] {
  if (stock === null) {
    return skus.map((sku) => ({ ...sku, state: "UNKNOWN" }));
  }
  const bySku = new Map(stock.items.map((item) => [item.skuId, item.status]));
  return skus.map((sku) => ({ ...sku, state: bySku.get(sku.skuId) ?? "OUT_OF_STOCK" }));
}

/** US-08 #4: đã biết tình trạng và không size nào còn. Chưa biết thì không kết luận là hết. */
export function allSoldOut(options: SizeOption[]): boolean {
  return options.length > 0 && options.every((option) => option.state === "OUT_OF_STOCK");
}

/** URL gọi tồn kho: lặp `sku_id` cho từng SKU (OpenAPI, style form explode). */
export function stockUrl(skus: VariantDetail["skus"]): string {
  const query = new URLSearchParams();
  for (const sku of skus) {
    query.append("sku_id", sku.skuId);
  }
  return `/api/v1/stock?${query.toString()}`;
}
