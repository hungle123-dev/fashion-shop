import type { VariantDetail } from "@shop/api-client";
import Link from "next/link";

/**
 * Ô chọn màu (US-07). Mỗi màu là một trang riêng nên mỗi ô là một link thật: bấm là sang URL của màu đó (US-07 #2),
 * máy tìm kiếm đi theo được, không cần JavaScript. Danh sách màu backend đã lọc theo luật hiển thị (US-07 #3).
 *
 * Màu hiện tại được đánh dấu bằng viền đậm và `aria-current` (US-07 #1). Mỗi ô có tên màu dạng chữ cho trình đọc màn
 * hình và `title` khi rê chuột (SRS-FE-02: không chỉ dựa vào màu sắc); tên màu đang chọn còn hiện ngay trên hàng ô.
 */
export function ColorPicker({ colors, colorName }: { colors: VariantDetail["colors"]; colorName: string }) {
  return (
    <div>
      <p className="text-sm">
        Màu: <span className="font-medium">{colorName}</span>
      </p>
      {colors.length > 1 && (
        <ul className="mt-2 flex flex-wrap gap-2" aria-label="Chọn màu">
          {colors.map((color) => (
            <li key={color.variantCode}>
              <Link
                href={color.path}
                aria-current={color.current ? "page" : undefined}
                title={color.colorName}
                className={`flex size-10 items-center justify-center rounded-full border-2 ${
                  color.current ? "border-neutral-900" : "border-transparent hover:border-neutral-400"
                }`}
              >
                <span
                  aria-hidden="true"
                  className="size-8 rounded-full border border-neutral-300"
                  style={{ background: color.colorHex }}
                />
                <span className="sr-only">{color.colorName}</span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
