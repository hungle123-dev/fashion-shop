import type { VariantDetail } from "@shop/api-client";
import { formatPrice } from "@shop/ui";
import type { Metadata } from "next";
import Link from "next/link";
import { notFound, permanentRedirect } from "next/navigation";
import { connection } from "next/server";
import { ColorPicker } from "@/components/product/color-picker";
import { ImageGallery } from "@/components/product/image-gallery";
import { PurchasePanel } from "@/components/product/purchase-panel";
import { SizeChartDialog } from "@/components/product/size-chart-dialog";
import type { SearchParams } from "@/lib/listing-params";
import { fetchVariant } from "@/lib/product";
import {
  codeFromSlug,
  productJsonLd,
  productMetaDescription,
  productTitle,
  serializeJsonLd,
} from "@/lib/product-page";
import { toQueryString } from "@/lib/query-string";
import { categoryHref } from "@/lib/site";

type Props = {
  params: Promise<{ slugCode: string }>;
  searchParams: Promise<SearchParams>;
};

// SRS-FE-24: KHÔNG thêm loading.tsx hay <Suspense> quanh lời gọi API. HTML đã bắt đầu gửi thì notFound() và
// permanentRedirect() không đổi được mã HTTP nữa: URL sai phần chữ sẽ trả 200 thay vì 308, sản phẩm nháp trả 200
// thay vì 404. Tình trạng size là phần duy nhất tải sau, trên trình duyệt.

/** Cùng mã, cùng tuỳ chọn cache ở metadata và trang: Next.js chỉ gọi backend một lần mỗi request. */
async function loadVariant(params: Props["params"]): Promise<VariantDetail | null> {
  const code = codeFromSlug((await params).slugCode);
  return code === null ? null : fetchVariant(code);
}

export async function generateMetadata({ params }: Props): Promise<Metadata> {
  await connection(); // SRS-FE-25: không gọi API lúc build
  const variant = await loadVariant(params);
  if (variant === null) {
    return {}; // Trang sẽ là 404, metadata không dùng tới
  }
  const title = productTitle(variant);
  const description = productMetaDescription(variant);
  const image = variant.images[0];
  return {
    title,
    description,
    // Canonical luôn là URL chuẩn, kể cả khi trang được mở bằng URL có tham số theo dõi (SRS-FE-07)
    alternates: { canonical: variant.canonicalPath },
    openGraph: {
      type: "website",
      title,
      description,
      url: variant.canonicalPath,
      images: image === undefined ? [] : [{ url: image.url, width: image.width, height: image.height, alt: image.alt }],
    },
  };
}

export default async function ProductPage({ params, searchParams }: Props) {
  await connection();
  const { slugCode } = await params;
  const variant = await loadVariant(params);

  if (variant === null) {
    notFound(); // Mã sai, sản phẩm nháp, màu chưa có ảnh → HTTP 404 thật (SRS-CAT-02, SRS-FE-04)
  }
  if (`/san-pham/${slugCode}` !== variant.canonicalPath) {
    // SRS-CAT-06: phần chữ sai, đã đổi tên, hay mã viết hoa → 308 về URL chuẩn, giữ query string (SRS-FE-04)
    permanentRedirect(variant.canonicalPath + toQueryString(await searchParams));
  }

  return <ProductView variant={variant} />;
}

function ProductView({ variant }: { variant: VariantDetail }) {
  const { product } = variant;
  const discontinued = variant.status === "DISCONTINUED";

  return (
    <main>
      <script
        type="application/ld+json"
        // JSON-LD phải là chữ thô, không qua React thoát ký tự; serializeJsonLd đã thoát `<`
        dangerouslySetInnerHTML={{ __html: serializeJsonLd(productJsonLd(variant)) }}
      />
      <Breadcrumb links={variant.breadcrumb} />

      <div className="mt-3 grid gap-6 md:grid-cols-[3fr_2fr] md:gap-10">
        <ImageGallery images={variant.images} productName={`${product.name} ${variant.colorName}`} />

        <div className="flex flex-col gap-5">
          <div>
            {discontinued && (
              // US-06 #3: vẫn xem được thông tin, có nhãn, không có nút thêm vào giỏ
              <p className="mb-2 inline-block rounded bg-neutral-800 px-2 py-0.5 text-xs font-semibold text-white">
                Ngừng bán
              </p>
            )}
            <h1 className="text-2xl font-bold">{product.name}</h1>
            <Price variant={variant} />
          </div>

          <ColorPicker colors={variant.colors} colorName={variant.colorName} />

          {/* US-09: đặt ngoài PurchasePanel để màu không mua được vẫn xem được bảng size; chưa gắn thì không hiện */}
          {variant.sizeChart !== undefined && (
            <div className="-mb-2 flex justify-end">
              <SizeChartDialog chart={variant.sizeChart} />
            </div>
          )}

          {variant.purchasable ? (
            <PurchasePanel skus={variant.skus} />
          ) : (
            // Không mua được: sản phẩm ngừng bán (đã có nhãn ở trên), hoặc riêng màu này ngừng bán, hoặc danh mục chính
            // đang ẩn (SRS-CAT-13). Không có nút thêm vào giỏ, không hỏi tồn kho
            !discontinued && <p className="text-sm text-neutral-700">Màu này hiện không còn bán.</p>
          )}

          <ProductInfo product={product} />
        </div>
      </div>
    </main>
  );
}

