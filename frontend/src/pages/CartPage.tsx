import { Link, useNavigate } from "react-router-dom";
import { ArrowRight, ShoppingBag, Tag, Trash2, Truck } from "lucide-react";
import { useCart } from "../context/CartContext";
import { formatVND } from "../lib/format";
import QuantityStepper from "../components/QuantityStepper";
import { EmptyState } from "../components/SectionHeader";

const FREE_THRESHOLD = 500000;
const SHIPPING_FEE = 25000;

export default function CartPage() {
  const { lines, subtotal, updateQuantity, remove, count } = useCart();
  const navigate = useNavigate();
  const shipping = subtotal >= FREE_THRESHOLD || subtotal === 0 ? 0 : SHIPPING_FEE;
  const missing = Math.max(FREE_THRESHOLD - subtotal, 0);

  if (lines.length === 0) {
    return (
      <div className="container-page py-10">
        <h1 className="mb-5 text-2xl font-bold">Giỏ hàng</h1>
        <EmptyState
          title="Giỏ hàng đang trống"
          description="Thêm thức ăn, pate hay phụ kiện cho Boss để bắt đầu mua sắm nhé!"
          action={<Link to="/products" className="btn-primary btn-md">Mua sắm ngay</Link>}
        />
      </div>
    );
  }

  return (
    <div className="container-page py-6">
      <h1 className="mb-5 text-2xl font-bold">
        Giỏ hàng <span className="text-sm font-normal text-ink-muted">({count} sản phẩm)</span>
      </h1>

      <div className="grid gap-6 lg:grid-cols-[1fr_360px]">
        <div className="space-y-3">
          {lines.map((line) => (
            <div key={line.productId} className="card flex flex-wrap items-center gap-4 p-3 sm:flex-nowrap">
              <Link to={`/products/${line.slug}`} className="h-20 w-20 shrink-0 overflow-hidden rounded-xl bg-surface/60 p-1.5">
                {line.image ? (
                  <img src={line.image} alt={line.name} className="h-full w-full object-contain" />
                ) : (
                  <div className="flex h-full items-center justify-center text-2xl">🐾</div>
                )}
              </Link>

              <div className="min-w-0 flex-1">
                <Link to={`/products/${line.slug}`} className="line-clamp-2 text-sm font-semibold hover:text-brand">
                  {line.name}
                </Link>
                {line.unit && <p className="mt-0.5 text-xs text-ink-muted">{line.unit}</p>}
                <p className="mt-1 text-sm font-bold text-brand">{formatVND(line.price)}</p>
              </div>

              <div className="flex items-center gap-3">
                <QuantityStepper
                  value={line.quantity}
                  max={line.stock}
                  size="sm"
                  onChange={(q) => updateQuantity(line.productId, q)}
                />
                <span className="w-24 text-right text-sm font-bold">{formatVND(line.price * line.quantity)}</span>
                <button
                  onClick={() => remove(line.productId)}
                  className="rounded-full p-2 text-ink-light transition hover:bg-rose-50 hover:text-rose-500"
                  aria-label="Xoá sản phẩm"
                >
                  <Trash2 className="h-4 w-4" />
                </button>
              </div>
            </div>
          ))}

          <Link to="/products" className="inline-flex items-center gap-1 text-sm font-semibold text-brand hover:underline">
            ← Tiếp tục mua sắm
          </Link>
        </div>

        <aside className="space-y-3">
          {missing > 0 && (
            <div className="rounded-xl border border-gold-dark/40 bg-gold-soft/60 p-3 text-xs text-orange-800">
              <p className="flex items-center gap-1.5 font-semibold">
                <Truck className="h-4 w-4" /> Mua thêm {formatVND(missing)} để được freeship!
              </p>
              <div className="mt-2 h-1.5 overflow-hidden rounded-full bg-white">
                <div
                  className="h-full rounded-full bg-gold-dark transition-all"
                  style={{ width: `${Math.min((subtotal / FREE_THRESHOLD) * 100, 100)}%` }}
                />
              </div>
            </div>
          )}

          <div className="card p-5">
            <h2 className="text-lg font-bold">Tóm tắt đơn hàng</h2>
            <dl className="mt-4 space-y-2 text-sm">
              <div className="flex justify-between">
                <dt className="text-ink-muted">Tạm tính</dt>
                <dd className="font-semibold">{formatVND(subtotal)}</dd>
              </div>
              <div className="flex justify-between">
                <dt className="text-ink-muted">Phí vận chuyển</dt>
                <dd className="font-semibold">{shipping === 0 ? "Miễn phí" : formatVND(shipping)}</dd>
              </div>
              <div className="hline my-2" />
              <div className="flex items-end justify-between">
                <dt className="font-semibold">Tổng cộng</dt>
                <dd className="text-xl font-bold text-brand">{formatVND(subtotal + shipping)}</dd>
              </div>
            </dl>
            <button onClick={() => navigate("/checkout")} className="btn-primary btn-lg mt-4 w-full">
              Thanh toán <ArrowRight className="h-4 w-4" />
            </button>
            <p className="mt-3 flex items-center justify-center gap-1.5 text-[11px] text-ink-muted">
              <Tag className="h-3.5 w-3.5" /> Nhập mã giảm giá ở bước thanh toán
            </p>
          </div>

          <div className="card p-4">
            <p className="flex items-center gap-2 text-xs font-semibold text-ink">
              <ShoppingBag className="h-4 w-4 text-brand" /> Quà tặng &amp; tích điểm
            </p>
            <p className="mt-1 text-xs text-ink-muted">
              Đơn hàng này giúp bạn tích được khoảng {Math.floor((subtotal + shipping) / 10000)} điểm PawMart Club.
            </p>
          </div>
        </aside>
      </div>
    </div>
  );
}
