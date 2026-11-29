// Định dạng dùng chung cho storefront và admin (SRS 10 mục 1, NFR-LOC-01).

const VND = new Intl.NumberFormat("vi-VN", { maximumFractionDigits: 0 });

/** Tiền VND: `1250000` → `1.250.000₫`. */
export function formatPrice(amount: number): string {
  return `${VND.format(amount)}₫`;
}
