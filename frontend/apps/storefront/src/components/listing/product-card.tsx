import type { ListingItem } from "@shop/api-client";
import { formatPrice } from "@shop/ui";
import Image from "next/image";
import Link from "next/link";

/**
 * Thẻ một màu của sản phẩm (US-01 #4). `item.url` là URL trang đầy đủ, dùng thẳng làm link (02-catalog quy ước path).
 *
 * Ảnh `unoptimized`: hiện mọi ảnh là ảnh mẫu WebP đã đúng cỡ trong `public/sample/`. Khi có `common.media` thì đặt
 * loader trỏ tới lưu trữ ảnh (SRS 10 mục 1) và bỏ cờ này.
 */
export function ProductCard({ item, priority }: { item: ListingItem; priority: boolean }) {
  return (
    <li>
      <Link href={item.url} className="group block">
        <div className="relative aspect-[3/4] overflow-hidden rounded-md bg-neutral-100">
          <Image
            src={item.imageUrl}
            alt={item.imageAlt}
            fill
            unoptimized
            priority={priority}
            sizes="(min-width: 1024px) 22vw, (min-width: 640px) 30vw, 50vw"
            className="object-cover transition-transform duration-300 group-hover:scale-105"
          />
          {item.discountPercent > 0 && (
            <span className="absolute top-2 left-2 rounded bg-red-700 px-1.5 py-0.5 text-xs font-semibold text-white">
              -{item.discountPercent}%
            </span>
          )}
        </div>
        <h3 className="mt-2 text-sm font-medium group-hover:underline">{item.productName}</h3>
        <p className="text-sm text-neutral-600">
          {item.colorName}
          {item.colorCount > 1 && <span> · {item.colorCount} màu</span>}
        </p>
        <p className="mt-1 text-sm">
          <span className={item.compareAtPrice === undefined ? "font-semibold" : "font-semibold text-red-700"}>
            {formatPrice(item.price)}
          </span>
          {item.compareAtPrice !== undefined && (
            <del className="ml-2 text-neutral-500">
              <span className="sr-only">Giá gốc </span>
              {formatPrice(item.compareAtPrice)}
            </del>
          )}
        </p>
      </Link>
    </li>
  );
}
