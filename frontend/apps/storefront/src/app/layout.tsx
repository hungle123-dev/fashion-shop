import type { Metadata } from "next";
import { connection } from "next/server";
import type { ReactNode } from "react";
import { CategoryMenu } from "@/components/category-menu";
import { SearchBox } from "@/components/search-box";
import { SHOP_NAME, SITE_URL } from "@/lib/site";
import "./globals.css";
import { Providers } from "./providers";

export const metadata: Metadata = {
  // Gốc để Next.js đổi canonical tương đối (/danh-muc/nam) thành URL tuyệt đối (SRS-FE-07)
  metadataBase: new URL(SITE_URL),
  title: SHOP_NAME,
  description: "Cửa hàng thời trang (dự án học tập)",
};

export default async function RootLayout({ children }: { children: ReactNode }) {
  // Menu gọi API: chỉ render khi có request, không gọi lúc `next build` (SRS-FE-25)
  await connection();
  return (
    <html lang="vi">
      <body className="mx-auto max-w-7xl px-4 py-4 text-neutral-900 antialiased sm:px-6">
        <header className="mb-6 flex flex-col gap-4 border-b border-neutral-200 pb-4 md:flex-row md:items-start md:justify-between">
          <CategoryMenu />
          <SearchBox className="w-full md:w-72 md:shrink-0" />
        </header>
        <Providers>{children}</Providers>
      </body>
    </html>
  );
}
