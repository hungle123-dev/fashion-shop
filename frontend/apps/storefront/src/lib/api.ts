import "server-only";

// Gọi backend khi render phía máy chủ qua mạng nội bộ Docker (SAD mục 5).
// Trình duyệt gọi /api cùng origin qua Nginx (ADR-012), không dùng biến này.
const API_INTERNAL_URL = process.env.API_INTERNAL_URL ?? "http://localhost:8080";

export async function apiGet<T>(path: string, init?: RequestInit): Promise<T> {
  // Gộp header của nơi gọi (ví dụ cookie khi render trang cần đăng nhập), không ghi đè mất
  const headers = new Headers(init?.headers);
  headers.set("Accept", "application/json");
  const res = await fetch(`${API_INTERNAL_URL}${path}`, { ...init, headers });
  if (!res.ok) {
    throw new Error(`API ${path} trả ${res.status}`);
  }
  return (await res.json()) as T;
}
