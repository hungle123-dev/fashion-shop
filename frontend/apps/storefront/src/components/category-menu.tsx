import type { CategoryNode } from "@shop/api-client";
import Link from "next/link";
import { apiGet } from "@/lib/api";
import { categoryHref } from "@/lib/site";

// Menu danh mục đủ các cấp, theo thứ tự admin đặt (US-01 #1). Render phía máy chủ để máy tìm kiếm đọc được link.
// Cache 60 giây + tag "category-tree": backend làm mới qua /internal/revalidate khi danh mục đổi (SRS-FE-05).
export async function CategoryMenu() {
  let tree: CategoryNode[];
  try {
    tree = await apiGet<CategoryNode[]>("/api/v1/categories/tree", {
      next: { revalidate: 60, tags: ["category-tree"] },
    });
  } catch {
    // Menu lỗi không được làm sập cả trang (SRS-FE-01: thông báo + thử lại)
    return (
      <nav aria-label="Danh mục">
        <p>
          Không tải được danh mục. <a href="">Thử lại</a>
        </p>
      </nav>
    );
  }

  if (tree.length === 0) {
    return (
      <nav aria-label="Danh mục">
        <p>Chưa có danh mục nào.</p>
      </nav>
    );
  }

  return (
    <nav aria-label="Danh mục">
      <CategoryList nodes={tree} />
    </nav>
  );
}

function CategoryList({ nodes }: { nodes: CategoryNode[] }) {
  return (
    <ul>
      {nodes.map((node) => (
        <li key={node.id}>
          <Link href={categoryHref(node.path)}>{node.name}</Link>
          {node.children.length > 0 && <CategoryList nodes={node.children} />}
        </li>
      ))}
    </ul>
  );
}
