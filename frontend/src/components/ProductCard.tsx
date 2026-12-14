import { useState } from "react";
import { Link } from "react-router-dom";
import { Heart, ShoppingCart } from "lucide-react";
import type { Product } from "../lib/types";
import { formatNumber, formatVND } from "../lib/format";
import { useCart } from "../context/CartContext";
import { useToast } from "../context/ToastContext";
import Rating from "./Rating";

export default function ProductCard({ product }: { product: Product }) {
  const { add } = useCart();
  const { toast } = useToast();
  const [liked, setLiked] = useState(false);
  const [broken, setBroken] = useState(false);
  const outOfStock = product.stock <= 0;

  return (
    <div className="group relative flex h-full flex-col overflow-hidden rounded-2xl border border-line bg-white transition hover:-translate-y-0.5 hover:border-brand/40 hover:shadow-card">
      <div className="relative">
        <Link to={`/products/${product.slug}`} className="block aspect-square overflow-hidden bg-surface/60 p-3">
          {product.image && !broken ? (
            <img
              src={product.image}
              alt={product.name}
              loading="lazy"
              onError={() => setBroken(true)}
              className="h-full w-full object-contain transition duration-300 group-hover:scale-105"
            />
          ) : (
            <div className="flex h-full w-full items-center justify-center text-5xl">
              {product.category?.petType === "DOG" ? "🐶" : "🐱"}
            </div>
          )}
        </Link>

        {product.discountPercent > 0 && (
          <span className="absolute left-2.5 top-2.5 rounded-md bg-gold px-1.5 py-0.5 text-xs font-bold text-ink">
            -{product.discountPercent}%
          </span>
        )}

        <button
          onClick={() => setLiked((v) => !v)}
          className={`absolute right-2.5 top-2.5 flex h-8 w-8 items-center justify-center rounded-full border border-line bg-white/90 transition ${
            liked ? "text-rose-500" : "text-ink-light hover:text-rose-500"
          }`}
          aria-label="Yêu thích"
        >
          <Heart className={`h-4 w-4 ${liked ? "fill-rose-500" : ""}`} />
        </button>

        {outOfStock && (
          <div className="absolute inset-0 flex items-center justify-center bg-white/70">
            <span className="rounded-full bg-ink/80 px-3 py-1 text-xs font-semibold text-white">Hết hàng</span>
          </div>
        )}
      </div>

      <div className="flex flex-1 flex-col p-3">
        {product.brand && (
          <span className="mb-1 text-[11px] font-semibold uppercase tracking-wide text-brand">
            {product.brand.name}
          </span>
        )}
        <Link
          to={`/products/${product.slug}`}
          className="line-clamp-2 min-h-[38px] text-sm font-semibold leading-snug text-ink hover:text-brand"
        >
          {product.name}
        </Link>

        <div className="mt-1.5 flex flex-wrap items-center gap-x-1.5 gap-y-0.5">
          <Rating value={product.rating} size={12} />
          <span className="text-[11px] text-ink-light">· {formatNumber(product.soldCount)} đã bán</span>
        </div>

        <div className="mt-auto pt-2">
          <div className="flex items-end gap-2">
            <span className="text-base font-bold text-brand">{formatVND(product.effectivePrice)}</span>
            {product.salePrice && product.salePrice < product.price && (
              <span className="pb-0.5 text-xs text-ink-light line-through">{formatVND(product.price)}</span>
            )}
          </div>
          {product.unit && <p className="mt-0.5 text-[11px] text-ink-light">{product.unit}</p>}

          <button
            disabled={outOfStock}
            onClick={() => {
              const result = add(product, 1);
              toast(result.message, result.ok ? "success" : "error");
            }}
            className="mt-2 flex w-full items-center justify-center gap-1.5 rounded-full border border-brand/30 bg-brand-soft/40 py-2 text-xs font-semibold text-brand transition hover:bg-brand hover:text-white disabled:cursor-not-allowed disabled:border-line disabled:bg-surface disabled:text-ink-light"
          >
            <ShoppingCart className="h-3.5 w-3.5" />
            Thêm vào giỏ
          </button>
        </div>
      </div>
    </div>
  );
}
