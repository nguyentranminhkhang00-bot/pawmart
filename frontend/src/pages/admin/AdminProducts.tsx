import { useEffect, useMemo, useState } from "react";
import { Loader2, Pencil, Plus, Search, Trash2, X } from "lucide-react";
import { api, errorMessage } from "../../lib/api";
import type { Brand, Category, PageResponse, Product } from "../../lib/types";
import { formatNumber, formatVND } from "../../lib/format";
import Pagination from "../../components/Pagination";
import { Loading } from "../../components/SectionHeader";
import { useToast } from "../../context/ToastContext";

interface ProductForm {
  name: string;
  slug: string;
  sku: string;
  shortDescription: string;
  description: string;
  price: number;
  salePrice: string;
  stock: number;
  unit: string;
  image: string;
  categoryId: number | "";
  brandId: number | "";
  featured: boolean;
  active: boolean;
}

const empty: ProductForm = {
  name: "", slug: "", sku: "", shortDescription: "", description: "",
  price: 0, salePrice: "", stock: 0, unit: "", image: "/images/products/p1.svg",
  categoryId: "", brandId: "", featured: false, active: true,
};

export default function AdminProducts() {
  const { toast } = useToast();
  const [data, setData] = useState<PageResponse<Product> | null>(null);
  const [loading, setLoading] = useState(true);
  const [q, setQ] = useState("");
  const [page, setPage] = useState(0);
  const [categories, setCategories] = useState<Category[]>([]);
  const [brands, setBrands] = useState<Brand[]>([]);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Product | null>(null);
  const [form, setForm] = useState<ProductForm>(empty);
  const [saving, setSaving] = useState(false);

  const load = () => {
    setLoading(true);
    api
      .get<PageResponse<Product>>("/admin/products", { params: { q: q || undefined, page, size: 10, sort: "newest" } })
      .then(({ data }) => setData(data))
      .catch((e) => toast(errorMessage(e), "error"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [page]);

  useEffect(() => {
    Promise.all([api.get<Category[]>("/admin/categories"), api.get<Brand[]>("/admin/brands")])
      .then(([c, b]) => {
        setCategories(c.data);
        setBrands(b.data);
      })
      .catch(() => undefined);
  }, []);

  const totalValue = useMemo(
    () => (data?.content ?? []).reduce((sum, p) => sum + p.effectivePrice * p.stock, 0),
    [data],
  );

  const startCreate = () => {
    setEditing(null);
    setForm({ ...empty, categoryId: categories[0]?.id ?? "", brandId: brands[0]?.id ?? "" });
    setOpen(true);
  };

  const startEdit = (p: Product) => {
    setEditing(p);
    setForm({
      name: p.name,
      slug: p.slug,
      sku: p.sku ?? "",
      shortDescription: p.shortDescription ?? "",
      description: p.description ?? "",
      price: p.price,
      salePrice: p.salePrice ? String(p.salePrice) : "",
      stock: p.stock,
      unit: p.unit ?? "",
      image: p.image ?? "",
      categoryId: p.category?.id ?? "",
      brandId: p.brand?.id ?? "",
      featured: p.featured,
      active: p.active,
    });
    setOpen(true);
  };

  const save = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.categoryId) {
      toast("Vui lòng chọn danh mục", "error");
      return;
    }
    setSaving(true);
    const payload = {
      ...form,
      slug: form.slug || undefined,
      salePrice: form.salePrice ? Number(form.salePrice) : null,
      brandId: form.brandId || null,
      images: form.image ? [form.image] : [],
    };
    try {
      if (editing) {
        await api.put(`/admin/products/${editing.id}`, payload);
        toast("Đã cập nhật sản phẩm", "success");
      } else {
        await api.post("/admin/products", payload);
        toast("Đã thêm sản phẩm mới", "success");
      }
      setOpen(false);
      load();
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setSaving(false);
    }
  };

  const remove = async (p: Product) => {
    if (!window.confirm(`Ngừng bán sản phẩm "${p.name}"?`)) return;
    try {
      await api.delete(`/admin/products/${p.id}`);
      toast("Đã ngừng bán sản phẩm", "success");
      load();
    } catch (err) {
      toast(errorMessage(err), "error");
    }
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">Quản lý sản phẩm</h1>
          <p className="text-sm text-ink-muted">
            {data?.totalElements ?? 0} sản phẩm · Giá trị tồn kho trang này: {formatVND(totalValue)}
          </p>
        </div>
        <button onClick={startCreate} className="btn-primary btn-md">
          <Plus className="h-4 w-4" /> Thêm sản phẩm
        </button>
      </div>

      <div className="card p-3">
        <form
          onSubmit={(e) => { e.preventDefault(); setPage(0); load(); }}
          className="flex gap-2"
        >
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-ink-light" />
            <input value={q} onChange={(e) => setQ(e.target.value)} placeholder="Tìm theo tên sản phẩm..." className="input pl-9" />
          </div>
          <button className="btn-outline btn-md shrink-0">Tìm</button>
        </form>
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <Loading />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[820px] text-sm">
              <thead className="bg-surface/70 text-left text-xs uppercase tracking-wide text-ink-muted">
                <tr>
                  <th className="px-4 py-3">Sản phẩm</th>
                  <th className="px-4 py-3">Danh mục</th>
                  <th className="px-4 py-3 text-right">Giá bán</th>
                  <th className="px-4 py-3 text-right">Tồn</th>
                  <th className="px-4 py-3 text-right">Đã bán</th>
                  <th className="px-4 py-3 text-center">Trạng thái</th>
                  <th className="px-4 py-3 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {data?.content.map((p) => (
                  <tr key={p.id} className="hover:bg-surface/40">
                    <td className="px-4 py-3">
                      <div className="flex items-center gap-3">
                        <div className="h-10 w-10 shrink-0 rounded-lg bg-surface/60 p-1">
                          {p.image ? <img src={p.image} alt="" className="h-full w-full object-contain" /> : <span className="flex h-full items-center justify-center">🐾</span>}
                        </div>
                        <div className="min-w-0">
                          <p className="line-clamp-1 max-w-[320px] font-semibold">{p.name}</p>
                          <p className="text-[11px] text-ink-muted">{p.brand?.name ?? "—"} · SKU {p.sku ?? "—"}</p>
                        </div>
                      </div>
                    </td>
                    <td className="px-4 py-3 text-xs text-ink-muted">{p.category?.name}</td>
                    <td className="px-4 py-3 text-right">
                      <p className="font-semibold text-brand">{formatVND(p.effectivePrice)}</p>
                      {p.discountPercent > 0 && <p className="text-[11px] text-ink-light line-through">{formatVND(p.price)}</p>}
                    </td>
                    <td className="px-4 py-3 text-right">
                      <span className={p.stock === 0 ? "font-bold text-rose-600" : p.stock < 20 ? "font-semibold text-amber-600" : ""}>
                        {formatNumber(p.stock)}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right text-xs">{formatNumber(p.soldCount)}</td>
                    <td className="px-4 py-3 text-center">
                      <span className={`badge ${p.active ? "bg-emerald-100 text-emerald-700" : "bg-rose-100 text-rose-600"}`}>
                        {p.active ? "Đang bán" : "Ngừng bán"}
                      </span>
                    </td>
                    <td className="px-4 py-3">
                      <div className="flex justify-end gap-1">
                        <button onClick={() => startEdit(p)} className="rounded-lg p-2 text-ink-muted hover:bg-brand-soft hover:text-brand" title="Sửa">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => remove(p)} className="rounded-lg p-2 text-ink-muted hover:bg-rose-50 hover:text-rose-600" title="Ngừng bán">
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {data && <Pagination page={data.page} totalPages={data.totalPages} onChange={setPage} />}

      {open && (
        <div className="fixed inset-0 z-[70] flex items-start justify-center overflow-y-auto bg-ink/40 p-4 py-10">
          <form onSubmit={save} className="w-full max-w-3xl rounded-2xl bg-white shadow-xl">
            <div className="flex items-center justify-between border-b border-line px-5 py-4">
              <h2 className="text-lg font-bold">{editing ? "Sửa sản phẩm" : "Thêm sản phẩm"}</h2>
              <button type="button" onClick={() => setOpen(false)} className="rounded-full p-1 hover:bg-surface">
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="grid gap-3 p-5 sm:grid-cols-2">
              <div className="sm:col-span-2">
                <label className="label">Tên sản phẩm *</label>
                <input required className="input" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
              </div>
              <div>
                <label className="label">Danh mục *</label>
                <select required className="input" value={form.categoryId} onChange={(e) => setForm({ ...form, categoryId: Number(e.target.value) })}>
                  <option value="">-- Chọn danh mục --</option>
                  {categories.map((c) => (
                    <option key={c.id} value={c.id}>{c.name}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="label">Thương hiệu</label>
                <select className="input" value={form.brandId} onChange={(e) => setForm({ ...form, brandId: e.target.value ? Number(e.target.value) : "" })}>
                  <option value="">-- Không chọn --</option>
                  {brands.map((b) => (
                    <option key={b.id} value={b.id}>{b.name}</option>
                  ))}
                </select>
              </div>
              <div>
                <label className="label">Giá gốc (VND) *</label>
                <input type="number" min={0} required className="input" value={form.price} onChange={(e) => setForm({ ...form, price: Number(e.target.value) })} />
              </div>
              <div>
                <label className="label">Giá khuyến mãi (để trống nếu không giảm)</label>
                <input type="number" min={0} className="input" value={form.salePrice} onChange={(e) => setForm({ ...form, salePrice: e.target.value })} />
              </div>
              <div>
                <label className="label">Tồn kho *</label>
                <input type="number" min={0} required className="input" value={form.stock} onChange={(e) => setForm({ ...form, stock: Number(e.target.value) })} />
              </div>
              <div>
                <label className="label">Quy cách / đơn vị</label>
                <input className="input" placeholder="Túi 1.1kg, Lon 400g..." value={form.unit} onChange={(e) => setForm({ ...form, unit: e.target.value })} />
              </div>
              <div className="sm:col-span-2">
                <label className="label">Đường dẫn hình ảnh</label>
                <input className="input" placeholder="/images/products/p1.svg hoặc https://..." value={form.image} onChange={(e) => setForm({ ...form, image: e.target.value })} />
              </div>
              <div className="sm:col-span-2">
                <label className="label">Mô tả ngắn</label>
                <input className="input" value={form.shortDescription} onChange={(e) => setForm({ ...form, shortDescription: e.target.value })} />
              </div>
              <div className="sm:col-span-2">
                <label className="label">Mô tả chi tiết</label>
                <textarea rows={4} className="input resize-none" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} />
              </div>
              <label className="flex items-center gap-2 text-sm">
                <input type="checkbox" checked={form.featured} onChange={(e) => setForm({ ...form, featured: e.target.checked })} className="accent-brand" />
                Sản phẩm nổi bật
              </label>
              <label className="flex items-center gap-2 text-sm">
                <input type="checkbox" checked={form.active} onChange={(e) => setForm({ ...form, active: e.target.checked })} className="accent-brand" />
                Đang bán
              </label>
            </div>

            <div className="flex justify-end gap-2 border-t border-line px-5 py-3">
              <button type="button" onClick={() => setOpen(false)} className="btn-ghost btn-md">Huỷ</button>
              <button disabled={saving} className="btn-primary btn-md">
                {saving && <Loader2 className="h-4 w-4 animate-spin" />}
                {editing ? "Lưu thay đổi" : "Thêm sản phẩm"}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
