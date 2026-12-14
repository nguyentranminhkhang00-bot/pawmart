import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { CheckCircle2, Circle, Clock3, MapPin, Package, Phone, Truck, XCircle } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { Order, OrderStatus } from "../lib/types";
import { formatDateTime, formatVND, ORDER_STATUS_CLASS, ORDER_STATUS_LABEL, PAYMENT_LABEL } from "../lib/format";
import { Loading } from "../components/SectionHeader";
import { useToast } from "../context/ToastContext";

const STEPS: OrderStatus[] = ["PENDING", "CONFIRMED", "SHIPPING", "COMPLETED"];

export default function OrderDetailPage() {
  const { code } = useParams();
  const { toast } = useToast();
  const [order, setOrder] = useState<Order | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [cancelling, setCancelling] = useState(false);

  const load = () => {
    if (!code) return;
    setLoading(true);
    api
      .get<Order>(`/orders/${code}`)
      .then(({ data }) => {
        setOrder(data);
        setError("");
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [code]);

  const cancel = async () => {
    if (!order || !window.confirm("Bạn chắc chắn muốn huỷ đơn hàng này?")) return;
    setCancelling(true);
    try {
      const { data } = await api.post<Order>(`/orders/${order.code}/cancel`);
      setOrder(data);
      toast("Đã huỷ đơn hàng", "success");
    } catch (e) {
      toast(errorMessage(e), "error");
    } finally {
      setCancelling(false);
    }
  };

  if (loading) return <Loading />;
  if (error || !order) {
    return (
      <div className="container-page py-20 text-center">
        <p className="text-4xl">📦</p>
        <h1 className="mt-3 text-xl font-bold">Không tìm thấy đơn hàng</h1>
        <p className="text-sm text-ink-muted">{error}</p>
        <Link to="/account?tab=orders" className="btn-primary btn-md mt-5">Xem đơn hàng của tôi</Link>
      </div>
    );
  }

  const currentIndex = STEPS.indexOf(order.status);
  const canCancel = order.status === "PENDING" || order.status === "CONFIRMED";

  return (
    <div className="container-page py-6">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <div>
          <p className="text-xs text-ink-muted">Mã đơn hàng</p>
          <h1 className="text-2xl font-bold">{order.code}</h1>
        </div>
        <span className={`badge px-3 py-1.5 text-sm ${ORDER_STATUS_CLASS[order.status]}`}>
          {ORDER_STATUS_LABEL[order.status]}
        </span>
      </div>

      <div className="grid gap-5 lg:grid-cols-[1fr_340px]">
        <div className="space-y-4">
          <div className="card p-5">
            <div className="flex items-center gap-2 rounded-xl bg-emerald-50 p-3 text-sm text-emerald-700">
              <CheckCircle2 className="h-5 w-5" />
              Đặt hàng thành công lúc {formatDateTime(order.createdAt)}. PawMart sẽ gọi xác nhận trong 15 phút.
            </div>

            {order.status !== "CANCELLED" ? (
              <div className="mt-6 flex items-start justify-between gap-2">
                {STEPS.map((step, i) => {
                  const done = i <= currentIndex;
                  return (
                    <div key={step} className="flex flex-1 flex-col items-center text-center">
                      <div className="relative flex w-full items-center justify-center">
                        {i > 0 && (
                          <span className={`absolute left-0 top-3 h-0.5 w-1/2 ${i <= currentIndex ? "bg-brand" : "bg-line"}`} />
                        )}
                        {i < STEPS.length - 1 && (
                          <span className={`absolute right-0 top-3 h-0.5 w-1/2 ${i < currentIndex ? "bg-brand" : "bg-line"}`} />
                        )}
                        <span className={`relative z-10 flex h-6 w-6 items-center justify-center rounded-full ${done ? "bg-brand text-white" : "bg-white text-ink-light ring-2 ring-line"}`}>
                          {step === "PENDING" && <Clock3 className="h-3.5 w-3.5" />}
                          {step === "CONFIRMED" && <CheckCircle2 className="h-3.5 w-3.5" />}
                          {step === "SHIPPING" && <Truck className="h-3.5 w-3.5" />}
                          {step === "COMPLETED" && <Package className="h-3.5 w-3.5" />}
                        </span>
                      </div>
                      <p className={`mt-2 text-[11px] font-semibold ${done ? "text-brand" : "text-ink-light"}`}>
                        {ORDER_STATUS_LABEL[step]}
                      </p>
                    </div>
                  );
                })}
              </div>
            ) : (
              <div className="mt-4 flex items-center gap-2 rounded-xl bg-rose-50 p-3 text-sm text-rose-700">
                <XCircle className="h-5 w-5" /> Đơn hàng đã bị huỷ.
              </div>
            )}
          </div>

          <div className="card p-5">
            <h2 className="text-lg font-bold">Sản phẩm</h2>
            <div className="mt-3 divide-y divide-line">
              {order.items.map((item) => (
                <div key={item.id} className="flex items-center gap-3 py-3">
                  <div className="h-14 w-14 shrink-0 rounded-xl bg-surface/60 p-1">
                    {item.image ? <img src={item.image} alt="" className="h-full w-full object-contain" /> : <span className="flex h-full items-center justify-center text-xl">🐾</span>}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="line-clamp-2 text-sm font-semibold">{item.productName}</p>
                    <p className="text-xs text-ink-muted">{item.unit} · {formatVND(item.unitPrice)} × {item.quantity}</p>
                  </div>
                  <span className="text-sm font-bold">{formatVND(item.lineTotal)}</span>
                </div>
              ))}
            </div>
          </div>
        </div>

        <aside className="space-y-4">
          <div className="card p-5">
            <h2 className="text-sm font-bold uppercase tracking-wide">Thông tin giao hàng</h2>
            <div className="mt-3 space-y-2 text-sm">
              <p className="font-semibold">{order.receiverName}</p>
              <p className="flex items-center gap-2 text-ink-muted"><Phone className="h-3.5 w-3.5" /> {order.phone}</p>
              <p className="flex items-start gap-2 text-ink-muted"><MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0" /> {order.address}</p>
              {order.note && <p className="rounded-lg bg-surface p-2 text-xs text-ink-muted">Ghi chú: {order.note}</p>}
            </div>
            <div className="hline my-3" />
            <p className="text-xs text-ink-muted">Phương thức thanh toán</p>
            <p className="text-sm font-semibold">{PAYMENT_LABEL[order.paymentMethod]}</p>
          </div>

          <div className="card p-5">
            <h2 className="text-sm font-bold uppercase tracking-wide">Thanh toán</h2>
            <dl className="mt-3 space-y-2 text-sm">
              <div className="flex justify-between"><dt className="text-ink-muted">Tạm tính</dt><dd>{formatVND(order.subtotal)}</dd></div>
              {order.discount > 0 && (
                <div className="flex justify-between text-emerald-600"><dt>Giảm giá {order.voucherCode && `(${order.voucherCode})`}</dt><dd>-{formatVND(order.discount)}</dd></div>
              )}
              <div className="flex justify-between"><dt className="text-ink-muted">Vận chuyển</dt><dd>{order.shippingFee === 0 ? "Miễn phí" : formatVND(order.shippingFee)}</dd></div>
              <div className="hline my-2" />
              <div className="flex items-end justify-between">
                <dt className="font-semibold">Tổng cộng</dt>
                <dd className="text-xl font-bold text-brand">{formatVND(order.total)}</dd>
              </div>
            </dl>
          </div>

          {canCancel && (
            <button onClick={cancel} disabled={cancelling} className="btn-outline btn-md w-full border-rose-300 text-rose-600 hover:bg-rose-50">
              {cancelling ? "Đang huỷ..." : "Huỷ đơn hàng"}
            </button>
          )}
          <Link to="/account?tab=orders" className="btn-ghost btn-md w-full">← Về danh sách đơn hàng</Link>
        </aside>
      </div>
    </div>
  );
}
