import type { VariantDetail } from "@shop/api-client";
import { describe, expect, it } from "vitest";
import {
  codeFromSlug,
  plainText,
  productJsonLd,
  productMetaDescription,
  productTitle,
  serializeJsonLd,
  truncate,
} from "./product-page";

function variant(overrides: Partial<VariantDetail> = {}): VariantDetail {
  return {
    variantCode: "x2a2b3",
    canonicalPath: "/san-pham/ao-thun-co-tron-cotton-den-x2a2b3",
    status: "ACTIVE",
    purchasable: true,
    product: {
      id: "019abcde-0000-7000-8000-000000000100",
      name: "Áo thun cổ tròn cotton",
      description: "<p>Áo thun &amp; quần</p><p>mặc hằng ngày.</p>",
      material: "100% cotton",
      care: "Giặt máy",
      gender: "UNISEX",
    },
    colorName: "Đen",
    colorHex: "#1f1f1f",
    price: 199000,
    compareAtPrice: 249000,
    discountPercent: 20,
    images: [{ url: "/sample/a-1.webp", alt: "Mặt trước", width: 1600, height: 2000 }],
    colors: [],
    skus: [],
    breadcrumb: [
      { name: "Nam", path: "nam" },
      { name: "Áo thun", path: "nam/ao-thun" },
    ],
    anySizeInStock: true,
    ...overrides,
  };
}

describe("codeFromSlug", () => {
  it.each([
    ["ao-thun-co-tron-cotton-den-x2a2b3", "x2a2b3"],
    ["sai-chu-x2a2b3", "x2a2b3"],
    ["X2A2B3", "X2A2B3"],
    ["x2a2b3", "x2a2b3"],
  ])("%s → %s", (slug, code) => {
    expect(codeFromSlug(slug)).toBe(code);
  });

  it("ngắn hơn 6 ký tự thì không phải URL sản phẩm", () => {
    expect(codeFromSlug("abc")).toBeNull();
  });
});

describe("plainText", () => {
  it("bỏ thẻ, giải mã ký tự đặc biệt, gộp khoảng trắng", () => {
    expect(plainText("<p>Áo thun &amp; quần</p>\n<p>mặc&nbsp;hằng ngày.</p>")).toBe("Áo thun & quần mặc hằng ngày.");
  });
});

describe("truncate", () => {
  it("không cắt khi đủ ngắn", () => {
    expect(truncate("Áo thun", 10)).toBe("Áo thun");
  });

  it("cắt ở ranh giới từ và thêm dấu …", () => {
    const result = truncate("một hai ba bốn năm", 12);
    expect(result).toBe("một hai ba…");
    expect(result.length).toBeLessThanOrEqual(12);
  });
});

describe("metadata", () => {
  it("SRS_FE_16 tiêu đề gồm tên, màu, tên shop", () => {
    expect(productTitle(variant())).toBe("Áo thun cổ tròn cotton Đen | Fashion Shop");
  });

  it("SRS_FE_16 mô tả là chữ thuần của mô tả HTML", () => {
    expect(productMetaDescription(variant())).toBe("Áo thun & quần mặc hằng ngày.");
  });

  it("chưa có mô tả thì dùng câu mặc định", () => {
    const empty = variant({ product: { ...variant().product, description: "" } });
    expect(productMetaDescription(empty)).toBe("Áo thun cổ tròn cotton màu Đen tại Fashion Shop.");
  });
});

describe("productJsonLd", () => {
  it("US47_AC1 Product có sku, giá VND, còn hàng, URL tuyệt đối", () => {
    const [product] = productJsonLd(variant());
    expect(product).toMatchObject({
      "@type": "Product",
      sku: "x2a2b3",
      image: ["https://shop.localhost/sample/a-1.webp"],
      brand: { "@type": "Brand", name: "Fashion Shop" },
      offers: {
        "@type": "Offer",
        url: "https://shop.localhost/san-pham/ao-thun-co-tron-cotton-den-x2a2b3",
        price: 199000,
        priceCurrency: "VND",
        availability: "https://schema.org/InStock",
      },
    });
  });

  it.each([
    [{ anySizeInStock: false }, "https://schema.org/OutOfStock"],
    [{ status: "DISCONTINUED" as const, purchasable: false, anySizeInStock: false }, "https://schema.org/Discontinued"],
  ])("tình trạng %o → %s", (overrides, availability) => {
    const [product] = productJsonLd(variant(overrides));
    expect(product).toMatchObject({ offers: { availability } });
  });

  it("BreadcrumbList từ gốc tới danh mục chính rồi tới sản phẩm", () => {
    const [, breadcrumb] = productJsonLd(variant());
    expect(breadcrumb).toMatchObject({
      "@type": "BreadcrumbList",
      itemListElement: [
        { position: 1, name: "Nam", item: "https://shop.localhost/danh-muc/nam" },
        { position: 2, name: "Áo thun", item: "https://shop.localhost/danh-muc/nam/ao-thun" },
        { position: 3, name: "Áo thun cổ tròn cotton" },
      ],
    });
  });

  it("danh mục chính đang ẩn thì không có BreadcrumbList", () => {
    expect(productJsonLd(variant({ breadcrumb: [] }))).toHaveLength(1);
  });
});

describe("serializeJsonLd", () => {
  it("không để chuỗi </script> đóng thẻ sớm", () => {
    const text = serializeJsonLd({ name: "</script><script>alert(1)</script>" });
    expect(text).not.toContain("</script>");
    expect(JSON.parse(text)).toEqual({ name: "</script><script>alert(1)</script>" });
  });
});
