import { useEffect, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { BadgeCheck, CreditCard, Loader2, MapPin, Ticket, Truck, Wallet } from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { Address, Order } from "../lib/types";
import { formatVND } from "../lib/format";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import { EmptyState } from "../components/SectionHeader";

const FREE_THRESHOLD = 500000;
const SHIPPING_FEE = 25000;

export default function CheckoutPage() {
  const { lines, subtotal, clear } = useCart();
  const { user } = useAuth();
  const { toast } = useToast();
  const navigate = useNavigate();

  const [receiverName, setReceiverName] = useState(user?.fullName ?? "");
  const [phone, setPhone] = useState(user?.phone ?? "");
  const [address, setAddress] = useState("");
  const [note, setNote] = useState("");
  const [paymentMethod, setPaymentMethod] = useState<"COD" | "BANK_TRANSFER">("COD");
  const [voucherCode, setVoucherCode] = useState("");
  const [discount, setDiscount] = useState(0);
  const [voucherTitle, setVoucherTitle] = useState("");
  const [checkingVoucher, setCheckingVoucher] = useState(false);
  const [placing, setPlacing] = useState(false);
  const [addresses, setAddresses] = useState<Address[]>([]);

  const shipping = subtotal >= FREE_THRESHOLD ? 0 : SHIPPING_FEE;
  const total = Math.max(subtotal - discount, 0) + shipping;

  useEffect(() => {
    if (!user) return;
    api
      .get<Address[]>("/account/addresses")
      .then(({ data }) => {
        setAddresses(data);
        const def = data.find((a) => a.defaultAddress) ?? data[0];
        if (def) {
          setReceiverName(def.receiverName);
          setPhone(def.phone);
          setAddress([def.line, def.ward, def.district, def.city].filter(Boolean).join(", "));
        }
      })
      .catch(() => undefined);
  }, [user]);

  const applyVoucher = async () => {
    if (!voucherCode.trim()) return;
    setCheckingVoucher(true);
    try {
      const { data } = await api.post<{ code: string; title: string; discount: number; message: string }>(
        "/vouchers/apply",
        { code: voucherCode.trim(), subtotal },
      );
      setDiscount(data.discount);
      setVoucherTitle(data.title);
      toast(data.message, "success");
    } catch (e) {
      setDiscount(0);
      setVoucherTitle("");
      toast(errorMessage(e), "error");
    } finally {
      setCheckingVoucher(false);
    }
  };

  const placeOrder = async (e: React.FormEvent) => {
    e.preventDefault();
    if (lines.length === 0) return;
    setPlacing(true);
    try {
      const { data } = await api.post<Order>("/orders", {
        receiverName,
        phone,
        address,
        note,
        paymentMethod,
        voucherCode: discount > 0 ? voucherCode.trim() : undefined,
        items: lines.map((l) => ({ productId: l.productId, quantity: l.quantity })),
      });
      clear();
      toast("Đặt hàng thành công! PawMart sẽ liên hệ xác nhận.", "success");
      navigate(`/orders/${data.code}`, { replace: true });
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setPlacing(false);
    }
  };

  if (lines.length === 0) {
    return (
      <div className="container-page py-10">
        <EmptyState
          title="Chưa có gì để thanh toán"
          description="Giỏ hàng trống. Hãy chọn sản phẩm trước khi thanh toán."
          action={<Link to="/products" className="btn-primary btn-md">Mua sắm ngay</Link>}
        />
      </div>
    );
  }

  return (
    <div className="container-page py-6">
      <h1 className="mb-5 text-2xl font-bold">Thanh toán</h1>

      <form onSubmit={placeOrder} className="grid gap-6 lg:grid-cols-[1fr_380px]">
        <div className="space-y-4">
          <section className="card p-5">
            <h2 className="flex items-center gap-2 text-lg font-bold">
              <MapPin className="h-5 w-5 text-brand" /> Thông tin giao hàng
            </h2>

            {addresses.length > 0 && (
              <div className="mt-3 flex flex-wrap gap-2">
                {addresses.map((a) => (
                  <button
                    key={a.id}
                    type="button"
                    onClick={() => {
                      setReceiverName(a.receiverName);
                      setPhone(a.phone);
                      setAddress([a.line, a.ward, a.district, a.city].filter(Boolean).join(", "));
                    }}
                    className="rounded-xl border border-line px-3 py-2 text-left text-xs hover:border-brand hover:bg-brand-soft/40"
                  >
                    <span className="block font-semibold">{a.receiverName} · {a.phone}</span>
                    <span className="block text-ink-muted">{a.line}, {a.district ?? a.city}</span>
                  </button>
                ))}
              </div>
            )}

            <div className="mt-4 grid gap-3 sm:grid-cols-2">
              <div>
                <label className="label">Tên người nhận *</label>
                <input required value={receiverName} onChange={(e) => setReceiverName(e.target.value)} className="input" placeholder="Nguyễn Văn A" />
              </div>
              <div>
                <label className="label">Số điện thoại *</label>
                <input required value={phone} onChange={(e) => setPhone(e.target.value)} className="input" placeholder="0912 345 678" />
              </div>
            </div>
            <div className="mt-3">
              <label className="label">Địa chỉ giao hàng *</label>
              <input required value={address} onChange={(e) => setAddress(e.target.value)} className="input" placeholder="Số nhà, đường, phường, quận, tỉnh/thành" />
            </div>
            <div className="mt-3">
              <label className="label">Ghi chú cho người bán</label>
              <textarea value={note} onChange={(e) => setNote(e.target.value)} rows={2} className="input resize-none" placeholder="Ví dụ: giao ngoài giờ hành chính, gọi trước khi giao..." />
            </div>
          </section>

          <section className="card p-5">
            <h2 className="flex items-center gap-2 text-lg font-bold">
              <Wallet className="h-5 w-5 text-brand" /> Phương thức thanh toán
            </h2>
            <div className="mt-3 grid gap-2 sm:grid-cols-2">
              <label className={`flex cursor-pointer items-start gap-3 rounded-xl border p-3 ${paymentMethod === "COD" ? "border-brand bg-brand-soft/40" : "border-line"}`}>
                <input type="radio" name="payment" checked={paymentMethod === "COD"} onChange={() => setPaymentMethod("COD")} className="mt-1 accent-brand" />
                <div>
                  <p className="flex items-center gap-1.5 text-sm font-semibold"><Truck className="h-4 w-4" /> Thanh toán khi nhận hàng</p>
                  <p className="mt-0.5 text-xs text-ink-muted">Kiểm tra hàng rồi mới thanh toán cho shipper.</p>
                </div>
              </label>
              <label className={`flex cursor-pointer items-start gap-3 rounded-xl border p-3 ${paymentMethod === "BANK_TRANSFER" ? "border-brand bg-brand-soft/40" : "border-line"}`}>
                <input type="radio" name="payment" checked={paymentMethod === "BANK_TRANSFER"} onChange={() => setPaymentMethod("BANK_TRANSFER")} className="mt-1 accent-brand" />
                <div>
                  <p className="flex items-center gap-1.5 text-sm font-semibold"><CreditCard className="h-4 w-4" /> Chuyển khoản</p>
                  <p className="mt-0.5 text-xs text-ink-muted">PawMart gửi thông tin chuyển khoản sau khi xác nhận.</p>
                </div>
              </label>
            </div>
          </section>

          <section className="card p-5">
            <h2 className="flex items-center gap-2 text-lg font-bold">
              <Ticket className="h-5 w-5 text-brand" /> Mã giảm giá
            </h2>
            <div className="mt-3 flex gap-2">
              <input
                value={voucherCode}
                onChange={(e) => setVoucherCode(e.target.value.toUpperCase())}
                className="input"
                placeholder="Nhập mã, ví dụ PAW10"
              />
              <button type="button" onClick={applyVoucher} disabled={checkingVoucher} className="btn-outline btn-md shrink-0">
                {checkingVoucher ? <Loader2 className="h-4 w-4 animate-spin" /> : "Áp dụng"}
              </button>
            </div>
            {discount > 0 && (
              <p className="mt-2 flex items-center gap-1.5 text-xs font-semibold text-emerald-600">
                <BadgeCheck className="h-4 w-4" /> {voucherTitle} — giảm {formatVND(discount)}
              </p>
            )}
          </section>
        </div>

        <aside>
          <div className="card sticky top-40 p-5">
            <h2 className="text-lg font-bold">Đơn hàng của bạn</h2>
            <div className="mt-3 max-h-64 space-y-2 overflow-y-auto pr-1">
              {lines.map((l) => (
                <div key={l.productId} className="flex items-center gap-2">
                  <div className="h-11 w-11 shrink-0 rounded-lg bg-surface/60 p-1">
                    {l.image ? <img src={l.image} alt="" className="h-full w-full object-contain" /> : <span className="flex h-full items-center justify-center">🐾</span>}
                  </div>
                  <div className="min-w-0 flex-1">
                    <p className="line-clamp-1 text-xs font-semibold">{l.name}</p>
                    <p className="text-[11px] text-ink-muted">SL: {l.quantity}</p>
                  </div>
                  <span className="text-xs font-bold">{formatVND(l.price * l.quantity)}</span>
                </div>
              ))}
            </div>
            <div className="hline my-3" />
            <dl className="space-y-2 text-sm">
              <div className="flex justify-between"><dt className="text-ink-muted">Tạm tính</dt><dd className="font-semibold">{formatVND(subtotal)}</dd></div>
              {discount > 0 && (
                <div className="flex justify-between text-emerald-600"><dt>Giảm giá</dt><dd className="font-semibold">-{formatVND(discount)}</dd></div>
              )}
              <div className="flex justify-between"><dt className="text-ink-muted">Vận chuyển</dt><dd className="font-semibold">{shipping === 0 ? "Miễn phí" : formatVND(shipping)}</dd></div>
              <div className="hline my-1" />
              <div className="flex items-end justify-between">
                <dt className="font-semibold">Tổng thanh toán</dt>
                <dd className="text-xl font-bold text-brand">{formatVND(total)}</dd>
              </div>
            </dl>
            <button disabled={placing} className="btn-primary btn-lg mt-4 w-full">
              {placing ? <><Loader2 className="h-4 w-4 animate-spin" /> Đang đặt hàng...</> : "Đặt hàng"}
            </button>
            <p className="mt-3 text-center text-[11px] text-ink-muted">
              Bằng việc đặt hàng, bạn đồng ý với điều khoản của PawMart.
            </p>
          </div>
        </aside>
      </form>
    </div>
  );
}
