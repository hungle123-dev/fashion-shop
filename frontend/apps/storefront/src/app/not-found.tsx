import Link from "next/link";
import { SearchBox } from "@/components/search-box";

// Trang 404 chung (SRS-FE-04): ô tìm kiếm và link danh mục (menu ở layout).
export default function NotFound() {
  return (
    <main>
      <h1>Không tìm thấy trang</h1>
      <p>Trang bạn tìm không tồn tại hoặc đã bị ẩn. Hãy tìm sản phẩm hoặc chọn một danh mục ở menu phía trên.</p>
      <SearchBox className="my-4 max-w-xl" />
      <p>
        <Link href="/">Về trang chủ</Link>
      </p>
    </main>
  );
}
