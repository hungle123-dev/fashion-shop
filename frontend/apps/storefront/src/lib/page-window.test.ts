import { describe, expect, it } from "vitest";
import { pageWindow } from "./page-window";

describe("pageWindow", () => {
  it.each([
    [1, 1, [1]],
    [1, 3, [1, 2, 3]],
    [6, 20, [1, "gap", 5, 6, 7, "gap", 20]],
    [3, 20, [1, 2, 3, 4, "gap", 20]],
    [1, 20, [1, 2, "gap", 20]],
    [20, 20, [1, "gap", 19, 20]],
    [4, 7, [1, 2, 3, 4, 5, 6, 7]],
  ])("trang %i/%i", (page, total, expected) => {
    expect(pageWindow(page, total)).toEqual(expected);
  });
});
