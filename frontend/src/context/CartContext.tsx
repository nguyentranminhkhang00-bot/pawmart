import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import type { ReactNode } from "react";
import type { CartLine, Product } from "../lib/types";

interface CartContextValue {
  lines: CartLine[];
  count: number;
  subtotal: number;
  add: (product: Product, quantity?: number) => { ok: boolean; message: string };
  updateQuantity: (productId: number, quantity: number) => void;
  remove: (productId: number) => void;
  clear: () => void;
}

const STORAGE_KEY = "pawmart_cart";
const CartContext = createContext<CartContextValue | null>(null);

function readCart(): CartLine[] {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as CartLine[]) : [];
  } catch {
    return [];
  }
}

export function CartProvider({ children }: { children: ReactNode }) {
  const [lines, setLines] = useState<CartLine[]>(readCart);

  useEffect(() => {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(lines));
  }, [lines]);

  const add = useCallback(
    (product: Product, quantity = 1) => {
      const price = product.salePrice ?? product.price;
      const existing = lines.find((l) => l.productId === product.id);
      const nextQty = (existing?.quantity ?? 0) + quantity;
      if (nextQty > product.stock) {
        return {
          ok: false,
          message: `"${product.name}" chỉ còn ${product.stock} sản phẩm trong kho`,
        };
      }
      setLines((current) => {
        const found = current.find((l) => l.productId === product.id);
        if (found) {
          return current.map((l) =>
            l.productId === product.id ? { ...l, quantity: nextQty, price } : l,
          );
        }
        return [
          ...current,
          {
            productId: product.id,
            slug: product.slug,
            name: product.name,
            image: product.image,
            unit: product.unit,
            price,
            quantity,
            stock: product.stock,
          },
        ];
      });
      return { ok: true, message: `Đã thêm "${product.name}" vào giỏ hàng` };
    },
    [lines],
  );

  const updateQuantity = useCallback((productId: number, quantity: number) => {
    setLines((current) =>
      current.map((line) =>
        line.productId === productId
          ? { ...line, quantity: Math.min(Math.max(quantity, 1), line.stock) }
          : line,
      ),
    );
  }, []);

  const remove = useCallback((productId: number) => {
    setLines((current) => current.filter((line) => line.productId !== productId));
  }, []);

  const clear = useCallback(() => setLines([]), []);

  const count = useMemo(() => lines.reduce((sum, line) => sum + line.quantity, 0), [lines]);
  const subtotal = useMemo(
    () => lines.reduce((sum, line) => sum + line.price * line.quantity, 0),
    [lines],
  );

  const value = useMemo(
    () => ({ lines, count, subtotal, add, updateQuantity, remove, clear }),
    [lines, count, subtotal, add, updateQuantity, remove, clear],
  );

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
}

export function useCart() {
  const ctx = useContext(CartContext);
  if (!ctx) throw new Error("useCart phải dùng trong CartProvider");
  return ctx;
}
