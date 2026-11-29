"use client";

// Lỗi khi gọi backend: thông báo + thử lại (SRS-FE-01). Menu và ô tìm kiếm ở layout vẫn hiển thị.
export default function SearchError({ reset }: { error: Error; reset: () => void }) {
  return (
    <main>
      <h1>Không tải được kết quả tìm kiếm</h1>
      <p>Đã có lỗi khi tải trang. Vui lòng thử lại sau ít phút.</p>
      <button type="button" onClick={reset}>
        Thử lại
      </button>
    </main>
  );
}
