import Link from "next/link";

// Trang 404 chung (SRS-FE-04). Link danh mục có sẵn ở menu của layout; ô tìm kiếm thêm ở lát tìm kiếm (FS-16).
export default function NotFound() {
  return (
    <main>
      <h1>Không tìm thấy trang</h1>
      <p>Trang bạn tìm không tồn tại hoặc đã bị ẩn. Hãy chọn một danh mục ở menu phía trên.</p>
      <p>
        <Link href="/">Về trang chủ</Link>
      </p>
    </main>
  );
}
