"use client";

// Lỗi khi gọi backend: thông báo + thử lại (SRS-FE-01). Menu và ô tìm kiếm ở layout vẫn hiển thị.
// 404 không tới đây: trang gọi notFound() và Next.js hiện not-found.tsx.
export default function ProductError({ reset }: { error: Error; reset: () => void }) {
  return (
    <main>
      <h1>Không tải được sản phẩm</h1>
      <p>Đã có lỗi khi tải trang. Vui lòng thử lại sau ít phút.</p>
      <button type="button" onClick={reset}>
        Thử lại
      </button>
    </main>
  );
}
