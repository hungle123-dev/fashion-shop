import { describe, expect, it } from "vitest";
import { allSoldOut, sizeOptions, stockUrl } from "./size-options";

const S = { skuId: "a", size: "S" };
const M = { skuId: "b", size: "M" };
const L = { skuId: "c", size: "L" };

describe("sizeOptions", () => {
  it("US08_AC1_AC2 ghép tình trạng theo SKU, giữ thứ tự size của trang", () => {
    const stock = {
      items: [
        { skuId: "c", status: "OUT_OF_STOCK" as const },
        { skuId: "a", status: "IN_STOCK" as const },
        { skuId: "b", status: "LOW_STOCK" as const },
      ],
    };
    expect(sizeOptions([S, M, L], stock).map((option) => [option.size, option.state])).toEqual([
      ["S", "IN_STOCK"],
      ["M", "LOW_STOCK"],
      ["L", "OUT_OF_STOCK"],
    ]);
  });

  it("SKU vắng trong kết quả là hết hàng (SRS-INV-05)", () => {
    expect(sizeOptions([S], { items: [] })[0]?.state).toBe("OUT_OF_STOCK");
  });

  it("chưa có tình trạng thì mọi size UNKNOWN", () => {
    expect(sizeOptions([S, M], null).map((option) => option.state)).toEqual(["UNKNOWN", "UNKNOWN"]);
  });
});

describe("allSoldOut", () => {
  it("US08_AC4 mọi size hết", () => {
    expect(allSoldOut(sizeOptions([S, M], { items: [] }))).toBe(true);
  });

  it("còn một size thì chưa hết", () => {
    expect(allSoldOut(sizeOptions([S, M], { items: [{ skuId: "b", status: "LOW_STOCK" }] }))).toBe(false);
  });

  it("chưa biết tình trạng thì không kết luận hết", () => {
    expect(allSoldOut(sizeOptions([S], null))).toBe(false);
  });

  it("không có size nào thì không phải hết hàng", () => {
    expect(allSoldOut([])).toBe(false);
  });
});

describe("stockUrl", () => {
  it("lặp sku_id cho từng SKU", () => {
    expect(stockUrl([S, M])).toBe("/api/v1/stock?sku_id=a&sku_id=b");
  });
});
