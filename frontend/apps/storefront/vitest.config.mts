import { fileURLToPath } from "node:url";
import { defineConfig } from "vitest/config";

// Test hàm thuần và component (SRS 11 mục 1). Alias @/ khớp tsconfig để test import như code thật.
export default defineConfig({
  // tsconfig để jsx: "preserve" cho Next.js tự dịch; Vitest phải tự dịch JSX (ví dụ khi import @shop/ui)
  oxc: { jsx: { runtime: "automatic" } },
  resolve: { alias: { "@": fileURLToPath(new URL("./src", import.meta.url)) } },
  test: { include: ["src/**/*.test.ts"] },
});
