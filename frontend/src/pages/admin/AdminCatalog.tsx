import { useCallback, useEffect, useMemo, useState } from "react";
import { Loader2, Pencil, Plus, Tag, Trash2, X } from "lucide-react";
import { api, errorMessage } from "../../lib/api";
import type { BlogPost, Brand, Category, PetType, PostCategory, Voucher } from "../../lib/types";
import { formatDate, formatVND } from "../../lib/format";
import { Loading } from "../../components/SectionHeader";
import { useToast } from "../../context/ToastContext";

type Tab = "categories" | "brands" | "posts" | "vouchers";
type Row = Record<string, unknown> & { id: number };

interface Field {
  name: string;
  label: string;
  type?: "text" | "number" | "textarea" | "select" | "checkbox";
  options?: { value: string; label: string }[];
  required?: boolean;
  placeholder?: string;
  wide?: boolean;
  rows?: number;
}

const PET_OPTIONS = [
  { value: "CAT", label: "Mèo" },
  { value: "DOG", label: "Chó" },
  { value: "ALL", label: "Tất cả" },
];

const POST_OPTIONS = [
  { value: "PROMOTION", label: "Khuyến mãi" },
  { value: "CARE", label: "Kiến thức chăm sóc" },
  { value: "NEWS", label: "Tin tức" },
];

const TABS: { key: Tab; label: string }[] = [
  { key: "categories", label: "Danh mục" },
  { key: "brands", label: "Thương hiệu" },
  { key: "posts", label: "Bài viết" },
  { key: "vouchers", label: "Mã giảm giá" },
];

const FIELDS: Record<Tab, Field[]> = {
  categories: [
    { name: "name", label: "Tên danh mục *", required: true, wide: true, placeholder: "Hạt cho mèo" },
    { name: "petType", label: "Loại thú cưng", type: "select", options: PET_OPTIONS },
    { name: "icon", label: "Icon (emoji)", placeholder: "🐱" },
    { name: "sortOrder", label: "Thứ tự hiển thị", type: "number" },
    { name: "description", label: "Mô tả", type: "textarea", wide: true, rows: 3 },
  ],
  brands: [
    { name: "name", label: "Tên thương hiệu *", required: true, wide: true, placeholder: "Royal Canin" },
    { name: "origin", label: "Xuất xứ", placeholder: "Pháp" },
    { name: "logo", label: "Đường dẫn logo", placeholder: "https://..." },
    { name: "description", label: "Mô tả", type: "textarea", wide: true, rows: 3 },
  ],
  posts: [
    { name: "title", label: "Tiêu đề *", required: true, wide: true },
    { name: "category", label: "Chuyên mục", type: "select", options: POST_OPTIONS },
    { name: "author", label: "Tác giả", placeholder: "PawMart Team" },
    { name: "image", label: "Đường dẫn ảnh", wide: true, placeholder: "https://..." },
    { name: "excerpt", label: "Mô tả ngắn", type: "textarea", wide: true, rows: 2 },
    { name: "content", label: "Nội dung bài viết", type: "textarea", wide: true, rows: 7 },
  ],
  vouchers: [
    { name: "code", label: "Mã giảm giá *", required: true, placeholder: "PAW10" },
    { name: "title", label: "Tiêu đề *", required: true, placeholder: "Giảm 10% cho đơn từ 199K" },
    {
      name: "type",
      label: "Loại giảm giá",
      type: "select",
      options: [
        { value: "PERCENT", label: "Giảm theo %" },
        { value: "FIXED", label: "Giảm số tiền" },
      ],
    },
    { name: "value", label: "Giá trị (VD: 10 hoặc 30000) *", type: "number", required: true },
    { name: "minOrder", label: "Đơn tối thiểu (VND)", type: "number" },
    { name: "maxDiscount", label: "Giảm tối đa (VND)", type: "number" },
    { name: "usageLimit", label: "Số lượt sử dụng", type: "number" },
    { name: "description", label: "Mô tả", type: "textarea", wide: true, rows: 2 },
    { name: "active", label: "Đang kích hoạt", type: "checkbox" },
  ],
};

