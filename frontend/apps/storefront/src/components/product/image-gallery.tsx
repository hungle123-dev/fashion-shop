"use client";

import type { VariantDetail } from "@shop/api-client";
import Image from "next/image";
import { useRef, useState } from "react";

type GalleryImage = VariantDetail["images"][number];

/**
 * Ảnh của một màu theo thứ tự (US-06 #1, #4, #5).
 *
 * - Điện thoại: một hàng vuốt ngang, mỗi ảnh rộng bằng màn hình, dừng đúng từng ảnh (CSS scroll-snap, không cần thư
 *   viện). Máy tính: lưới hai cột.
 * - Bấm ảnh mở hộp thoại phóng to bằng `<dialog>` + `showModal()`: trình duyệt tự giữ focus bên trong, đóng bằng Esc
 *   và làm phần còn lại của trang trơ (SRS-FE-02). Đóng xong trả focus về đúng ảnh đã bấm.
 * - Ảnh đầu `priority`: đó là ảnh lớn nhất màn hình đầu (LCP), tải sớm thay vì chờ lazy-load.
 */
export function ImageGallery({ images, productName }: { images: GalleryImage[]; productName: string }) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  const openerRef = useRef<HTMLButtonElement | null>(null);
  const [zoomed, setZoomed] = useState(0);

  function open(index: number, opener: HTMLButtonElement) {
    openerRef.current = opener;
    setZoomed(index);
    dialogRef.current?.showModal();
  }

  function step(delta: number) {
    setZoomed((current) => (current + delta + images.length) % images.length);
  }

  const current = images[zoomed] ?? images[0];

  return (
    <section aria-label={`Ảnh ${productName}`}>
      <ul className="-mx-4 flex snap-x snap-mandatory overflow-x-auto sm:mx-0 md:grid md:grid-cols-2 md:gap-2 md:overflow-visible">
        {images.map((image, index) => (
          <li key={image.url} className="w-full shrink-0 snap-center md:w-auto">
            <button
              type="button"
              onClick={(event) => open(index, event.currentTarget)}
              className="relative block aspect-[4/5] w-full cursor-zoom-in overflow-hidden bg-neutral-100 md:rounded-md"
            >
              <Image
                src={image.url}
                alt={image.alt}
                fill
                unoptimized
                priority={index === 0}
                sizes="(min-width: 768px) 30vw, 100vw"
                className="object-cover"
              />
              <span className="sr-only">
                Phóng to ảnh {index + 1} trên {images.length}
              </span>
            </button>
          </li>
        ))}
      </ul>
      {images.length > 1 && (
        <p className="mt-2 text-center text-xs text-neutral-600 md:hidden" aria-hidden="true">
          Vuốt để xem {images.length} ảnh
        </p>
      )}

      <dialog
        ref={dialogRef}
        aria-label={`Ảnh phóng to ${productName}`}
        onClose={() => openerRef.current?.focus()}
        // Bấm ra vùng tối quanh ảnh (chính phần tử dialog) thì đóng, bấm trong ảnh thì không
        onClick={(event) => {
          if (event.target === event.currentTarget) {
            dialogRef.current?.close();
          }
        }}
        className="m-auto max-h-none max-w-none bg-transparent p-0 backdrop:bg-black/80"
      >
        {current !== undefined && (
          <div className="relative flex h-dvh w-screen items-center justify-center p-4">
            <Image
              src={current.url}
              alt={current.alt}
              width={current.width}
              height={current.height}
              unoptimized
              className="max-h-full w-auto max-w-full object-contain"
            />
            <p className="absolute bottom-4 left-1/2 -translate-x-1/2 rounded bg-black/60 px-2 py-1 text-sm text-white">
              {zoomed + 1} / {images.length}
            </p>
            {images.length > 1 && (
              <>
                <button
                  type="button"
                  onClick={() => step(-1)}
                  className="absolute top-1/2 left-2 -translate-y-1/2 rounded-full bg-white px-3 py-2 font-semibold"
                >
                  <span aria-hidden="true">‹</span>
                  <span className="sr-only">Ảnh trước</span>
                </button>
                <button
                  type="button"
                  onClick={() => step(1)}
                  className="absolute top-1/2 right-2 -translate-y-1/2 rounded-full bg-white px-3 py-2 font-semibold"
                >
                  <span aria-hidden="true">›</span>
                  <span className="sr-only">Ảnh sau</span>
                </button>
              </>
            )}
            <button
              type="button"
              onClick={() => dialogRef.current?.close()}
              className="absolute top-4 right-4 rounded-full bg-white px-3 py-1.5 text-sm font-semibold"
            >
              Đóng
            </button>
          </div>
        )}
      </dialog>
    </section>
  );
}
