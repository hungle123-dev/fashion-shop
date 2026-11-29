"use client";

import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { type ReactNode, useState } from "react";

/**
 * Cache phía trình duyệt cho lời gọi API từ client (SRS 10 mục 1: TanStack Query). Mỗi trình duyệt một
 * `QueryClient`, tạo trong `useState` để không dùng chung giữa các request khi render trên server.
 */
export function Providers({ children }: { children: ReactNode }) {
  const [client] = useState(
    () => new QueryClient({ defaultOptions: { queries: { staleTime: 60_000, refetchOnWindowFocus: false } } }),
  );
  return <QueryClientProvider client={client}>{children}</QueryClientProvider>;
}
