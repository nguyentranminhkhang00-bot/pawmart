import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { AlertTriangle, ArrowUpRight, Boxes, DollarSign, ShoppingBag, Users } from "lucide-react";
import { api, errorMessage } from "../../lib/api";
import type { Order, Stats } from "../../lib/types";
import { formatDateTime, formatNumber, formatVND, ORDER_STATUS_CLASS, ORDER_STATUS_LABEL } from "../../lib/format";
import { Loading } from "../../components/SectionHeader";
import { useToast } from "../../context/ToastContext";

export default function AdminDashboard() {
  const [stats, setStats] = useState<Stats | null>(null);
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const { toast } = useToast();

  useEffect(() => {
    Promise.all([api.get<Stats>("/admin/stats"), api.get<Order[]>("/admin/orders")])
      .then(([s, o]) => {
        setStats(s.data);
        setOrders(o.data.slice(0, 6));
      })
      .catch((e) => toast(errorMessage(e), "error"))
      .finally(() => setLoading(false));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  if (loading || !stats) return <Loading label="Đang tải bảng điều khiển..." />;

  const maxRevenue = Math.max(...stats.monthlyRevenue.map((m) => m.revenue), 1);
  const cards = [
    { label: "Doanh thu", value: formatVND(stats.revenue), icon: DollarSign, color: "bg-emerald-50 text-emerald-600" },
    { label: "Đơn hàng", value: formatNumber(stats.orderCount), icon: ShoppingBag, color: "bg-blue-50 text-brand" },
    { label: "Sản phẩm", value: formatNumber(stats.productCount), icon: Boxes, color: "bg-purple-50 text-purple-600" },
    { label: "Khách hàng", value: formatNumber(stats.customerCount), icon: Users, color: "bg-orange-50 text-orange-600" },
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Tổng quan</h1>
        <p className="text-sm text-ink-muted">Số liệu tổng hợp từ dữ liệu bán hàng của PawMart.</p>
      </div>

      <div className="grid gap-3 sm:grid-cols-2 xl:grid-cols-4">
        {cards.map((c) => (
          <div key={c.label} className="card flex items-center gap-4 p-4">
            <span className={`flex h-12 w-12 items-center justify-center rounded-xl ${c.color}`}>
              <c.icon className="h-6 w-6" />
            </span>
            <div>
              <p className="text-xs text-ink-muted">{c.label}</p>
              <p className="text-xl font-bold">{c.value}</p>
            </div>
          </div>
        ))}
      </div>

      {stats.pendingOrders > 0 && (
        <Link to="/admin/orders" className="flex items-center gap-3 rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800">
          <AlertTriangle className="h-5 w-5" />
          <span><b>{stats.pendingOrders} đơn hàng</b> đang chờ xác nhận. Nhấn để xử lý ngay.</span>
          <ArrowUpRight className="ml-auto h-4 w-4" />
        </Link>
      )}

      <div className="grid gap-4 lg:grid-cols-[1.4fr_1fr]">
        <div className="card p-5">
          <h2 className="text-base font-bold">Doanh thu 6 tháng gần nhất</h2>
          <div className="mt-5 flex h-56 items-end gap-4">
            {stats.monthlyRevenue.map((m) => (
              <div key={m.month} className="flex h-full flex-1 flex-col items-center gap-2">
                <span className="text-[10px] font-semibold text-ink-muted">
                  {m.revenue > 0 ? `${Math.round(m.revenue / 1000)}k` : ""}
                </span>
                <div className="flex w-full flex-1 items-end">
                  <div
                    className="w-full rounded-t-lg bg-gradient-to-t from-brand to-brand-light transition-all"
                    style={{ height: `${Math.max((m.revenue / maxRevenue) * 100, 4)}%` }}
                    title={formatVND(m.revenue)}
                  />
                </div>
                <span className="text-[11px] text-ink-muted">{m.month}</span>
              </div>
            ))}
          </div>
        </div>

        <div className="card p-5">
          <h2 className="text-base font-bold">Trạng thái đơn hàng</h2>
          <div className="mt-4 space-y-3">
            {stats.statusCounts.map((s) => {
              const pct = stats.orderCount ? Math.round((s.count / stats.orderCount) * 100) : 0;
              return (
                <div key={s.status}>
                  <div className="mb-1 flex justify-between text-xs">
                    <span className="font-semibold">{ORDER_STATUS_LABEL[s.status]}</span>
                    <span className="text-ink-muted">{s.count} đơn ({pct}%)</span>
                  </div>
                  <div className="h-2 overflow-hidden rounded-full bg-surface">
                    <div className="h-full rounded-full bg-brand" style={{ width: `${pct}%` }} />
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>

      <div className="grid gap-4 lg:grid-cols-2">
        <div className="card p-5">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold">Sản phẩm bán chạy</h2>
            <Link to="/admin/products" className="text-xs font-semibold text-brand hover:underline">Quản lý</Link>
          </div>
          <div className="mt-4 space-y-3">
            {stats.topProducts.map((p) => (
              <div key={p.id} className="flex items-center gap-3">
                <div className="h-10 w-10 shrink-0 rounded-lg bg-surface/60 p-1">
                  {p.image ? <img src={p.image} alt="" className="h-full w-full object-contain" /> : <span className="flex h-full items-center justify-center">🐾</span>}
                </div>
                <div className="min-w-0 flex-1">
                  <p className="line-clamp-1 text-xs font-semibold">{p.name}</p>
                  <p className="text-[11px] text-ink-muted">{formatVND(p.price)}</p>
                </div>
                <span className="text-xs font-bold text-brand">{formatNumber(p.soldCount)} đã bán</span>
              </div>
            ))}
          </div>
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between">
            <h2 className="text-base font-bold">Đơn hàng gần đây</h2>
            <Link to="/admin/orders" className="text-xs font-semibold text-brand hover:underline">Xem tất cả</Link>
          </div>
          <div className="mt-4 space-y-2">
            {orders.map((o) => (
              <Link key={o.id} to="/admin/orders" className="flex items-center justify-between gap-2 rounded-lg border border-line px-3 py-2 hover:border-brand/40">
                <div>
                  <p className="text-xs font-bold">{o.code}</p>
                  <p className="text-[11px] text-ink-muted">{o.receiverName} · {formatDateTime(o.createdAt)}</p>
                </div>
                <div className="text-right">
                  <p className="text-xs font-bold">{formatVND(o.total)}</p>
                  <span className={`badge ${ORDER_STATUS_CLASS[o.status]}`}>{ORDER_STATUS_LABEL[o.status]}</span>
                </div>
              </Link>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
