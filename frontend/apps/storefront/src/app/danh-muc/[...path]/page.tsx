import type { CategoryFound } from "@shop/api-client";
import type { Metadata } from "next";
import Link from "next/link";
import { notFound, permanentRedirect } from "next/navigation";
import { connection } from "next/server";
import { resolveCategory } from "@/lib/category";
import { categoryHref, SHOP_NAME } from "@/lib/site";

type Props = {
  params: Promise<{ path: string[] }>;
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

// SRS-FE-24: KHÔNG thêm loading.tsx hay <Suspense> quanh lời gọi resolve. HTML đã bắt đầu gửi thì notFound() và
// permanentRedirect() không đổi được mã HTTP nữa: path cũ sẽ trả 200 thay vì 308, danh mục ẩn trả 200 thay vì 404.

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  await connection(); // SRS-FE-25: không gọi API lúc build
  const result = await resolveCategory((await params).path);
  if (result === null || "redirectTo" in result) {
    return {}; // Trang sẽ là 404 hoặc chuyển hướng, metadata không dùng tới
  }
  // SRS-FE-16: giá trị admin đặt, chưa đặt thì dựng mặc định
  return {
    title: result.seoTitle ?? `${result.name} | ${SHOP_NAME}`,
    description: result.seoDescription ?? `Mua sắm ${result.name} tại ${SHOP_NAME}.`,
  };
}

export default async function CategoryPage({ params, searchParams }: Props) {
  await connection();
  const result = await resolveCategory((await params).path);

  if (result === null) {
    notFound(); // US-01 #3: không có, hoặc danh mục (hay tổ tiên) đang ẩn → HTTP 404 thật (SRS-FE-04)
  }
  if ("redirectTo" in result) {
    // US-29 #3: path cũ → 308, giữ nguyên query string (bộ lọc, trang) của URL cũ (SRS-FE-04, SRS-DEC-10)
    permanentRedirect(result.redirectTo + toQueryString(await searchParams));
  }

  return <CategoryView category={result} />;
}

function CategoryView({ category }: { category: CategoryFound }) {
  return (
    <main>
      <Breadcrumb category={category} />
      <h1>{category.name}</h1>
      {category.children.length > 0 && (
        <section aria-labelledby="danh-muc-con">
          <h2 id="danh-muc-con">Danh mục con</h2>
          <ul>
            {category.children.map((child) => (
              <li key={child.id}>
                <Link href={categoryHref(child.path)}>{child.name}</Link>
              </li>
            ))}
          </ul>
        </section>
      )}
    </main>
  );
}

/** US-01 #6: mỗi cấp bấm được; cấp cuối là trang hiện tại (`aria-current`). */
function Breadcrumb({ category }: { category: CategoryFound }) {
  const last = category.breadcrumb.length - 1;
  return (
    <nav aria-label="Breadcrumb">
      <ol>
        {category.breadcrumb.map((link, index) => (
          <li key={link.path}>
            <Link href={categoryHref(link.path)} aria-current={index === last ? "page" : undefined}>
              {link.name}
            </Link>
          </li>
        ))}
      </ol>
    </nav>
  );
}

function toQueryString(searchParams: Record<string, string | string[] | undefined>): string {
  const query = new URLSearchParams();
  for (const [name, value] of Object.entries(searchParams)) {
    // Tham số lặp (?size=M&size=L, SRS-FE-06) đến dưới dạng mảng: giữ đủ từng giá trị
    for (const item of Array.isArray(value) ? value : value === undefined ? [] : [value]) {
      query.append(name, item);
    }
  }
  const text = query.toString();
  return text === "" ? "" : `?${text}`;
}
