import { useEffect, useMemo, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import {
  ChevronLeft,
  ChevronRight,
  Clock3,
  Copy,
  Gift,
  MapPin,
  Phone,
  ShieldCheck,
  Sparkles,
  Star,
  Truck,
  Wallet,
} from "lucide-react";
import { api, errorMessage } from "../lib/api";
import type { HomeData, Product } from "../lib/types";
import { formatNumber, formatVND, POST_CATEGORY_LABEL } from "../lib/format";
import ProductCard from "../components/ProductCard";
import { Loading, SectionHeader } from "../components/SectionHeader";
import { useToast } from "../context/ToastContext";

const SLIDES = [
  {
    tag: "TẶNG VOUCHER 185K",
    title: "Đón Boss về nhà,",
    highlight: "ưu đãi ngập tràn",
    desc: "Thức ăn hạt, pate và phụ kiện chính hãng — giảm đến 25% cho thành viên mới.",
    cta: "Mua ngay",
    to: "/products?sort=best_selling",
    emoji: ["🐱", "🐶", "🦴"],
    from: "#054CFF",
    to2: "#3B76FF",
  },
  {
    tag: "GIAO NHANH 2 GIỜ",
    title: "Boss đói rồi!",
    highlight: "PawMart giao ngay",
    desc: "Nội thành TP.HCM giao trong 2 giờ. Freeship toàn quốc cho đơn từ 500.000đ.",
    cta: "Đặt hàng ngay",
    to: "/products",
    emoji: ["🚚", "🥫", "🐾"],
    from: "#0B2E8F",
    to2: "#054CFF",
  },
  {
    tag: "NOEL NÀY, BOSS CŨNG CÓ QUÀ",
    title: "Giáng sinh an lành",
    highlight: "cùng Sen và Boss",
    desc: "Combo quà tặng, đồ chơi và pate thưởng — số lượng có hạn, săn ngay kẻo lỡ.",
    cta: "Xem ưu đãi",
    to: "/products?featured=true",
    emoji: ["🎄", "🎁", "🐕"],
    from: "#8A1538",
    to2: "#C8102E",
  },
];

const BENEFITS = [
  { icon: Truck, title: "Giao hỏa tốc 2H", desc: "Nội thành TP.HCM" },
  { icon: ShieldCheck, title: "Freeship toàn quốc", desc: "Từ hạng Gold" },
  { icon: Wallet, title: "Voucher tháng hạng", desc: "Đơn 500.000đ mỗi cấp mới" },
  { icon: Star, title: "1.000 điểm = 1.000đ giảm", desc: "Hoàn đến 7,5% giá trị đơn" },
  { icon: Gift, title: "Đổi trả miễn phí", desc: "Trong 7 ngày" },
];

export default function HomePage() {
  const [data, setData] = useState<HomeData | null>(null);
  const [error, setError] = useState("");
  const [slide, setSlide] = useState(0);
  const [pet, setPet] = useState<"CAT" | "DOG">("CAT");
  const [featured, setFeatured] = useState<Product[]>([]);
  const [featuredLoading, setFeaturedLoading] = useState(false);
  const { toast } = useToast();
  const navigate = useNavigate();

  useEffect(() => {
    api
      .get<HomeData>("/home")
      .then(({ data }) => setData(data))
      .catch((e) => setError(errorMessage(e)));
  }, []);

  useEffect(() => {
    setFeaturedLoading(true);
    api
      .get<{ content: Product[] }>("/products", { params: { petType: pet, size: 8, sort: "best_selling" } })
      .then(({ data }) => setFeatured(data.content))
      .catch((e) => toast(errorMessage(e), "error"))
      .finally(() => setFeaturedLoading(false));
  }, [pet, toast]);

  useEffect(() => {
    const timer = window.setInterval(() => setSlide((s) => (s + 1) % SLIDES.length), 6000);
    return () => window.clearInterval(timer);
  }, []);

  const postsByCategory = useMemo(() => {
    const groups = { PROMOTION: [] as HomeData["posts"], CARE: [] as HomeData["posts"], NEWS: [] as HomeData["posts"] };
    (data?.posts ?? []).forEach((p) => groups[p.category].push(p));
    return groups;
  }, [data]);

  if (error) {
    return (
      <div className="container-page py-16">
        <div className="rounded-2xl border border-rose-200 bg-rose-50 p-6 text-sm text-rose-700">
          {error}
          <button onClick={() => window.location.reload()} className="ml-3 font-semibold underline">
            Thử lại
          </button>
        </div>
      </div>
    );
  }

  if (!data) return <Loading label="Đang tải PawMart..." />;

  const active = SLIDES[slide];

  return (
    <div>
      {/* Hero */}
      <section className="container-page pt-4">
        <div className="relative overflow-hidden rounded-3xl">
          <div
            className="flex min-h-[300px] flex-col justify-center gap-4 px-6 py-10 text-white transition-all duration-500 sm:min-h-[360px] sm:px-12"
            style={{ background: `linear-gradient(120deg, ${active.from}, ${active.to2})` }}
          >
            <span className="w-fit rounded-full bg-white/15 px-3 py-1 text-xs font-bold tracking-wide backdrop-blur">
              {active.tag}
            </span>
            <div className="max-w-xl">
              <h1 className="text-3xl font-bold leading-tight sm:text-5xl">
                {active.title}
                <br />
                <span className="text-gold">{active.highlight}</span>
              </h1>
              <p className="mt-3 max-w-md text-sm text-white/85 sm:text-base">{active.desc}</p>
            </div>
            <div className="flex flex-wrap items-center gap-3">
              <Link to={active.to} className="btn-gold btn-md">
                {active.cta}
              </Link>
              <button
                onClick={() => navigate("/products?featured=true")}
                className="btn btn-md border border-white/40 text-white hover:bg-white/10"
              >
                Sản phẩm nổi bật
              </button>
            </div>
            <div className="pointer-events-none absolute right-4 top-1/2 hidden -translate-y-1/2 gap-3 text-7xl sm:flex sm:text-8xl">
              {active.emoji.map((e, i) => (
                <span key={i} className={i === 1 ? "translate-y-4" : i === 2 ? "-translate-y-2" : ""}>
                  {e}
                </span>
              ))}
            </div>
          </div>

          <button
            onClick={() => setSlide((s) => (s - 1 + SLIDES.length) % SLIDES.length)}
            className="absolute left-3 top-1/2 flex h-9 w-9 -translate-y-1/2 items-center justify-center rounded-full bg-white/85 text-ink shadow-card hover:bg-white"
            aria-label="Banner trước"
          >
            <ChevronLeft className="h-5 w-5" />
          </button>
          <button
            onClick={() => setSlide((s) => (s + 1) % SLIDES.length)}
            className="absolute right-3 top-1/2 flex h-9 w-9 -translate-y-1/2 items-center justify-center rounded-full bg-white/85 text-ink shadow-card hover:bg-white"
            aria-label="Banner tiếp theo"
          >
            <ChevronRight className="h-5 w-5" />
          </button>

          <div className="absolute bottom-4 left-1/2 flex -translate-x-1/2 items-center gap-2 rounded-full bg-black/25 px-3 py-1.5">
            {SLIDES.map((_, i) => (
              <button
                key={i}
                onClick={() => setSlide(i)}
                aria-label={`Đến banner ${i + 1}`}
                className={`h-2 rounded-full transition-all ${i === slide ? "w-6 bg-white" : "w-2 bg-white/50"}`}
              />
            ))}
          </div>
        </div>
      </section>

      {/* Benefits */}
      <section className="container-page mt-5">
        <div className="grid grid-cols-2 divide-line rounded-2xl border border-line bg-white px-2 py-3 shadow-card md:grid-cols-5 md:divide-x">
          {BENEFITS.map((b) => (
            <div key={b.title} className="flex items-center gap-2.5 px-3 py-2">
              <b.icon className="h-6 w-6 shrink-0 text-brand" />
              <div className="leading-tight">
                <p className="text-xs font-bold text-ink sm:text-sm">{b.title}</p>
                <p className="text-[11px] text-ink-muted">{b.desc}</p>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Vouchers */}
      <section className="container-page mt-8">
        <SectionHeader
          title="Mã giảm giá"
          subtitle="Lưu về ví, dùng khi thanh toán"
          icon={<Sparkles className="h-5 w-5 text-brand" />}
        />
        <div className="no-scrollbar flex gap-3 overflow-x-auto pb-1">
          {data.vouchers.map((v) => (
            <div
              key={v.id}
              className="relative min-w-[230px] max-w-[260px] flex-1 overflow-hidden rounded-xl border border-dashed border-gold-dark bg-gold-soft/60 p-3"
            >
              <div className="absolute -right-6 -top-6 h-16 w-16 rounded-full bg-gold/40" />
              <p className="text-[11px] font-semibold uppercase tracking-wide text-orange-700">
                {v.type === "PERCENT" ? `Giảm ${v.value}%` : `Giảm ${formatVND(v.value)}`}
              </p>
              <p className="mt-0.5 line-clamp-2 min-h-[34px] text-sm font-bold text-ink">{v.title}</p>
              <p className="mt-1 text-[11px] text-ink-muted">
                {v.minOrder > 0 ? `Đơn tối thiểu ${formatVND(v.minOrder)}` : "Áp dụng mọi đơn hàng"}
              </p>
              <div className="mt-2 flex items-center justify-between gap-2">
                <span className="rounded-md border border-dashed border-brand/50 bg-white px-2 py-1 font-mono text-xs font-bold text-brand">
                  {v.code}
                </span>
                <button
                  onClick={() => {
                    void navigator.clipboard?.writeText(v.code);
                    toast(`Đã lưu mã ${v.code}`, "success");
                  }}
                  className="inline-flex items-center gap-1 rounded-full bg-brand px-2.5 py-1 text-[11px] font-semibold text-white hover:bg-brand-dark"
                >
                  <Copy className="h-3 w-3" /> Lưu
                </button>
              </div>
            </div>
          ))}
        </div>
      </section>

      {/* Promo banners */}
      <section className="container-page mt-8 grid gap-3 md:grid-cols-2">
        <Link
          to="/products?petType=DOG&sort=best_selling"
          className="group relative overflow-hidden rounded-2xl bg-gradient-to-r from-brand to-brand-light p-6 text-white"
        >
          <p className="text-xs font-bold uppercase tracking-wider text-gold">Deal mới mỗi ngày</p>
          <h3 className="mt-2 max-w-[70%] text-xl font-bold leading-snug">Thức ăn hạt dinh dưỡng cho Cún cưng</h3>
          <span className="mt-4 inline-flex items-center gap-1 text-sm font-semibold underline">Mua ngay →</span>
          <span className="absolute -bottom-2 right-3 text-7xl opacity-90 transition group-hover:scale-110">🐕</span>
        </Link>
        <Link
          to="/products?petType=CAT&sort=newest"
          className="group relative overflow-hidden rounded-2xl bg-gradient-to-r from-[#7A3CFF] to-[#B388FF] p-6 text-white"
        >
          <p className="text-xs font-bold uppercase tracking-wider text-gold">Mèo yêu</p>
          <h3 className="mt-2 max-w-[70%] text-xl font-bold leading-snug">Sữa tắm &amp; phụ kiện vệ sinh cho Mèo</h3>
          <span className="mt-4 inline-flex items-center gap-1 text-sm font-semibold underline">Mua ngay →</span>
          <span className="absolute -bottom-2 right-3 text-7xl opacity-90 transition group-hover:scale-110">🐈</span>
        </Link>
      </section>

      {/* Categories */}
      <section className="container-page mt-10">
        <SectionHeader title="Mua sắm theo danh mục" subtitle="Chọn đúng nhu cầu cho Boss" to="/products" />
        <div className="grid grid-cols-3 gap-3 sm:grid-cols-4 lg:grid-cols-8">
          {data.categories.map((c) => (
            <Link
              key={c.id}
              to={`/products?category=${c.slug}`}
              className="group flex flex-col items-center gap-2 rounded-2xl border border-line bg-white px-2 py-4 text-center transition hover:-translate-y-0.5 hover:border-brand/40 hover:shadow-card"
            >
              <span className="flex h-12 w-12 items-center justify-center rounded-full bg-brand-soft text-2xl transition group-hover:bg-brand group-hover:text-white">
                {c.icon ?? "🐾"}
              </span>
              <span className="line-clamp-2 text-xs font-semibold leading-tight">{c.name}</span>
            </Link>
          ))}
        </div>
      </section>

      {/* Featured */}
      <section className="container-page mt-10">
        <SectionHeader title="Sản phẩm nổi bật" subtitle="Bán chạy nhất tuần này" to="/products?sort=best_selling">
          <div className="flex rounded-full bg-surface p-1">
            {(["CAT", "DOG"] as const).map((p) => (
              <button
                key={p}
                onClick={() => setPet(p)}
                className={`rounded-full px-3 py-1.5 text-xs font-semibold transition ${
                  pet === p ? "bg-white text-brand shadow-card" : "text-ink-muted"
                }`}
              >
                {p === "CAT" ? "🐈 Mèo" : "🐕 Chó"}
              </button>
            ))}
          </div>
        </SectionHeader>

        {featuredLoading ? (
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
            {Array.from({ length: 8 }).map((_, i) => (
              <div key={i} className="h-[320px] animate-pulse rounded-2xl bg-surface" />
            ))}
          </div>
        ) : (
          <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-4">
            {featured.map((p) => (
              <ProductCard key={p.id} product={p} />
            ))}
          </div>
        )}
      </section>

      {/* Brands */}
      <section className="container-page mt-10">
        <SectionHeader title="Brands Boss mê" subtitle="Thương hiệu chính hãng, có tem chống giả" />
        <div className="grid grid-cols-2 gap-3 sm:grid-cols-3 lg:grid-cols-5">
          {data.brands.map((b) => (
            <Link
              key={b.id}
              to={`/products?brand=${b.slug}`}
              className="flex flex-col items-center justify-center gap-1 rounded-2xl border border-line bg-white px-3 py-5 text-center transition hover:border-brand/40 hover:shadow-card"
            >
              <span className="text-sm font-bold text-ink">{b.name}</span>
              <span className="text-[11px] text-ink-muted">{b.origin}</span>
            </Link>
          ))}
        </div>
      </section>

      {/* Magazine */}
      <section className="container-page mt-10">
        <SectionHeader title="PawMart's Magazine" subtitle="Kiến thức chăm sóc và tin tức mới nhất" to="/blog" />
        <div className="grid gap-6 md:grid-cols-3">
          {(Object.keys(postsByCategory) as Array<keyof typeof postsByCategory>).map((key, idx) => {
            const colors = ["from-brand to-brand-light", "from-emerald-500 to-teal-400", "from-orange-500 to-amber-400"];
            const first = postsByCategory[key][0];
            return (
              <div key={key} className="card overflow-hidden">
                <div className={`flex h-24 items-center justify-between bg-gradient-to-r ${colors[idx]} px-4 text-white`}>
                  <span className="text-sm font-bold uppercase tracking-wide">{POST_CATEGORY_LABEL[key]}</span>
                  <span className="text-3xl">{key === "PROMOTION" ? "🎉" : key === "CARE" ? "🩺" : "📰"}</span>
                </div>
                <div className="p-4">
                  {first && (
                    <Link to={`/blog/${first.slug}`} className="line-clamp-2 text-sm font-bold hover:text-brand">
                      {first.title}
                    </Link>
                  )}
                  <ul className="mt-3 space-y-2">
                    {postsByCategory[key].slice(1).map((p) => (
                      <li key={p.id}>
                        <Link to={`/blog/${p.slug}`} className="line-clamp-2 text-xs text-ink-muted hover:text-brand">
                          • {p.title}
                        </Link>
                      </li>
                    ))}
                  </ul>
                </div>
              </div>
            );
          })}
        </div>
      </section>

      {/* Stores */}
      <section className="container-page mt-10">
        <SectionHeader title="Cửa hàng PawMart" subtitle="Ghé thăm và trải nghiệm trực tiếp" to="/stores" />
        <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
          {data.stores.slice(0, 3).map((s) => (
            <div key={s.id} className="card p-4">
              <h3 className="text-sm font-bold text-brand">{s.name}</h3>
              <p className="mt-1 flex items-start gap-1.5 text-xs text-ink-muted">
                <MapPin className="mt-0.5 h-3.5 w-3.5 shrink-0 text-brand" /> {s.address}
              </p>
              <p className="mt-1 flex items-center gap-1.5 text-xs text-ink-muted">
                <Phone className="h-3.5 w-3.5 text-brand" /> {s.phone}
              </p>
              <p className="mt-1 flex items-center gap-1.5 text-xs text-ink-muted">
                <Clock3 className="h-3.5 w-3.5 text-brand" /> {s.openHours}
              </p>
            </div>
          ))}
        </div>
      </section>

      {/* Loyalty */}
      <section className="container-page mt-10">
        <div className="overflow-hidden rounded-3xl bg-gradient-to-r from-brand to-brand-light px-6 py-8 text-white sm:px-10">
          <div className="flex flex-col items-start justify-between gap-6 md:flex-row md:items-center">
            <div>
              <p className="text-xs font-bold uppercase tracking-widest text-gold">PawMart Club</p>
              <h3 className="mt-2 text-2xl font-bold sm:text-3xl">Tích điểm mỗi đơn hàng — Đổi quà cực đỉnh!</h3>
              <p className="mt-2 max-w-xl text-sm text-white/85">
                Mỗi 10.000đ chi tiêu = 1 điểm. 1.000 điểm = 1.000đ giảm giá. Thành viên còn nhận voucher tháng và
                ưu đãi sinh nhật Boss.
              </p>
            </div>
            <Link to="/register" className="btn-gold btn-lg shrink-0">
              Tham gia ngay
            </Link>
          </div>
        </div>
      </section>

      {/* Stats strip */}
      <section className="container-page mt-8 grid grid-cols-2 gap-3 sm:grid-cols-4">
        {[
          { label: "Sản phẩm chính hãng", value: `${formatNumber(data.bestSellers.length * 3 + 12)}+` },
          { label: "Khách hàng tin dùng", value: "12.000+" },
          { label: "Cửa hàng tại TP.HCM", value: `${data.stores.length}` },
          { label: "Đánh giá 5 sao", value: "98%" },
        ].map((s) => (
          <div key={s.label} className="rounded-2xl border border-line bg-white px-4 py-5 text-center">
            <p className="text-2xl font-bold text-brand">{s.value}</p>
            <p className="mt-1 text-xs text-ink-muted">{s.label}</p>
          </div>
        ))}
      </section>
    </div>
  );
}
