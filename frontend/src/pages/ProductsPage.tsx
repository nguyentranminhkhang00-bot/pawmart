import { useEffect, useMemo, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { ChevronRight, Filter, SlidersHorizontal, X } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { Brand, Category, PageResponse, Product } from "../lib/types";
import { formatVND } from "../lib/format";
import ProductCard from "../components/ProductCard";
import Pagination from "../components/Pagination";
import { EmptyState, Loading } from "../components/SectionHeader";

const SORTS = [
  { value: "default", label: "Phù hợp nhất" },
  { value: "best_selling", label: "Bán chạy" },
  { value: "newest", label: "Mới nhất" },
  { value: "price_asc", label: "Giá thấp → cao" },
  { value: "price_desc", label: "Giá cao → thấp" },
  { value: "rating", label: "Đánh giá cao" },
];

const PRICE_RANGES = [
  { label: "Dưới 100.000đ", min: 0, max: 100000 },
  { label: "100.000đ - 300.000đ", min: 100000, max: 300000 },
  { label: "300.000đ - 700.000đ", min: 300000, max: 700000 },
  { label: "Trên 700.000đ", min: 700000, max: undefined as number | undefined },
];

export default function ProductsPage() {
  const [params, setParams] = useSearchParams();
  const [data, setData] = useState<PageResponse<Product> | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [categories, setCategories] = useState<Category[]>([]);
  const [brands, setBrands] = useState<Brand[]>([]);
  const [showFilter, setShowFilter] = useState(false);

  const q = params.get("q") ?? "";
  const category = params.get("category") ?? "";
  const brand = params.get("brand") ?? "";
  const petType = params.get("petType") ?? "";
  const sort = params.get("sort") ?? "default";
  const minPrice = params.get("minPrice") ?? "";
  const maxPrice = params.get("maxPrice") ?? "";
  const page = Number(params.get("page") ?? 0);

  useEffect(() => {
    Promise.all([api.get<Category[]>("/categories"), api.get<Brand[]>("/brands")])
      .then(([c, b]) => {
        setCategories(c.data);
        setBrands(b.data);
      })
      .catch(() => undefined);
  }, []);

  useEffect(() => {
    setLoading(true);
    api
      .get<PageResponse<Product>>("/products", {
        params: {
          q: q || undefined,
          category: category || undefined,
          brand: brand || undefined,
          petType: petType || undefined,
          minPrice: minPrice || undefined,
          maxPrice: maxPrice || undefined,
          sort,
          page,
          size: 12,
        },
      })
      .then(({ data }) => {
        setData(data);
        setError("");
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  }, [q, category, brand, petType, sort, minPrice, maxPrice, page]);

  const update = (key: string, value?: string) => {
    const next = new URLSearchParams(params);
    if (value) next.set(key, value);
    else next.delete(key);
    if (key !== "page") next.delete("page");
    setParams(next, { replace: true });
  };

  const activeCategory = useMemo(() => categories.find((c) => c.slug === category), [categories, category]);
  const activeBrand = useMemo(() => brands.find((b) => b.slug === brand), [brands, brand]);
  const activePet = petType === "DOG" ? "Chó" : petType === "CAT" ? "Mèo" : "";
  const hasFilter = !!(category || brand || petType || minPrice || maxPrice || q);

  const filterPanel = (
    <div className="space-y-6">
      <div>
        <h3 className="mb-2 flex items-center gap-2 text-sm font-bold uppercase tracking-wide">
          <SlidersHorizontal className="h-4 w-4 text-brand" /> Loại thú cưng
        </h3>
        <div className="flex flex-wrap gap-2">
          {[
            { value: "", label: "Tất cả" },
            { value: "DOG", label: "🐕 Chó" },
            { value: "CAT", label: "🐈 Mèo" },
          ].map((item) => (
            <button
              key={item.value}
              onClick={() => update("petType", item.value)}
              className={`rounded-full border px-3 py-1.5 text-xs font-semibold transition ${
                petType === item.value
                  ? "border-brand bg-brand text-white"
                  : "border-line bg-white text-ink hover:border-brand hover:text-brand"
              }`}
            >
              {item.label}
            </button>
          ))}
        </div>
      </div>

      <div>
        <h3 className="mb-2 text-sm font-bold uppercase tracking-wide">Danh mục</h3>
        <ul className="space-y-1 text-sm">
          <li>
            <button
              onClick={() => update("category")}
              className={`w-full rounded-lg px-2 py-1.5 text-left transition hover:bg-surface ${
                !category ? "font-semibold text-brand" : "text-ink-muted"
              }`}
            >
              Tất cả danh mục
            </button>
          </li>
          {categories.map((c) => (
            <li key={c.id}>
              <button
                onClick={() => update("category", c.slug)}
                className={`flex w-full items-center gap-2 rounded-lg px-2 py-1.5 text-left transition hover:bg-surface ${
                  category === c.slug ? "font-semibold text-brand" : "text-ink-muted"
                }`}
              >
                <span>{c.icon}</span> {c.name}
              </button>
            </li>
          ))}
        </ul>
      </div>

      <div>
        <h3 className="mb-2 text-sm font-bold uppercase tracking-wide">Thương hiệu</h3>
        <div className="flex flex-wrap gap-1.5">
          {brands.map((b) => (
            <button
              key={b.id}
              onClick={() => update("brand", brand === b.slug ? undefined : b.slug)}
              className={`rounded-lg border px-2.5 py-1 text-xs font-semibold transition ${
                brand === b.slug
                  ? "border-brand bg-brand-soft text-brand"
                  : "border-line bg-white text-ink-muted hover:border-brand"
              }`}
            >
              {b.name}
            </button>
          ))}
        </div>
      </div>

      <div>
        <h3 className="mb-2 text-sm font-bold uppercase tracking-wide">Khoảng giá</h3>
        <ul className="space-y-1 text-sm">
          {PRICE_RANGES.map((r) => {
            const checked = String(r.min) === minPrice && String(r.max ?? "") === maxPrice;
            return (
              <li key={r.label}>
                <button
                  onClick={() => {
                    if (checked) {
                      update("minPrice");
                      update("maxPrice");
                    } else {
                      const next = new URLSearchParams(params);
                      next.set("minPrice", String(r.min));
                      if (r.max) next.set("maxPrice", String(r.max));
                      else next.delete("maxPrice");
                      next.delete("page");
                      setParams(next, { replace: true });
                    }
                  }}
                  className={`flex w-full items-center gap-2 rounded-lg px-2 py-1.5 text-left transition hover:bg-surface ${
                    checked ? "font-semibold text-brand" : "text-ink-muted"
                  }`}
                >
                  <span
                    className={`flex h-4 w-4 items-center justify-center rounded-full border ${
                      checked ? "border-brand bg-brand" : "border-line"
                    }`}
                  >
                    {checked && <span className="h-1.5 w-1.5 rounded-full bg-white" />}
                  </span>
                  {r.label}
                </button>
              </li>
            );
          })}
        </ul>
      </div>

      {hasFilter && (
        <button onClick={() => setParams(new URLSearchParams(), { replace: true })} className="btn-outline btn-sm w-full">
          <X className="h-4 w-4" /> Xoá tất cả bộ lọc
        </button>
      )}
    </div>
  );

  return (
    <div className="container-page py-6">
      <nav className="mb-4 flex items-center gap-1 text-xs text-ink-muted">
        <Link to="/" className="hover:text-brand">Trang chủ</Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-semibold text-ink">Sản phẩm</span>
        {activeCategory && (
          <>
            <ChevronRight className="h-3.5 w-3.5" />
            <span className="font-semibold text-ink">{activeCategory.name}</span>
          </>
        )}
      </nav>

      <div className="mb-5 flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">
            {q ? `Kết quả cho "${q}"` : activeCategory ? activeCategory.name : `${activePet ? `Sản phẩm cho ${activePet}` : "Tất cả sản phẩm"}`}
          </h1>
          <p className="mt-1 text-sm text-ink-muted">
            {data ? `${data.totalElements} sản phẩm` : "Đang tải..."}
            {activeBrand && ` · Thương hiệu ${activeBrand.name}`}
            {minPrice && ` · Từ ${formatVND(Number(minPrice))}`}
            {maxPrice && ` đến ${formatVND(Number(maxPrice))}`}
          </p>
        </div>
        <div className="flex items-center gap-2">
          <button onClick={() => setShowFilter(true)} className="btn-outline btn-sm lg:hidden">
            <Filter className="h-4 w-4" /> Lọc
          </button>
          <label className="flex items-center gap-2 text-sm">
            <span className="hidden text-ink-muted sm:block">Sắp xếp:</span>
            <select
              value={sort}
              onChange={(e) => update("sort", e.target.value)}
              className="rounded-xl border border-line bg-white px-3 py-2 text-sm outline-none focus:border-brand"
            >
              {SORTS.map((s) => (
                <option key={s.value} value={s.value}>{s.label}</option>
              ))}
            </select>
          </label>
        </div>
      </div>

      <div className="grid gap-6 lg:grid-cols-[250px_1fr]">
        <aside className="hidden lg:block">
          <div className="sticky top-40 rounded-2xl border border-line bg-white p-4">{filterPanel}</div>
        </aside>

        <div>
          {loading ? (
            <Loading />
          ) : error ? (
            <div className="rounded-2xl border border-rose-200 bg-rose-50 p-4 text-sm text-rose-700">{error}</div>
          ) : data && data.content.length > 0 ? (
            <>
              <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
                {data.content.map((p) => (
                  <ProductCard key={p.id} product={p} />
                ))}
              </div>
              <Pagination page={data.page} totalPages={data.totalPages} onChange={(p) => update("page", String(p))} />
            </>
          ) : (
            <EmptyState
              title="Không tìm thấy sản phẩm"
              description="Thử bỏ bớt bộ lọc hoặc tìm với từ khoá khác nhé."
              action={
                <button onClick={() => setParams(new URLSearchParams(), { replace: true })} className="btn-primary btn-sm">
                  Xoá bộ lọc
                </button>
              }
            />
          )}
        </div>
      </div>

      {showFilter && (
        <div className="fixed inset-0 z-[60] flex lg:hidden">
          <div className="absolute inset-0 bg-ink/40" onClick={() => setShowFilter(false)} />
          <div className="relative ml-auto h-full w-[85%] max-w-sm overflow-y-auto bg-white p-5">
            <div className="mb-4 flex items-center justify-between">
              <h2 className="text-lg font-bold">Bộ lọc</h2>
              <button onClick={() => setShowFilter(false)} className="rounded-full p-1 hover:bg-surface">
                <X className="h-5 w-5" />
              </button>
            </div>
            {filterPanel}
            <button onClick={() => setShowFilter(false)} className="btn-primary btn-md mt-6 w-full">
              Xem {data?.totalElements ?? 0} sản phẩm
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
