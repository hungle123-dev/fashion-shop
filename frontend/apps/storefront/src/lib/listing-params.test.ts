import { describe, expect, it } from "vitest";
import {
  clearFilters,
  isFiltered,
  type ListingFilters,
  type ListingScope,
  parseListingParams,
  parseSearchQuery,
  toApiQuery,
  toggleValue,
  toPageQuery,
} from "./listing-params";

const NONE: ListingFilters = { sizes: [], colors: [], genders: [], subcategories: [], sort: "NEWEST", page: 1 };
const CATEGORY: ListingScope = { kind: "category", path: "nam/giay" };
const SEARCH: ListingScope = { kind: "search", q: "áo thun" };

describe("parseListingParams", () => {
  it("URL không có tham số thì không lọc, mới nhất, trang 1", () => {
    expect(parseListingParams({}, "category")).toEqual(NONE);
  });

  it("đọc đủ tham số tiếng Việt (SRS-FE-06), tham số lặp đến dạng mảng", () => {
    expect(
      parseListingParams({
        size: ["M", "L"],
        mau: ["den", "xanh-navy"],
        gia: "500000-1000000",
        "doi-tuong": "nu",
        loai: "chay-bo",
        "sap-xep": "gia-tang",
        trang: "3",
      }, "category"),
    ).toEqual({
      sizes: ["M", "L"],
      colors: ["BLACK", "NAVY"],
      priceMin: 500_000,
      priceMax: 1_000_000,
      genders: ["WOMEN"],
      subcategories: ["chay-bo"],
      sort: "PRICE_ASC",
      page: 3,
    });
  });

  it("giá trị lạ bị bỏ qua, không làm hỏng các tham số khác", () => {
    expect(
      parseListingParams({
        mau: ["den", "xanh-la-cay", "BLACK"],
        "doi-tuong": ["unisex", "nam"],
        "sap-xep": "re-nhat",
        loai: ["chay-bo", "Chay Bo", "../x"],
        size: ["M", "", "   ", "X".repeat(21)],
      }, "category"),
    ).toEqual({ ...NONE, colors: ["BLACK"], genders: ["MEN"], subcategories: ["chay-bo"], sizes: ["M"] });
  });

  it("giá trị lặp lại chỉ giữ một lần", () => {
    expect(parseListingParams({ size: ["M", "M"], mau: ["den", "den"] }, "category")).toMatchObject({
      sizes: ["M"],
      colors: ["BLACK"],
    });
  });

  it("quá 20 giá trị thì chỉ giữ 20 đầu (giới hạn của API)", () => {
    const sizes = Array.from({ length: 25 }, (_, i) => `S${i}`);
    expect(parseListingParams({ size: sizes }, "category").sizes).toHaveLength(20);
  });

  it.each([
    ["500000-", { priceMin: 500_000 }],
    ["-1000000", { priceMax: 1_000_000 }],
    ["-", {}],
    ["1000000-500000", {}],
    ["abc", {}],
    ["5e5-1e6", {}],
  ])("gia=%s", (gia, expected) => {
    const { priceMin, priceMax } = parseListingParams({ gia }, "category");
    expect({ ...(priceMin !== undefined && { priceMin }), ...(priceMax !== undefined && { priceMax }) }).toEqual(
      expected,
    );
  });

  it.each(["0", "-1", "abc", "1.5", "10001", "999999"])("trang=%s không hợp lệ thì về trang 1", (trang) => {
    expect(parseListingParams({ trang }, "category").page).toBe(1);
  });
});

describe("toPageQuery", () => {
  it("bỏ giá trị mặc định: không lọc thì URL trống", () => {
    expect(toPageQuery(NONE, CATEGORY)).toBe("");
  });

  it("ghi theo thứ tự cố định để cùng bộ lọc thì cùng URL", () => {
    const filters: ListingFilters = {
      ...NONE,
      colors: ["NAVY", "BLACK"],
      genders: ["KIDS", "MEN"],
      priceMax: 900_000,
      sort: "PRICE_DESC",
      page: 2,
    };
    expect(toPageQuery(filters, CATEGORY)).toBe("mau=den&mau=xanh-navy&gia=-900000&doi-tuong=nam&doi-tuong=tre-em&sap-xep=gia-giam&trang=2");
  });

  it("size, danh mục con chọn theo thứ tự nào cũng ra cùng một URL", () => {
    const first: ListingFilters = { ...NONE, sizes: ["M", "L"], subcategories: ["chay-bo", "bong-da"] };
    const second: ListingFilters = { ...NONE, sizes: ["L", "M"], subcategories: ["bong-da", "chay-bo"] };
    expect(toPageQuery(first, CATEGORY)).toBe(toPageQuery(second, CATEGORY));
    expect(toPageQuery(first, CATEGORY)).toBe("size=L&size=M&loai=bong-da&loai=chay-bo");
  });

  it("đọc lại URL vừa ghi ra đúng bộ lọc ban đầu", () => {
    const filters: ListingFilters = {
      sizes: ["M"],
      colors: ["BLACK"],
      priceMin: 100,
      priceMax: 200,
      genders: ["WOMEN"],
      subcategories: ["chay-bo"],
      sort: "PRICE_ASC",
      page: 4,
    };
    const params = Object.fromEntries(
      [...new URLSearchParams(toPageQuery(filters, CATEGORY)).keys()].map((key) => [
        key,
        new URLSearchParams(toPageQuery(filters, CATEGORY)).getAll(key),
      ]),
    );
    expect(parseListingParams(params, "category")).toEqual(filters);
  });
});

