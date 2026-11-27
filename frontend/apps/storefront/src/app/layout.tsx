import type { Metadata } from "next";
import { connection } from "next/server";
import type { ReactNode } from "react";
import { CategoryMenu } from "@/components/category-menu";
import { SHOP_NAME } from "@/lib/site";

export const metadata: Metadata = {
  title: SHOP_NAME,
  description: "Cửa hàng thời trang (dự án học tập)",
};

export default async function RootLayout({ children }: { children: ReactNode }) {
  // Menu gọi API: chỉ render khi có request, không gọi lúc `next build` (SRS-FE-25)
  await connection();
  return (
    <html lang="vi">
      <body style={{ fontFamily: "system-ui, sans-serif", margin: 0, padding: 24 }}>
        <header>
          <CategoryMenu />
        </header>
        {children}
      </body>
    </html>
  );
}
