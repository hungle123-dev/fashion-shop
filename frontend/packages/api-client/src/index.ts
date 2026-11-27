// Kiểu sinh từ api/openapi.yaml (pnpm gen:api). Không sửa tay schema.d.ts.
import type { components } from "./schema";

export type Status = components["schemas"]["Status"];
export type Problem = components["schemas"]["Problem"];
export type CategoryNode = components["schemas"]["CategoryNode"];
export type CategoryLink = components["schemas"]["CategoryLink"];
export type CategoryFound = components["schemas"]["CategoryFound"];
export type CategoryRedirect = components["schemas"]["CategoryRedirect"];
export type CategoryResolution = components["schemas"]["CategoryResolution"];