const DEFAULTS: Record<Tab, Record<string, unknown>> = {
  categories: { name: "", petType: "CAT", icon: "🐾", sortOrder: 99, description: "" },
  brands: { name: "", origin: "", logo: "", description: "" },
  posts: { title: "", category: "CARE", author: "PawMart Team", image: "", excerpt: "", content: "" },
  vouchers: { code: "", title: "", type: "PERCENT", value: 10, minOrder: 0, maxDiscount: 50000, usageLimit: 100, description: "", active: true },
};

export default function AdminCatalog() {
  const { toast } = useToast();
  const [tab, setTab] = useState<Tab>("categories");
  const [rows, setRows] = useState<Row[]>([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState(false);
  const [editing, setEditing] = useState<Row | null>(null);
  const [form, setForm] = useState<Record<string, unknown>>(DEFAULTS.categories);
  const [saving, setSaving] = useState(false);

  const load = useCallback(() => {
    setLoading(true);
    api
      .get<Row[]>(`/admin/${tab}`)
      .then(({ data }) => setRows(data))
      .catch((e) => toast(errorMessage(e), "error"))
      .finally(() => setLoading(false));
  }, [tab, toast]);

  useEffect(() => {
    load();
  }, [load]);

  const startCreate = () => {
    setEditing(null);
    setForm({ ...DEFAULTS[tab] });
    setOpen(true);
  };

  const startEdit = (row: Row) => {
    setEditing(row);
    const next: Record<string, unknown> = { ...DEFAULTS[tab] };
    FIELDS[tab].forEach((f) => {
      const value = (row as Record<string, unknown>)[f.name];
      if (value !== undefined && value !== null) next[f.name] = value;
    });
    setForm(next);
    setOpen(true);
  };

  const save = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (editing) {
        await api.put(`/admin/${tab}/${editing.id}`, form);
        toast("Đã cập nhật", "success");
      } else {
        await api.post(`/admin/${tab}`, form);
        toast("Đã thêm mới", "success");
      }
      setOpen(false);
      load();
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setSaving(false);
    }
  };

  const remove = async (row: Row) => {
    if (!window.confirm("Bạn chắc chắn muốn xoá mục này?")) return;
    try {
      await api.delete(`/admin/${tab}/${row.id}`);
      toast("Đã xoá", "success");
      load();
    } catch (err) {
      toast(errorMessage(err), "error");
    }
  };

  const title = useMemo(() => TABS.find((t) => t.key === tab)?.label ?? "", [tab]);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-end justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">Danh mục &amp; Nội dung</h1>
          <p className="text-sm text-ink-muted">Quản lý danh mục, thương hiệu, bài viết blog và mã giảm giá.</p>
        </div>
        <button onClick={startCreate} className="btn-primary btn-md">
          <Plus className="h-4 w-4" /> Thêm {title.toLowerCase()}
        </button>
      </div>

      <div className="flex flex-wrap gap-2">
        {TABS.map((t) => (
          <button
            key={t.key}
            onClick={() => setTab(t.key)}
            className={`rounded-full border px-4 py-2 text-sm font-semibold transition ${
              tab === t.key ? "border-brand bg-brand text-white" : "border-line bg-white text-ink-muted hover:border-brand hover:text-brand"
            }`}
          >
            {t.label}
          </button>
        ))}
      </div>

      <div className="card overflow-hidden">
        {loading ? (
          <Loading />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[720px] text-sm">
              <thead className="bg-surface/70 text-left text-xs uppercase tracking-wide text-ink-muted">
                <tr>
                  {tab === "categories" && (
                    <>
                      <th className="px-4 py-3">Danh mục</th>
                      <th className="px-4 py-3">Thú cưng</th>
                      <th className="px-4 py-3">Slug</th>
                      <th className="px-4 py-3 text-center">Thứ tự</th>
                    </>
                  )}
                  {tab === "brands" && (
                    <>
                      <th className="px-4 py-3">Thương hiệu</th>
                      <th className="px-4 py-3">Xuất xứ</th>
                      <th className="px-4 py-3">Slug</th>
                    </>
                  )}
                  {tab === "posts" && (
                    <>
                      <th className="px-4 py-3">Tiêu đề</th>
                      <th className="px-4 py-3">Chuyên mục</th>
                      <th className="px-4 py-3">Ngày đăng</th>
                      <th className="px-4 py-3 text-right">Lượt xem</th>
                    </>
                  )}
                  {tab === "vouchers" && (
                    <>
                      <th className="px-4 py-3">Mã</th>
                      <th className="px-4 py-3">Ưu đãi</th>
                      <th className="px-4 py-3 text-right">Đơn tối thiểu</th>
                      <th className="px-4 py-3 text-center">Đã dùng</th>
                      <th className="px-4 py-3 text-center">Trạng thái</th>
                    </>
                  )}
                  <th className="px-4 py-3 text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-line">
                {rows.map((row) => (
                  <tr key={row.id} className="hover:bg-surface/40">
                    {tab === "categories" && (
                      <>
                        <td className="px-4 py-3">
                          <span className="mr-2">{(row as unknown as Category).icon}</span>
                          <span className="font-semibold">{(row as unknown as Category).name}</span>
                        </td>
                        <td className="px-4 py-3 text-xs text-ink-muted">
                          {PET_OPTIONS.find((p) => p.value === (row as unknown as Category).petType)?.label}
                        </td>
                        <td className="px-4 py-3 font-mono text-xs text-ink-muted">{(row as unknown as Category).slug}</td>
                        <td className="px-4 py-3 text-center">{(row as unknown as Category).sortOrder}</td>
                      </>
                    )}
                    {tab === "brands" && (
                      <>
                        <td className="px-4 py-3 font-semibold">{(row as unknown as Brand).name}</td>
                        <td className="px-4 py-3 text-xs text-ink-muted">{(row as unknown as Brand).origin ?? "—"}</td>
                        <td className="px-4 py-3 font-mono text-xs text-ink-muted">{(row as unknown as Brand).slug}</td>
                      </>
                    )}
                    {tab === "posts" && (
                      <>
                        <td className="px-4 py-3">
                          <p className="line-clamp-1 max-w-[380px] font-semibold">{(row as unknown as BlogPost).title}</p>
                          <p className="text-[11px] text-ink-muted">{(row as unknown as BlogPost).author}</p>
                        </td>
                        <td className="px-4 py-3 text-xs text-ink-muted">
                          {POST_OPTIONS.find((p) => p.value === (row as unknown as BlogPost).category)?.label}
                        </td>
                        <td className="px-4 py-3 text-xs text-ink-muted">{formatDate((row as unknown as BlogPost).publishedAt)}</td>
                        <td className="px-4 py-3 text-right text-xs">{(row as unknown as BlogPost).views}</td>
                      </>
                    )}
                    {tab === "vouchers" && (
                      <>
                        <td className="px-4 py-3">
                          <span className="rounded-md border border-dashed border-brand/50 bg-brand-soft/40 px-2 py-1 font-mono text-xs font-bold text-brand">
                            {(row as unknown as Voucher).code}
                          </span>
                        </td>
                        <td className="px-4 py-3">
                          <p className="line-clamp-1 max-w-[300px] font-semibold">{(row as unknown as Voucher).title}</p>
                          <p className="text-[11px] text-ink-muted">
                            {(row as unknown as Voucher).type === "PERCENT"
                              ? `Giảm ${(row as unknown as Voucher).value}%`
                              : `Giảm ${formatVND((row as unknown as Voucher).value)}`}
                          </p>
                        </td>
                        <td className="px-4 py-3 text-right text-xs">{formatVND((row as unknown as Voucher).minOrder)}</td>
                        <td className="px-4 py-3 text-center text-xs">
                          {(row as unknown as Voucher).usedCount}/{(row as unknown as Voucher).usageLimit}
                        </td>
                        <td className="px-4 py-3 text-center">
                          <span className={`badge ${(row as unknown as Voucher).active ? "bg-emerald-100 text-emerald-700" : "bg-rose-100 text-rose-600"}`}>
                            {(row as unknown as Voucher).active ? "Kích hoạt" : "Tạm dừng"}
                          </span>
                        </td>
                      </>
                    )}
                    <td className="px-4 py-3">
                      <div className="flex justify-end gap-1">
                        <button onClick={() => startEdit(row)} className="rounded-lg p-2 text-ink-muted hover:bg-brand-soft hover:text-brand" title="Sửa">
                          <Pencil className="h-4 w-4" />
                        </button>
                        <button onClick={() => remove(row)} className="rounded-lg p-2 text-ink-muted hover:bg-rose-50 hover:text-rose-600" title="Xoá">
                          <Trash2 className="h-4 w-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
                {rows.length === 0 && (
                  <tr>
                    <td colSpan={6} className="px-4 py-10 text-center text-sm text-ink-muted">
                      Chưa có dữ liệu.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {open && (
        <div className="fixed inset-0 z-[70] flex items-start justify-center overflow-y-auto bg-ink/40 p-4 py-10">
          <form onSubmit={save} className="w-full max-w-2xl rounded-2xl bg-white shadow-xl">
            <div className="flex items-center justify-between border-b border-line px-5 py-4">
              <h2 className="flex items-center gap-2 text-lg font-bold">
                <Tag className="h-4 w-4 text-brand" />
                {editing ? `Sửa ${title.toLowerCase()}` : `Thêm ${title.toLowerCase()}`}
              </h2>
              <button type="button" onClick={() => setOpen(false)} className="rounded-full p-1 hover:bg-surface">
                <X className="h-5 w-5" />
              </button>
            </div>

            <div className="grid gap-3 p-5 sm:grid-cols-2">
              {FIELDS[tab].map((field) => {
                const value = form[field.name];
                if (field.type === "checkbox") {
                  return (
                    <label key={field.name} className="flex items-center gap-2 text-sm sm:col-span-2">
                      <input
                        type="checkbox"
                        className="accent-brand"
                        checked={Boolean(value)}
                        onChange={(e) => setForm({ ...form, [field.name]: e.target.checked })}
                      />
                      {field.label}
                    </label>
                  );
                }
                return (
                  <div key={field.name} className={field.wide ? "sm:col-span-2" : ""}>
                    <label className="label">{field.label}</label>
                    {field.type === "textarea" ? (
                      <textarea
                        rows={field.rows ?? 3}
                        required={field.required}
                        className="input resize-none"
                        placeholder={field.placeholder}
                        value={String(value ?? "")}
                        onChange={(e) => setForm({ ...form, [field.name]: e.target.value })}
                      />
                    ) : field.type === "select" ? (
                      <select
                        className="input"
                        value={String(value ?? "")}
                        onChange={(e) => setForm({ ...form, [field.name]: e.target.value })}
                      >
                        {field.options?.map((o) => (
                          <option key={o.value} value={o.value}>
                            {o.label}
                          </option>
                        ))}
                      </select>
                    ) : (
                      <input
                        type={field.type === "number" ? "number" : "text"}
                        min={field.type === "number" ? 0 : undefined}
                        required={field.required}
                        className="input"
                        placeholder={field.placeholder}
                        value={String(value ?? "")}
                        onChange={(e) =>
                          setForm({
                            ...form,
                            [field.name]: field.type === "number" ? Number(e.target.value) : e.target.value,
                          })
                        }
                      />
                    )}
                  </div>
                );
              })}
            </div>

            <div className="flex justify-end gap-2 border-t border-line px-5 py-3">
              <button type="button" onClick={() => setOpen(false)} className="btn-ghost btn-md">
                Huỷ
              </button>
              <button disabled={saving} className="btn-primary btn-md">
                {saving && <Loader2 className="h-4 w-4 animate-spin" />}
                {editing ? "Lưu thay đổi" : "Thêm mới"}
              </button>
            </div>
          </form>
        </div>
      )}
    </div>
  );
}
