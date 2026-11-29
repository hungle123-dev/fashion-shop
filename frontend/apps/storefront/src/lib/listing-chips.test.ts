import type { ListingFacets } from "@shop/api-client";
import { describe, expect, it } from "vitest";
import { activeChips } from "./listing-chips";
import type { ListingFilters } from "./listing-params";

const NONE: ListingFilters = { sizes: [], colors: [], genders: [], subcategories: [], sort: "NEWEST", page: 1 };

const FACETS: ListingFacets = {
  size: [{ value: "41", count: 2 }],
  color: [{ value: "BLACK", label: "Đen", count: 3 }],
  gender: [{ value: "WOMEN", count: 1 }],
  subcategory: [{ value: "chay-bo", label: "Chạy bộ", count: 6 }],
};

describe("activeChips", () => {
  it("không lọc thì không có thẻ; cách sắp không phải bộ lọc", () => {
    expect(activeChips({ ...NONE, sort: "PRICE_ASC" }, FACETS)).toEqual([]);
  });

  it("mỗi giá trị đang chọn một thẻ, nhãn lấy từ facet, theo thứ tự nhóm trong ngăn kéo", () => {
    const filters: ListingFilters = {
      ...NONE,
      sizes: ["41"],
      colors: ["BLACK"],
      genders: ["WOMEN"],
      subcategories: ["chay-bo"],
      priceMin: 500_000,
      priceMax: 1_000_000,
    };
    expect(activeChips(filters, FACETS).map((chip) => chip.label)).toEqual([
      "Chạy bộ",
      "Size 41",
      "Đen",
      "Nữ",
      "500.000₫ – 1.000.000₫",
    ]);
  });

  it("bấm × bỏ đúng giá trị đó, giữ phần còn lại và về trang 1", () => {
    const filters: ListingFilters = { ...NONE, sizes: ["40", "41"], sort: "PRICE_DESC", page: 3 };
    const chip = activeChips(filters, FACETS).find((item) => item.label === "Size 41");
    expect(chip?.next).toEqual({ ...NONE, sizes: ["40"], sort: "PRICE_DESC", page: 1 });
  });

  it("khoảng giá một đầu ghi Từ hoặc Đến; bỏ thẻ giá thì bỏ cả hai đầu", () => {
    expect(activeChips({ ...NONE, priceMin: 500_000 }, FACETS)[0]?.label).toBe("Từ 500.000₫");
    const chip = activeChips({ ...NONE, priceMax: 900_000, page: 2 }, FACETS)[0];
    expect(chip?.label).toBe("Đến 900.000₫");
    expect(chip?.next).toEqual(NONE);
  });

  it("thẻ size theo thứ tự facet (S, M, L, XL), không theo thứ tự trên URL", () => {
    const facets: ListingFacets = {
      ...FACETS,
      size: ["S", "M", "L", "XL"].map((value) => ({ value, count: 1 })),
    };
    const chips = activeChips({ ...NONE, sizes: ["L", "M", "XL", "XXS"] }, facets);
    expect(chips.map((chip) => chip.label)).toEqual(["Size M", "Size L", "Size XL", "Size XXS"]);
  });

  it("giá trị không còn trong facet (danh mục con vừa ẩn) vẫn có thẻ để bỏ, nhãn là chính giá trị", () => {
    expect(activeChips({ ...NONE, subcategories: ["da-an"] }, FACETS)[0]?.label).toBe("da-an");
  });
});
