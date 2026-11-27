import type { Status } from "@shop/api-client";
import { StatusBadge } from "@shop/ui";
import { connection } from "next/server";
import { apiGet } from "@/lib/api";

// Trang của walking skeleton: render phía máy chủ, gọi backend, backend đọc PostgreSQL.
// connection() buộc render lúc có request, không gọi API lúc `next build` (SRS-FE-25).
export default async function HomePage() {
  await connection();
  let status: Status | null = null;
  let error: string | null = null;
  try {
    status = await apiGet<Status>("/api/v1/status", { cache: "no-store" });
  } catch (e) {
    error = e instanceof Error ? e.message : "Không gọi được backend";
  }

  return (
    <main>
      <h1>Fashion Shop</h1>
      <p>Walking skeleton: trình duyệt → Nginx → Next.js → Spring Boot → PostgreSQL.</p>
      {status ? (
        <dl>
          <dt>Backend</dt>
          <dd>
            <StatusBadge ok={status.status === "UP"} label={status.status} />
          </dd>
          <dt>Database</dt>
          <dd>{status.database}</dd>
          <dt>Migration đã chạy</dt>
          <dd>{status.migrations}</dd>
          <dt>Giờ máy chủ (UTC)</dt>
          <dd>{status.time}</dd>
        </dl>
      ) : (
        <StatusBadge ok={false} label={error ?? "Lỗi"} />
      )}
    </main>
  );
}