/** US-06 #2: có giá so sánh thì giá gốc gạch ngang và nhãn phần trăm giảm. */
function Price({ variant }: { variant: VariantDetail }) {
  const onSale = variant.compareAtPrice !== undefined;
  return (
    <p className="mt-2 flex flex-wrap items-baseline gap-2 text-lg">
      <span className={onSale ? "font-semibold text-red-700" : "font-semibold"}>
        {onSale && <span className="sr-only">Giá bán </span>}
        {formatPrice(variant.price)}
      </span>
      {variant.compareAtPrice !== undefined && (
        <>
          <del className="text-base text-neutral-500">
            <span className="sr-only">Giá gốc </span>
            {formatPrice(variant.compareAtPrice)}
          </del>
          <span className="rounded bg-red-700 px-1.5 py-0.5 text-xs font-semibold text-white">
            -{variant.discountPercent}%
          </span>
        </>
      )}
    </p>
  );
}

/**
 * Mô tả, chất liệu, bảo quản (US-06 #1), mỗi mục một khối mở rộng như khảo sát mục 2.4; mô tả mở sẵn. Mục rỗng thì ẩn.
 *
 * Mô tả là HTML backend đã lọc lúc ghi (SRS-GEN-26), nên chèn thẳng. Hiện chỉ dữ liệu mẫu trong repo ghi vào; lát
 * admin sửa sản phẩm phải lọc bằng `HtmlSanitizer` trước khi lưu, nếu không đây là chỗ chèn được script (XSS).
 */
function ProductInfo({ product }: { product: VariantDetail["product"] }) {
  return (
    <div className="divide-y divide-neutral-200 border-y border-neutral-200">
      {product.description !== "" && (
        <details open className="group py-3">
          <summary className="cursor-pointer font-medium">Mô tả</summary>
          <div
            className="mt-2 space-y-2 text-sm text-neutral-700"
            // HTML đã lọc lúc ghi (SRS-GEN-26), xem chú thích của ProductInfo
            dangerouslySetInnerHTML={{ __html: product.description }}
          />
        </details>
      )}
      {product.material !== "" && (
        <details className="py-3">
          <summary className="cursor-pointer font-medium">Chất liệu</summary>
          <p className="mt-2 text-sm text-neutral-700">{product.material}</p>
        </details>
      )}
      {product.care !== "" && (
        <details className="py-3">
          <summary className="cursor-pointer font-medium">Hướng dẫn bảo quản</summary>
          <p className="mt-2 text-sm text-neutral-700">{product.care}</p>
        </details>
      )}
    </div>
  );
}

/** Danh mục chính và tổ tiên, mỗi cấp bấm được. Rỗng khi danh mục chính đang ẩn (SRS-CAT-13): không hiện gì. */
function Breadcrumb({ links }: { links: VariantDetail["breadcrumb"] }) {
  if (links.length === 0) {
    return null;
  }
  return (
    <nav aria-label="Breadcrumb" className="text-sm text-neutral-600">
      <ol className="flex flex-wrap gap-1">
        {links.map((link, index) => (
          <li key={link.path} className="flex gap-1">
            {index > 0 && <span aria-hidden="true">/</span>}
            <Link href={categoryHref(link.path)} className="hover:underline">
              {link.name}
            </Link>
          </li>
        ))}
      </ol>
    </nav>
  );
}
