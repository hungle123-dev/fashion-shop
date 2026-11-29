import type { ColorFamily } from "@shop/api-client";

/**
 * Màu đại diện cho chấm màu của 14 nhóm màu (SRS-CAT-03). API không trả mã màu cho nhóm nên frontend tự gán. Chấm màu
 * luôn đi kèm tên màu dạng chữ (SRS-FE-02), không chỉ dựa vào màu sắc.
 */
const SWATCH: Record<ColorFamily, string> = {
  BLACK: "#1f1f1f",
  WHITE: "#ffffff",
  GREY: "#8a8d91",
  BEIGE: "#d8c3a5",
  BROWN: "#7a5230",
  RED: "#c62828",
  PINK: "#e88aa8",
  ORANGE: "#e07a2f",
  YELLOW: "#f2c94c",
  GREEN: "#3f7d58",
  BLUE: "#2b6cb0",
  NAVY: "#1f2a44",
  PURPLE: "#7b4fa0",
  MULTI: "conic-gradient(#c62828, #f2c94c, #3f7d58, #2b6cb0, #7b4fa0, #c62828)",
};

export function ColorSwatch({ family }: { family: string }) {
  const background = SWATCH[family as ColorFamily] ?? "#d4d4d4";
  return (
    <span
      aria-hidden="true"
      className="inline-block size-6 shrink-0 rounded-full border border-neutral-300"
      style={{ background }}
    />
  );
}