describe("toApiQuery", () => {
  it("đổi sang tên tham số của API, luôn gửi sort, page, per_page", () => {
    const filters: ListingFilters = {
      sizes: ["M", "L"],
      colors: ["BLACK"],
      priceMin: 500_000,
      genders: ["WOMEN"],
      subcategories: ["chay-bo"],
      sort: "PRICE_ASC",
      page: 2,
    };
    expect(toApiQuery(CATEGORY, filters, 24)).toBe(
      "category_path=nam%2Fgiay&size=M&size=L&color=BLACK&price_min=500000&gender=WOMEN&subcategory=chay-bo" +
        "&sort=PRICE_ASC&page=2&per_page=24",
    );
  });
});

describe("thao tác bộ lọc", () => {
  it("bật, tắt một giá trị và về trang 1", () => {
    const on = toggleValue({ ...NONE, page: 3 }, "colors", "BLACK");
    expect(on).toMatchObject({ colors: ["BLACK"], page: 1 });
    expect(toggleValue(on, "colors", "BLACK").colors).toEqual([]);
  });

  it("xoá tất cả giữ cách sắp (US-02 #5)", () => {
    const filters: ListingFilters = { ...NONE, sizes: ["M"], priceMin: 1, sort: "PRICE_DESC", page: 2 };
    expect(clearFilters(filters)).toEqual({ ...NONE, sort: "PRICE_DESC" });
  });

  it("có bộ lọc hoặc cách sắp khác mặc định thì là trang đã lọc (SRS-FE-07)", () => {
    expect(isFiltered(NONE, "category")).toBe(false);
    expect(isFiltered({ ...NONE, page: 5 }, "category")).toBe(false);
    expect(isFiltered({ ...NONE, sort: "PRICE_ASC" }, "category")).toBe(true);
    expect(isFiltered({ ...NONE, priceMax: 1 }, "category")).toBe(true);
  });
});

describe("tìm kiếm", () => {
  it("US-04 #5: bỏ khoảng trắng đầu cuối, chỉ dùng 100 ký tự đầu", () => {
    expect(parseSearchQuery({ q: "  Áo thun  " })).toBe("Áo thun");
    expect(parseSearchQuery({ q: "x".repeat(150) })).toBe("x".repeat(100));
    // Cắt theo code point: emoji (2 đơn vị UTF-16) không bị chẻ đôi
    expect(parseSearchQuery({ q: "😀".repeat(101) })).toBe("😀".repeat(100));
  });

  it("US-04 #4: không còn chữ nào thì không tìm (API trả 400 cho từ khoá rỗng)", () => {
    for (const q of [undefined, "", "   ", "\u0301", " \u0301\u0300 "]) {
      expect(parseSearchQuery({ q })).toBeUndefined();
    }
  });

  it("mặc định liên quan nhất; ở danh mục thì liên quan nhất là giá trị lạ", () => {
    expect(parseListingParams({}, "search").sort).toBe("RELEVANCE");
    expect(parseListingParams({ "sap-xep": "moi-nhat" }, "search").sort).toBe("NEWEST");
    expect(parseListingParams({ "sap-xep": "lien-quan" }, "category").sort).toBe("NEWEST");
  });

  it("URL ghi từ khoá đầu tiên, bỏ cách sắp mặc định của trang tìm kiếm", () => {
    const filters: ListingFilters = { ...NONE, sizes: ["M"], sort: "RELEVANCE", page: 2 };
    expect(toPageQuery(filters, SEARCH)).toBe("q=%C3%A1o+thun&size=M&trang=2");
    expect(toPageQuery({ ...NONE, sort: "NEWEST" }, SEARCH)).toBe("q=%C3%A1o+thun&sap-xep=moi-nhat");
  });

  it("query API gửi q thay cho category_path", () => {
    expect(toApiQuery(SEARCH, { ...NONE, sort: "RELEVANCE" }, 24)).toBe(
      "q=%C3%A1o+thun&sort=RELEVANCE&page=1&per_page=24",
    );
  });

  it("chọn mới nhất ở trang tìm kiếm là đã lọc, liên quan nhất thì chưa", () => {
    expect(isFiltered({ ...NONE, sort: "RELEVANCE" }, "search")).toBe(false);
    expect(isFiltered(NONE, "search")).toBe(true);
  });
});
