import type { SearchParams } from "@/lib/listing-params";

/**
 * Dựng lại query string của URL hiện tại, kèm dấu `?` (rỗng thì trả ""). Dùng khi chuyển hướng 308 để giữ nguyên
 * tham số của URL cũ (SRS-FE-04): bộ lọc, trang, tham số theo dõi chiến dịch.
 */
export function toQueryString(searchParams: SearchParams): string {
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
