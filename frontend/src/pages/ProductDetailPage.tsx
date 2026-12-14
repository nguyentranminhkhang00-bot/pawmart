import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import {
  ChevronRight,
  Clock3,
  Heart,
  MessageSquare,
  RotateCcw,
  ShieldCheck,
  ShoppingCart,
  Star,
  Truck,
  Zap,
} from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { Product, Review } from "../lib/types";
import { formatDate, formatNumber, formatVND } from "../lib/format";
import { useCart } from "../context/CartContext";
import { useAuth } from "../context/AuthContext";
import { useToast } from "../context/ToastContext";
import ProductCard from "../components/ProductCard";
import Rating from "../components/Rating";
import QuantityStepper from "../components/QuantityStepper";
import { Loading, SectionHeader } from "../components/SectionHeader";

export default function ProductDetailPage() {
  const { slug } = useParams();
  const navigate = useNavigate();
  const { add } = useCart();
  const { user } = useAuth();
  const { toast } = useToast();

  const [product, setProduct] = useState<Product | null>(null);
  const [related, setRelated] = useState<Product[]>([]);
  const [reviews, setReviews] = useState<Review[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [activeImage, setActiveImage] = useState(0);
  const [quantity, setQuantity] = useState(1);

  const [rating, setRating] = useState(5);
  const [comment, setComment] = useState("");
  const [sending, setSending] = useState(false);

  const load = () => {
    if (!slug) return;
    setLoading(true);
    api
      .get<Product>(`/products/${slug}`)
      .then(({ data }) => {
        setProduct(data);
        setActiveImage(0);
        setQuantity(1);
        setError("");
        return Promise.all([
          api.get<Product[]>(`/products/${slug}/related`),
          api.get<Review[]>(`/products/${data.id}/reviews`),
        ]);
      })
      .then(([r, rv]) => {
        setRelated(r.data);
        setReviews(rv.data);
      })
      .catch((e) => setError(errorMessage(e)))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [slug]);

  const submitReview = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!product) return;
    if (!user) {
      navigate("/login", { state: { from: `/products/${product.slug}` } });
      return;
    }
    setSending(true);
    try {
      await api.post(`/products/${product.id}/reviews`, { rating, comment });
      toast("Cảm ơn bạn đã đánh giá sản phẩm!", "success");
      setComment("");
      setRating(5);
      const [{ data: rv }, { data: fresh }] = await Promise.all([
        api.get<Review[]>(`/products/${product.id}/reviews`),
        api.get<Product>(`/products/${slug}`),
      ]);
      setReviews(rv);
      setProduct(fresh);
    } catch (err) {
      toast(errorMessage(err), "error");
    } finally {
      setSending(false);
    }
  };

  if (loading) return <Loading />;
  if (error || !product) {
    return (
      <div className="container-page py-20 text-center">
        <p className="text-4xl">🐾</p>
        <h1 className="mt-3 text-xl font-bold">Không tìm thấy sản phẩm</h1>
        <p className="mt-1 text-sm text-ink-muted">{error}</p>
        <Link to="/products" className="btn-primary btn-md mt-5">Về danh sách sản phẩm</Link>
      </div>
    );
  }

  const images = product.images?.length ? product.images : product.image ? [product.image] : [];
  const outOfStock = product.stock <= 0;
  const avg = reviews.length
    ? Math.round((reviews.reduce((s, r) => s + r.rating, 0) / reviews.length) * 10) / 10
    : product.rating;

  return (
    <div className="container-page py-6">
      <nav className="mb-4 flex flex-wrap items-center gap-1 text-xs text-ink-muted">
        <Link to="/" className="hover:text-brand">Trang chủ</Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to="/products" className="hover:text-brand">Sản phẩm</Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <Link to={`/products?category=${product.category.slug}`} className="hover:text-brand">
          {product.category.name}
        </Link>
        <ChevronRight className="h-3.5 w-3.5" />
        <span className="font-semibold text-ink line-clamp-1">{product.name}</span>
      </nav>

      <div className="grid gap-8 lg:grid-cols-[420px_1fr]">
        {/* Gallery */}
        <div className="mx-auto w-full max-w-[440px] lg:max-w-none">
          <div className="relative overflow-hidden rounded-2xl border border-line bg-surface/50 p-4">
            <div className="aspect-square">
              {images[activeImage] ? (
                <img src={images[activeImage]} alt={product.name} className="h-full w-full object-contain" />
              ) : (
                <div className="flex h-full items-center justify-center text-7xl">🐾</div>
              )}
            </div>
            {product.discountPercent > 0 && (
              <span className="absolute left-3 top-3 rounded-md bg-gold px-2 py-1 text-xs font-bold text-ink">
                -{product.discountPercent}%
              </span>
            )}
          </div>
          {images.length > 1 && (
            <div className="mt-3 flex gap-2 overflow-x-auto">
              {images.map((img, i) => (
                <button
                  key={i}
                  onClick={() => setActiveImage(i)}
                  className={`h-16 w-16 shrink-0 overflow-hidden rounded-xl border-2 bg-white p-1 ${
                    activeImage === i ? "border-brand" : "border-line"
                  }`}
                >
                  <img src={img} alt="" className="h-full w-full object-contain" />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Info */}
        <div>
          {product.brand && (
            <Link to={`/products?brand=${product.brand.slug}`} className="text-xs font-bold uppercase tracking-wide text-brand">
              {product.brand.name}
            </Link>
          )}
          <h1 className="mt-1 text-2xl font-bold leading-snug sm:text-3xl">{product.name}</h1>

          <div className="mt-2 flex flex-wrap items-center gap-3 text-sm">
            <Rating value={avg} size={16} showValue={false} />
            <span className="font-semibold">{avg.toFixed(1)}</span>
            <span className="text-ink-muted">({product.reviewCount} đánh giá)</span>
            <span className="text-ink-light">·</span>
            <span className="text-ink-muted">Đã bán {formatNumber(product.soldCount)}</span>
            {product.sku && (
              <>
                <span className="text-ink-light">·</span>
                <span className="text-ink-muted">SKU: {product.sku}</span>
              </>
            )}
          </div>

          <div className="mt-4 rounded-2xl bg-brand-soft/50 p-4">
            <div className="flex flex-wrap items-end gap-3">
              <span className="text-3xl font-bold text-brand">{formatVND(product.effectivePrice)}</span>
              {product.salePrice && product.salePrice < product.price && (
                <>
                  <span className="pb-1 text-base text-ink-light line-through">{formatVND(product.price)}</span>
                  <span className="mb-1 rounded-md bg-rose-100 px-2 py-0.5 text-xs font-bold text-rose-600">
                    Tiết kiệm {formatVND(product.price - product.salePrice)}
                  </span>
                </>
              )}
            </div>
            {product.unit && <p className="mt-1 text-xs text-ink-muted">Đơn vị: {product.unit}</p>}
          </div>

          {product.shortDescription && (
            <p className="mt-4 text-sm leading-relaxed text-ink-muted">{product.shortDescription}</p>
          )}

          <div className="mt-4 flex items-center gap-2 text-sm">
            <span className={`badge ${outOfStock ? "bg-rose-100 text-rose-600" : "bg-emerald-100 text-emerald-700"}`}>
              {outOfStock ? "Hết hàng" : `Còn ${product.stock} sản phẩm`}
            </span>
            {product.featured && <span className="badge bg-gold-soft text-orange-700">Nổi bật</span>}
          </div>

          <div className="mt-5 flex flex-wrap items-center gap-3">
            <QuantityStepper value={quantity} max={Math.max(product.stock, 1)} onChange={setQuantity} />
            <button
              disabled={outOfStock}
              onClick={() => {
                const result = add(product, quantity);
                toast(result.message, result.ok ? "success" : "error");
              }}
              className="btn-primary btn-md flex-1 sm:flex-none"
            >
              <ShoppingCart className="h-4 w-4" /> Thêm vào giỏ
            </button>
            <button
              disabled={outOfStock}
              onClick={() => {
                const result = add(product, quantity);
                if (result.ok) navigate("/checkout");
                else toast(result.message, "error");
              }}
              className="btn-gold btn-md"
            >
              <Zap className="h-4 w-4" /> Mua ngay
            </button>
            <button className="flex h-11 w-11 items-center justify-center rounded-full border border-line text-ink-muted hover:border-rose-300 hover:text-rose-500">
              <Heart className="h-5 w-5" />
            </button>
          </div>

          <div className="mt-6 grid gap-2 sm:grid-cols-2">
            {[
              { icon: Truck, title: "Giao nhanh 2 giờ", desc: "Nội thành TP.HCM" },
              { icon: ShieldCheck, title: "100% chính hãng", desc: "Cam kết chất lượng" },
              { icon: RotateCcw, title: "Đổi trả trong 7 ngày", desc: "Nếu lỗi từ nhà sản xuất" },
              { icon: Clock3, title: "Hỗ trợ 8:00 - 21:30", desc: "Hotline 1900 1234" },
            ].map((f) => (
              <div key={f.title} className="flex items-center gap-2.5 rounded-xl border border-line bg-white px-3 py-2.5">
                <f.icon className="h-5 w-5 shrink-0 text-brand" />
                <div className="leading-tight">
                  <p className="text-xs font-bold">{f.title}</p>
                  <p className="text-[11px] text-ink-muted">{f.desc}</p>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Description + reviews */}
      <div className="mt-10 grid gap-6 lg:grid-cols-[1fr_360px]">
        <div className="space-y-6">
          <div className="card p-5">
            <h2 className="text-lg font-bold">Mô tả sản phẩm</h2>
            <div className="mt-3 space-y-3 text-sm leading-relaxed text-ink-muted">
              {(product.description ?? "").split("\n").filter(Boolean).map((line, i) => (
                <p key={i}>{line}</p>
              ))}
            </div>
            <div className="mt-4 grid gap-2 rounded-xl bg-surface/70 p-4 text-xs sm:grid-cols-2">
              <p><span className="text-ink-muted">Danh mục:</span> <b>{product.category.name}</b></p>
              <p><span className="text-ink-muted">Thương hiệu:</span> <b>{product.brand?.name ?? "Đang cập nhật"}</b></p>
              <p><span className="text-ink-muted">Quy cách:</span> <b>{product.unit ?? "—"}</b></p>
              <p><span className="text-ink-muted">Tồn kho:</span> <b>{product.stock}</b></p>
            </div>
          </div>

          <div className="card p-5">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h2 className="flex items-center gap-2 text-lg font-bold">
                <MessageSquare className="h-5 w-5 text-brand" /> Đánh giá sản phẩm
              </h2>
              <div className="flex items-center gap-2">
                <span className="text-2xl font-bold text-brand">{avg.toFixed(1)}</span>
                <div>
                  <Rating value={avg} showValue={false} />
                  <p className="text-[11px] text-ink-muted">{reviews.length} đánh giá</p>
                </div>
              </div>
            </div>

            <form onSubmit={submitReview} className="mt-4 rounded-xl border border-line bg-surface/40 p-4">
              <p className="text-sm font-semibold">
                {user ? `Đánh giá với tên ${user.fullName}` : "Đăng nhập để gửi đánh giá của bạn"}
              </p>
              <div className="mt-2 flex items-center gap-1">
                {[1, 2, 3, 4, 5].map((i) => (
                  <button
                    key={i}
                    type="button"
                    onClick={() => setRating(i)}
                    aria-label={`${i} sao`}
                    className="p-0.5"
                  >
                    <Star className={`h-6 w-6 ${i <= rating ? "fill-gold text-gold" : "fill-line text-line"}`} />
                  </button>
                ))}
                <span className="ml-2 text-xs text-ink-muted">{rating}/5</span>
              </div>
              <textarea
                value={comment}
                onChange={(e) => setComment(e.target.value)}
                rows={3}
                required
                placeholder="Chia sẻ cảm nhận của bạn về sản phẩm..."
                className="input mt-3 resize-none"
              />
              <button disabled={sending} className="btn-primary btn-sm mt-3">
                {sending ? "Đang gửi..." : "Gửi đánh giá"}
              </button>
            </form>

            <div className="mt-4 divide-y divide-line">
              {reviews.length === 0 && (
                <p className="py-6 text-center text-sm text-ink-muted">Chưa có đánh giá nào. Hãy là người đầu tiên!</p>
              )}
              {reviews.map((r) => (
                <div key={r.id} className="py-4">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2">
                      <span className="flex h-8 w-8 items-center justify-center rounded-full bg-brand-soft text-xs font-bold text-brand">
                        {r.authorName.charAt(0)}
                      </span>
                      <div>
                        <p className="text-sm font-semibold">{r.authorName}</p>
                        <Rating value={r.rating} showValue={false} size={12} />
                      </div>
                    </div>
                    <span className="text-xs text-ink-light">{formatDate(r.createdAt)}</span>
                  </div>
                  <p className="mt-2 text-sm text-ink-muted">{r.comment}</p>
                </div>
              ))}
            </div>
          </div>
        </div>

        <aside className="space-y-4">
          <div className="card p-4">
            <h3 className="text-sm font-bold uppercase tracking-wide text-ink">Cam kết của PawMart</h3>
            <ul className="mt-3 space-y-2 text-xs text-ink-muted">
              <li className="flex gap-2"><ShieldCheck className="h-4 w-4 shrink-0 text-brand" /> Sản phẩm nhập khẩu chính ngạch, có tem chống hàng giả.</li>
              <li className="flex gap-2"><Truck className="h-4 w-4 shrink-0 text-brand" /> Miễn phí giao hàng cho đơn từ 500.000đ.</li>
              <li className="flex gap-2"><RotateCcw className="h-4 w-4 shrink-0 text-brand" /> Hỗ trợ đổi trả 7 ngày nếu sản phẩm lỗi.</li>
            </ul>
          </div>
          <div className="rounded-2xl bg-gradient-to-br from-brand to-brand-light p-4 text-white">
            <p className="text-xs font-semibold uppercase tracking-wide text-gold">Tư vấn miễn phí</p>
            <p className="mt-1 text-sm">Gọi 1900 1234 để được bác sĩ thú y tư vấn dinh dưỡng cho Boss.</p>
          </div>
        </aside>
      </div>

      {related.length > 0 && (
        <section className="mt-12">
          <SectionHeader title="Sản phẩm tương tự" subtitle={`Cùng danh mục ${product.category.name}`} />
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
            {related.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
