"use client";

import type { StockStatusList, VariantDetail } from "@shop/api-client";
import { useQuery } from "@tanstack/react-query";
import { useId, useRef, useState } from "react";
import { allSoldOut, type SizeOption, sizeOptions, stockUrl } from "@/lib/size-options";

/**
 * Chọn size và nút thêm vào giỏ (US-08, SRS-FE-08). Chạy trên trình duyệt, tải sau HTML (SRS-FE-24): tồn kho đổi liên
 * tục nên không nằm trong HTML đã cache 60 giây, mỗi lần mở trang hỏi lại với `no-store`.
 *
 * Chỉ hiện khi `purchasable`: sản phẩm hay màu ngừng bán thì trang không có nút thêm vào giỏ (US-06 #3).
 */
export function PurchasePanel({ skus }: { skus: VariantDetail["skus"] }) {
  const stock = useQuery({
    queryKey: ["stock", skus.map((sku) => sku.skuId)],
    queryFn: async ({ signal }) => {
      const res = await fetch(stockUrl(skus), { cache: "no-store", signal });
      if (!res.ok) {
        throw new Error(`stock ${res.status}`);
      }
      return (await res.json()) as StockStatusList;
    },
    staleTime: 0, // Tồn kho: luôn hỏi lại khi quay lại trang, không dùng kết quả 60 giây mặc định
    retry: 1,
    enabled: skus.length > 0,
  });

  const options = sizeOptions(skus, stock.data ?? null);
  const soldOut = allSoldOut(options);
  const [selected, setSelected] = useState<string | null>(null);
  const [message, setMessage] = useState<{ text: string; error: boolean } | null>(null);
  const groupRef = useRef<HTMLDivElement>(null);
  const labelId = useId();
  const messageId = useId();

  // Size đã chọn mà sau đó tải tình trạng thấy hết hàng thì coi như chưa chọn
  const selectedOption = options.find((option) => option.skuId === selected && option.state !== "OUT_OF_STOCK");

  function choose(option: SizeOption) {
    if (option.state === "OUT_OF_STOCK") {
      return; // US-08 #1: không chọn được; nút vẫn focus được để trình đọc màn hình đọc "hết hàng"
    }
    setSelected(option.skuId);
    setMessage(null);
  }

  function addToCart() {
    if (selectedOption === undefined) {
      // US-08 #3: không gửi, báo lỗi và đưa focus về nhóm size
      setMessage({ text: "Vui lòng chọn size", error: true });
      groupRef.current?.focus();
      return;
    }
    // Giỏ hàng làm ở FS-21: tạm báo cho khách, không gửi đi đâu
    setMessage({ text: `Đã chọn size ${selectedOption.size}. Chức năng giỏ hàng sắp ra mắt.`, error: false });
  }

  return (
    <div className="flex flex-col gap-4">
      <div>
        <div className="flex items-baseline justify-between">
          <p id={labelId} className="text-sm">
            Size{selectedOption !== undefined && <span className="font-medium">: {selectedOption.size}</span>}
          </p>
          {selectedOption?.state === "LOW_STOCK" && (
            <p className="text-sm font-medium text-amber-800">Sắp hết hàng</p>
          )}
        </div>
        <div
          ref={groupRef}
          role="group"
          aria-labelledby={labelId}
          aria-describedby={message?.error ? messageId : undefined}
          aria-busy={stock.isPending && skus.length > 0}
          tabIndex={-1}
          className={`mt-2 flex flex-wrap gap-2 rounded outline-offset-4 ${message?.error ? "outline-2 outline-red-700" : ""}`}
        >
          {options.map((option) => (
            <SizeButton
              key={option.skuId}
              option={option}
              selected={option.skuId === selectedOption?.skuId}
              loading={stock.isPending}
              onChoose={() => choose(option)}
            />
          ))}
        </div>
        {stock.isError && (
          // SRS-FE-01: lỗi có thông báo và nút thử lại; vẫn cho chọn size, backend kiểm khi thêm vào giỏ
          <p className="mt-2 text-sm text-neutral-700">
            Không tải được tình trạng còn hàng.{" "}
            <button type="button" onClick={() => stock.refetch()} className="font-medium underline">
              Thử lại
            </button>
          </p>
        )}
      </div>

      {soldOut ? (
        // US-08 #4
        <button
          type="button"
          disabled
          className="w-full cursor-not-allowed rounded bg-neutral-300 px-4 py-3 font-semibold text-neutral-700"
        >
          Hết hàng
        </button>
      ) : (
        <button
          type="button"
          onClick={addToCart}
          className="w-full rounded bg-neutral-900 px-4 py-3 font-semibold text-white hover:bg-neutral-700"
        >
          Thêm vào giỏ
        </button>
      )}

      {/* Thông báo động đọc bằng vùng aria-live (SRS-FE-02); luôn có trong DOM để trình đọc màn hình bắt được thay đổi */}
      <p
        id={messageId}
        aria-live="polite"
        className={message?.error ? "text-sm font-medium text-red-700" : "text-sm text-neutral-700"}
      >
        {message?.text}
      </p>
    </div>
  );
}

/**
 * Một ô size, kiểu nút bật tắt (`aria-pressed`). Hết hàng: gạch ngang, `aria-disabled` chứ không `disabled`, để vẫn
 * focus được và đọc được lý do (SRS-FE-08). Đang tải: giữ nguyên kích thước ô (không nhảy bố cục), chỉ làm mờ.
 */
function SizeButton({
  option,
  selected,
  loading,
  onChoose,
}: {
  option: SizeOption;
  selected: boolean;
  loading: boolean;
  onChoose: () => void;
}) {
  const out = option.state === "OUT_OF_STOCK";
  const low = option.state === "LOW_STOCK";
  const look = selected
    ? "border-neutral-900 bg-neutral-900 text-white"
    : out
      ? "cursor-not-allowed border-neutral-200 text-neutral-400 line-through"
      : "border-neutral-300 hover:border-neutral-900";

  return (
    <button
      type="button"
      onClick={onChoose}
      aria-pressed={selected}
      aria-disabled={out || undefined}
      className={`relative min-h-11 min-w-12 rounded border px-3 py-2 text-sm ${look} ${loading ? "opacity-60" : ""}`}
    >
      {option.size}
      {out && <span className="sr-only"> (hết hàng)</span>}
      {low && (
        // US-08 #2
        <span
          className={`absolute -top-2 -right-2 rounded px-1 text-[10px] leading-4 font-semibold ${
            selected ? "bg-amber-300 text-neutral-900" : "bg-amber-100 text-amber-900"
          }`}
        >
          Sắp hết
        </span>
      )}
    </button>
  );
}
