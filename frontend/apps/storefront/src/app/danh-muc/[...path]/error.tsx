"use client";

// Lỗi khi gọi backend (không phải 404): thông báo + thử lại (SRS-FE-01). Menu ở layout vẫn hiển thị.
export default function CategoryError({ reset }: { error: Error; reset: () => void }) {
  return (
    <main>
      <h1>Không tải được danh mục</h1>
      <p>Đã có lỗi khi tải trang. Vui lòng thử lại sau ít phút.</p>
      <button type="button" onClick={reset}>
        Thử lại
      </button>
    </main>
  );
}
