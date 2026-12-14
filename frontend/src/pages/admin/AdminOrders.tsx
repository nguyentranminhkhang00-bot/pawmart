import { useEffect, useState } from "react";
import { Loader2, Phone } from "lucide-react";
import { api, errorMessage } from "../../lib/api";
import type { Order, OrderStatus } from "../../lib/types";
import { formatDateTime, formatVND, ORDER_STATUS_CLASS, ORDER_STATUS_LABEL, PAYMENT_LABEL } from "../../lib/format";
import { Loading } from "../../components/SectionHeader";
import { useToast } from "../../context/ToastContext";

const STATUSES: OrderStatus[] = ["PENDING", "CONFIRMED", "SHIPPING", "COMPLETED", "CANCELLED"];

export default function AdminOrders() {
  const { toast } = useToast();
  const [orders, setOrders] = useState<Order[]>([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState<"" | OrderStatus>("");
  const [busyId, setBusyId] = useState<number | null>(null);
  const [expanded, setExpanded] = useState<number | null>(null);

  const load = () => {
    setLoading(true);
    api
      .get<Order[]>("/admin/orders", { params: filter ? { status: filter } : {} })
      .then(({ data }) => setOrders(data))
      .catch((e) => toast(errorMessage(e), "error"))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [filter]);

  const changeStatus = async (order: Order, status: OrderStatus) => {
    setBusyId(order.id);
    try {
      const { data } = await api.patch<Order>(`/admin/orders/${order.id}/status`, { status });
      setOrders((prev) => prev.map((o) => (o.id === data.id ? data : o)));
      toast(`Đơn ${order.code} → ${ORDER_STATUS_LABEL[status]}`, "success");
    } catch (e) {
      toast(errorMessage(e), "error");
    } finally {
      setBusyId(null);
    }
  };

  return (
    <div className="space-y-4">
      <div>
        <h1 className="text-2xl font-bold">Quản lý đơn hàng</h1>
        <p className="text-sm text-ink-muted">Xác nhận, giao hàng và theo dõi trạng thái đơn.</p>
      </div>

      <div className="flex flex-wrap gap-2">
        <button
          onClick={() => setFilter("")}
          className={`rounded-full border px-3 py-1.5 text-xs font-semibold ${filter === "" ? "border-brand bg-brand text-white" : "border-line bg-white text-ink-muted"}`}
        >
          Tất cả
        </button>
        {STATUSES.map((s) => (
          <button
            key={s}
            onClick={() => setFilter(s)}
            className={`rounded-full border px-3 py-1.5 text-xs font-semibold ${filter === s ? "border-brand bg-brand text-white" : "border-line bg-white text-ink-muted"}`}
          >
            {ORDER_STATUS_LABEL[s]}
          </button>
        ))}
      </div>

      {loading ? (
        <Loading />
      ) : (
        <div className="space-y-2">
          {orders.length === 0 && (
            <div className="card p-10 text-center text-sm text-ink-muted">Không có đơn hàng nào.</div>
          )}
          {orders.map((o) => (
            <div key={o.id} className="card overflow-hidden">
              <div className="flex flex-wrap items-center gap-3 p-4">
                <button onClick={() => setExpanded(expanded === o.id ? null : o.id)} className="min-w-0 flex-1 text-left">
                  <p className="text-sm font-bold">{o.code}</p>
                  <p className="text-xs text-ink-muted">
                    {o.receiverName} · {o.phone} · {formatDateTime(o.createdAt)}
                  </p>
                </button>
                <div className="text-right">
                  <p className="text-sm font-bold text-brand">{formatVND(o.total)}</p>
                  <p className="text-[11px] text-ink-muted">{PAYMENT_LABEL[o.paymentMethod]}</p>
                </div>
                <span className={`badge ${ORDER_STATUS_CLASS[o.status]}`}>{ORDER_STATUS_LABEL[o.status]}</span>
                <div className="flex items-center gap-1">
                  {busyId === o.id && <Loader2 className="h-4 w-4 animate-spin text-brand" />}
                  <select
                    value={o.status}
                    onChange={(e) => changeStatus(o, e.target.value as OrderStatus)}
                    disabled={busyId === o.id}
                    className="rounded-lg border border-line bg-white px-2 py-1.5 text-xs font-semibold outline-none focus:border-brand"
                  >
                    {STATUSES.map((s) => (
                      <option key={s} value={s}>{ORDER_STATUS_LABEL[s]}</option>
                    ))}
                  </select>
                </div>
              </div>

              {expanded === o.id && (
                <div className="border-t border-line bg-surface/40 p-4">
                  <div className="grid gap-4 md:grid-cols-2">
                    <div>
                      <p className="text-xs font-bold uppercase tracking-wide text-ink-muted">Sản phẩm</p>
                      <div className="mt-2 space-y-1.5">
                        {o.items.map((it) => (
                          <div key={it.id} className="flex items-center justify-between gap-2 text-xs">
                            <span className="line-clamp-1">{it.productName} × {it.quantity}</span>
                            <span className="font-semibold">{formatVND(it.lineTotal)}</span>
                          </div>
                        ))}
                      </div>
                      <div className="mt-2 space-y-1 border-t border-line pt-2 text-xs">
                        <div className="flex justify-between"><span className="text-ink-muted">Tạm tính</span><span>{formatVND(o.subtotal)}</span></div>
                        {o.discount > 0 && <div className="flex justify-between text-emerald-600"><span>Giảm giá</span><span>-{formatVND(o.discount)}</span></div>}
                        <div className="flex justify-between"><span className="text-ink-muted">Vận chuyển</span><span>{o.shippingFee === 0 ? "Miễn phí" : formatVND(o.shippingFee)}</span></div>
                        <div className="flex justify-between font-bold"><span>Tổng</span><span className="text-brand">{formatVND(o.total)}</span></div>
                      </div>
                    </div>
                    <div>
                      <p className="text-xs font-bold uppercase tracking-wide text-ink-muted">Giao đến</p>
                      <p className="mt-2 flex items-start gap-1.5 text-xs text-ink-muted">
                        <Phone className="mt-0.5 h-3.5 w-3.5 shrink-0" /> {o.receiverName} · {o.phone}
                      </p>
                      <p className="mt-1 text-xs text-ink-muted">{o.address}</p>
                      {o.note && <p className="mt-2 rounded-lg bg-white p-2 text-xs text-ink-muted">Ghi chú: {o.note}</p>}
                    </div>
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
