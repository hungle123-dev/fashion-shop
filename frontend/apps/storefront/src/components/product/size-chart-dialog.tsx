"use client";

import type { VariantDetail } from "@shop/api-client";
import { useId, useRef } from "react";

type SizeChart = NonNullable<VariantDetail["sizeChart"]>;

/**
 * Nút "Hướng dẫn chọn size" và bảng size trong hộp thoại (US-09 #1). Trang chỉ đặt component này khi sản phẩm có
 * bảng size (US-09 #2).
 *
 * - Bảng nằm sẵn trong HTML (đến cùng API chi tiết, cache cùng trang): bấm là hiện, không chờ tải.
 * - `<dialog>` + `showModal()`: trình duyệt giữ focus bên trong, đóng bằng Esc, làm phần trang phía sau trơ
 *   (SRS-FE-02). Đóng xong trả focus về nút đã mở.
 * - `<table>` có `<caption>` và `<th scope>`: trình đọc màn hình đọc được "Ngực (cm), M: 91 - 96" chứ không chỉ con số.
 * - Bảng rộng hơn màn hình 360 px thì chỉ khung bảng cuộn ngang, trang không cuộn ngang (SRS-FE-03).
 */
export function SizeChartDialog({ chart }: { chart: SizeChart }) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const openerRef = useRef<HTMLButtonElement>(null);
  const titleId = useId();
  const [sizeHeader, ...measureHeaders] = chart.columns;

  return (
    <>
      <button
        ref={openerRef}
        type="button"
        onClick={() => dialogRef.current?.showModal()}
        className="text-sm underline underline-offset-2 hover:text-neutral-600"
      >
        Hướng dẫn chọn size
      </button>

      <dialog
        ref={dialogRef}
        aria-labelledby={titleId}
        onClose={() => openerRef.current?.focus()}
        // Bấm ra vùng tối quanh hộp thoại (chính phần tử dialog) thì đóng
        onClick={(event) => {
          if (event.target === event.currentTarget) {
            dialogRef.current?.close();
          }
        }}
        className="m-auto w-[calc(100vw-2rem)] max-w-lg rounded-lg p-0 backdrop:bg-black/60"
      >
        <div className="p-5">
          <div className="flex items-start justify-between gap-4">
            <h2 id={titleId} className="text-lg font-semibold">
              Hướng dẫn chọn size
            </h2>
            <button
              type="button"
              onClick={() => dialogRef.current?.close()}
              className="rounded px-2 py-1 text-sm font-medium hover:bg-neutral-100"
            >
              Đóng
            </button>
          </div>

          <div className="mt-4 overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <caption className="mb-2 text-left text-neutral-700">{chart.name}</caption>
              <thead>
                <tr className="border-b border-neutral-300">
                  <th scope="col" className="py-2 pr-4 font-semibold">
                    {sizeHeader}
                  </th>
                  {measureHeaders.map((header) => (
                    <th key={header} scope="col" className="py-2 pr-4 font-semibold whitespace-nowrap">
                      {header}
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {chart.rows.map(([size, ...measures]) => (
                  <tr key={size} className="border-b border-neutral-200 last:border-0">
                    {/* Cột đầu là tiêu đề của dòng: trình đọc màn hình đọc kèm size cho từng ô số đo */}
                    <th scope="row" className="py-2 pr-4 font-semibold">
                      {size}
                    </th>
                    {measures.map((value, index) => (
                      <td key={measureHeaders[index] ?? index} className="py-2 pr-4 whitespace-nowrap">
                        {value}
                      </td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </dialog>
    </>
  );
}
