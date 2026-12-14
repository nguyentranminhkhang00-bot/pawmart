import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { MapPin, Package, Plus, Save, Trash2, User as UserIcon, Wallet } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { Address, Order } from "../lib/types";
import { formatDateTime, formatVND, ORDER_STATUS_CLASS, ORDER_STATUS_LABEL } from "../lib/format";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import { EmptyState, Loading } from "../components/SectionHeader";

type Tab = "orders" | "profile" | "addresses";

export default function AccountPage() {
  const { user, setUser } = useAuth();
  const { toast } = useToast();
  const [params, setParams] = useSearchParams();
  const tab = (params.get("tab") as Tab) || "orders";

  const [orders, setOrders] = useState<Order[]>([]);
  const [ordersLoading, setOrdersLoading] = useState(true);
  const [fullName, setFullName] = useState(user?.fullName ?? "");
  const [phone, setPhone] = useState(user?.phone ?? "");
  const [saving, setSaving] = useState(false);
  const [addresses, setAddresses] = useState<Address[]>([]);
  const [showAddressForm, setShowAddressForm] = useState(false);
  const [addressForm, setAddressForm] = useState({
    receiverName: user?.fullName ?? "", phone: user?.phone ?? "", line: "", ward: "", district: "", city: "TP.HCM", defaultAddress: true,
  });

  useEffect(() => {
    api
      .get<Order[]>("/orders")
      .then(({ data }) => setOrders(data))
      .catch((e) => toast(errorMessage(e), "error"))
      .finally(() => setOrdersLoading(false));
    api.get<Address[]>("/account/addresses").then(({ data }) => setAddresses(data)).catch(() => undefined);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const saveProfile = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true);
    try {
      const { data } = await api.put("/auth/me", { fullName, phone });
      setUser(data);
      toast("Đã cập nhật thông tin cá nhân", "success");
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setSaving(false);
    }
  };

  const addAddress = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const { data } = await api.post<Address>("/account/addresses", addressForm);
      setAddresses((prev) => [data, ...prev.map((a) => (data.defaultAddress ? { ...a, defaultAddress: false } : a))]);
      setShowAddressForm(false);
      setAddressForm({ ...addressForm, line: "", ward: "", district: "" });
      toast("Đã thêm địa chỉ giao hàng", "success");
    } catch (err) {
      toast(errorMessage(err), "error");
    }
  };

  const deleteAddress = async (id: number) => {
    try {
      await api.delete(`/account/addresses/${id}`);
      setAddresses((prev) => prev.filter((a) => a.id !== id));
      toast("Đã xoá địa chỉ", "success");
    } catch (err) {
      toast(errorMessage(err), "error");
    }
  };

  const setTab = (next: Tab) => setParams(next === "orders" ? {} : { tab: next });

  if (!user) return <Loading />;

  return (
    <div className="container-page py-6">
      <div className="mb-5 flex flex-wrap items-center gap-4">
        <span className="flex h-14 w-14 items-center justify-center rounded-2xl bg-brand text-xl font-bold text-white">
          {user.fullName.charAt(0).toUpperCase()}
        </span>
        <div>
          <h1 className="text-2xl font-bold">{user.fullName}</h1>
          <p className="text-sm text-ink-muted">{user.email}</p>
        </div>
        <div className="ml-auto flex items-center gap-2 rounded-xl bg-gold-soft px-4 py-2 text-sm">
          <Wallet className="h-4 w-4 text-orange-600" />
          <span><b>{user.points}</b> điểm PawMart Club</span>
        </div>
      </div>

      <div className="grid gap-5 lg:grid-cols-[240px_1fr]">
        <aside className="card h-fit p-2">
          {[
            { key: "orders" as Tab, label: "Đơn hàng của tôi", icon: Package },
            { key: "profile" as Tab, label: "Thông tin cá nhân", icon: UserIcon },
            { key: "addresses" as Tab, label: "Sổ địa chỉ", icon: MapPin },
          ].map((item) => (
            <button
              key={item.key}
              onClick={() => setTab(item.key)}
              className={`flex w-full items-center gap-2 rounded-xl px-3 py-2.5 text-left text-sm font-semibold transition ${
                tab === item.key ? "bg-brand-soft text-brand" : "text-ink-muted hover:bg-surface"
              }`}
            >
              <item.icon className="h-4 w-4" /> {item.label}
            </button>
          ))}
        </aside>

        <div>
          {tab === "orders" && (
            <div className="space-y-3">
              {ordersLoading ? (
                <Loading />
              ) : orders.length === 0 ? (
                <EmptyState
                  title="Bạn chưa có đơn hàng nào"
                  description="Đặt đơn đầu tiên để nhận ưu đãi thành viên mới nhé."
                  action={<Link to="/products" className="btn-primary btn-md">Mua sắm ngay</Link>}
                />
              ) : (
                orders.map((o) => (
                  <Link key={o.id} to={`/orders/${o.code}`} className="card block p-4 transition hover:border-brand/50 hover:shadow-md">
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div>
                        <p className="text-sm font-bold">{o.code}</p>
                        <p className="text-xs text-ink-muted">{formatDateTime(o.createdAt)}</p>
                      </div>
                      <span className={`badge ${ORDER_STATUS_CLASS[o.status]}`}>{ORDER_STATUS_LABEL[o.status]}</span>
                    </div>
                    <div className="mt-3 flex items-center gap-2">
                      {o.items.slice(0, 4).map((it) => (
                        <div key={it.id} className="h-12 w-12 rounded-lg bg-surface/60 p-1">
                          {it.image ? <img src={it.image} alt="" className="h-full w-full object-contain" /> : <span className="flex h-full items-center justify-center">🐾</span>}
                        </div>
                      ))}
                      {o.items.length > 4 && <span className="text-xs text-ink-muted">+{o.items.length - 4}</span>}
                      <div className="ml-auto text-right">
                        <p className="text-xs text-ink-muted">{o.items.length} sản phẩm</p>
                        <p className="text-base font-bold text-brand">{formatVND(o.total)}</p>
                      </div>
                    </div>
                  </Link>
                ))
              )}
            </div>
          )}

          {tab === "profile" && (
            <form onSubmit={saveProfile} className="card max-w-lg p-5">
              <h2 className="text-lg font-bold">Thông tin cá nhân</h2>
              <div className="mt-4 space-y-3">
                <div>
                  <label className="label">Họ và tên</label>
                  <input className="input" value={fullName} onChange={(e) => setFullName(e.target.value)} required />
                </div>
                <div>
                  <label className="label">Email</label>
                  <input className="input bg-surface" value={user.email} disabled />
                </div>
                <div>
                  <label className="label">Số điện thoại</label>
                  <input className="input" value={phone} onChange={(e) => setPhone(e.target.value)} />
                </div>
              </div>
              <button disabled={saving} className="btn-primary btn-md mt-4">
                <Save className="h-4 w-4" /> {saving ? "Đang lưu..." : "Lưu thay đổi"}
              </button>
            </form>
          )}

          {tab === "addresses" && (
            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <h2 className="text-lg font-bold">Sổ địa chỉ</h2>
                <button onClick={() => setShowAddressForm((v) => !v)} className="btn-outline btn-sm">
                  <Plus className="h-4 w-4" /> Thêm địa chỉ
                </button>
              </div>

              {showAddressForm && (
                <form onSubmit={addAddress} className="card space-y-3 p-4">
                  <div className="grid gap-3 sm:grid-cols-2">
                    <input required placeholder="Tên người nhận" className="input" value={addressForm.receiverName} onChange={(e) => setAddressForm({ ...addressForm, receiverName: e.target.value })} />
                    <input required placeholder="Số điện thoại" className="input" value={addressForm.phone} onChange={(e) => setAddressForm({ ...addressForm, phone: e.target.value })} />
                  </div>
                  <input required placeholder="Số nhà, đường" className="input" value={addressForm.line} onChange={(e) => setAddressForm({ ...addressForm, line: e.target.value })} />
                  <div className="grid gap-3 sm:grid-cols-3">
                    <input placeholder="Phường/xã" className="input" value={addressForm.ward} onChange={(e) => setAddressForm({ ...addressForm, ward: e.target.value })} />
                    <input placeholder="Quận/huyện" className="input" value={addressForm.district} onChange={(e) => setAddressForm({ ...addressForm, district: e.target.value })} />
                    <input required placeholder="Tỉnh/thành" className="input" value={addressForm.city} onChange={(e) => setAddressForm({ ...addressForm, city: e.target.value })} />
                  </div>
                  <label className="flex items-center gap-2 text-sm">
                    <input type="checkbox" checked={addressForm.defaultAddress} onChange={(e) => setAddressForm({ ...addressForm, defaultAddress: e.target.checked })} className="accent-brand" />
                    Đặt làm địa chỉ mặc định
                  </label>
                  <div className="flex gap-2">
                    <button className="btn-primary btn-sm">Lưu địa chỉ</button>
                    <button type="button" onClick={() => setShowAddressForm(false)} className="btn-ghost btn-sm">Huỷ</button>
                  </div>
                </form>
              )}

              {addresses.length === 0 ? (
                <EmptyState title="Chưa có địa chỉ nào" description="Thêm địa chỉ để thanh toán nhanh hơn." />
              ) : (
                addresses.map((a) => (
                  <div key={a.id} className="card flex items-start justify-between gap-3 p-4">
                    <div>
                      <p className="text-sm font-semibold">
                        {a.receiverName} · {a.phone}
                        {a.defaultAddress && <span className="ml-2 badge bg-brand-soft text-brand">Mặc định</span>}
                      </p>
                      <p className="mt-1 text-xs text-ink-muted">
                        {[a.line, a.ward, a.district, a.city].filter(Boolean).join(", ")}
                      </p>
                    </div>
                    <button onClick={() => deleteAddress(a.id)} className="rounded-full p-2 text-ink-light hover:bg-rose-50 hover:text-rose-500">
                      <Trash2 className="h-4 w-4" />
                    </button>
                  </div>
                ))
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
