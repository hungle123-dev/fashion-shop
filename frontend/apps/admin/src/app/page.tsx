"use client";

import type { Status } from "@shop/api-client";
import { StatusBadge } from "@shop/ui";
import { useEffect, useState } from "react";

// Admin chạy chủ yếu trên trình duyệt (ADR-008), gọi /api cùng origin qua Nginx.
// Đăng nhập TOTP và TanStack Query thêm khi làm module staff.
export default function AdminHome() {
  const [status, setStatus] = useState<Status | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch("/api/v1/status")
      .then((r) => (r.ok ? (r.json() as Promise<Status>) : Promise.reject(new Error(`HTTP ${r.status}`))))
      .then(setStatus)
      .catch((e: unknown) => setError(e instanceof Error ? e.message : "Lỗi"));
  }, []);

  return (
    <main>
      <h1>Trang quản trị</h1>
      {status && <StatusBadge ok={status.status === "UP"} label={`Backend ${status.status}`} />}
      {error && <StatusBadge ok={false} label={error} />}
      {!status && !error && <p>Đang tải…</p>}
    </main>
  );
}
