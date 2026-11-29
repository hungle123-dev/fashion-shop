import { MAX_QUERY_LENGTH } from "@/lib/listing-params";

/**
 * Ô tìm kiếm (SRS-FE-06). Form HTML thuần, gửi `GET /tim-kiem?q=…`: chạy cả khi chưa tải JS, không cần client
 * component.
 *
 * - `required` + `pattern` chứa ít nhất một ký tự không phải khoảng trắng: trình duyệt không gửi từ khoá rỗng hay chỉ
 *   có khoảng trắng (US-04 #4). `pattern` khớp **cả** giá trị, nên `.*\S.*` nghĩa là "có ít nhất một chữ".
 * - `maxLength` 100: không gõ quá 100 ký tự (US-04 #5). URL gõ tay vẫn được `parseSearchQuery` cắt lại.
 * - Label nằm bao ngoài ô nhập thay vì dùng `id`: trang 404 có hai ô (header và thân trang), `id` sẽ trùng.
 */
export function SearchBox({ defaultValue, className = "" }: { defaultValue?: string; className?: string }) {
  return (
    <form role="search" action="/tim-kiem" method="get" className={`flex ${className}`}>
      <label className="flex-1">
        <span className="sr-only">Tìm sản phẩm</span>
        <input
          type="search"
          name="q"
          defaultValue={defaultValue}
          required
          pattern=".*\S.*"
          maxLength={MAX_QUERY_LENGTH}
          placeholder="Tìm sản phẩm"
          title="Nhập ít nhất một chữ"
          autoComplete="off"
          className="h-10 w-full rounded-l-full border border-r-0 border-neutral-300 px-4 text-sm focus:border-neutral-900"
        />
      </label>
      <button
        type="submit"
        className="h-10 rounded-r-full bg-neutral-900 px-4 text-sm font-semibold text-white hover:bg-neutral-700"
      >
        Tìm
      </button>
    </form>
  );
}
