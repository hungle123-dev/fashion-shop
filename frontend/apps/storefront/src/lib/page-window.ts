/**
 * Các ô của thanh phân trang: trang đầu, trang cuối và hai trang quanh trang hiện tại; chỗ bỏ bớt là "gap" (hiện "…").
 * Khoảng trống chỉ một trang thì hiện luôn số trang đó, vì "…" chiếm chỗ bằng đúng một ô.
 *
 * Ví dụ trang 6/20 → 1 … 5 6 7 … 20; trang 3/20 → 1 2 3 4 … 20.
 */
export function pageWindow(page: number, totalPages: number): (number | "gap")[] {
  const pages = new Set([1, totalPages, page - 1, page, page + 1].filter((n) => n >= 1 && n <= totalPages));
  const sorted = [...pages].sort((a, b) => a - b);
  const result: (number | "gap")[] = [];
  for (const [index, n] of sorted.entries()) {
    const previous = sorted[index - 1];
    if (previous !== undefined && n - previous > 1) {
      result.push(n - previous === 2 ? n - 1 : "gap");
    }
    result.push(n);
  }
  return result;
}
